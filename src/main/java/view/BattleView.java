package view;

import rendering.BattleArt;
import entity.Fighter;
import entity.Stat;
import entity.StatusEffect;
import interface_adapter.combat.BattleStateViewModel;
import interface_adapter.combat.BattleViewModel;
import interface_adapter.combat.CombatController;
import interface_adapter.enemy_drops.EnemyDropsController;
import interface_adapter.enemy_drops.EnemyDropsViewModel;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.next_turn.NextTurnController;
import interface_adapter.run.RunController;
import interface_adapter.run.RunViewModel;
import interface_adapter.status_effects.StatusEffectsController;
import interface_adapter.status_effects.StatusEffectsViewModel;
import use_case.Combat;
import use_case.targeting.TargetSelection;
import use_case.targeting.TargetRule;
import use_case.targeting.TargetRules;
import java.util.function.Consumer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BattleView extends JPanel {

    //SIZE AND TIMING

    private static final int WIDTH = 1080;
    private static final int HEIGHT = 640;

    private static final int HERO_HEIGHT = 92;
    private static final int ENEMY_HEIGHT = 115;

    private static final int MOVE_MS = 300;
    private static final int ENEMY_WAIT_MS = 350;

    private static final double ATTACK_SPEED = 1;

    // Damage occurs 35% through the attack.
    private static final double HIT_POINT = .35;

    //BACKGROUND

    private static final double BACKGROUND_ZOOM = 1.0;
    private static final int BACKGROUND_X = 0;
    private static final int BACKGROUND_Y = -100;

    //CHARACTER POSITIONS

    private static final double[][] HERO_POSITIONS = {
            {.57, .64},
            {.66, .53},
            {.75, .64},
            {.84, .53},
            {.93, .64}
    };

    private static final double[][] ENEMY_POSITIONS = {
            {.12, .64},
            {.24, .53},
            {.36, .64}
    };

    private static final double[] HERO_SIZES = {
            1, 1, 1, 1, 1
    };

    private static final double[] ENEMY_SIZES = {
            .75, .75, .75
    };

    //COLOURS

    private static final Color TEXT =
            new Color(239, 248, 255);

    private static final Color BUFF_CHEVRON_COLOR = new Color(65, 211, 76);
    private static final Polygon BUFF_CHEVRON = new Polygon(
            new int[]{0, 5, 10, 10, 5, 0}, new int[]{4, 0, 4, 7, 3, 7}, 6);
    private static final Color BUFFED = new Color(120, 230, 140);

    private static final Color ACCENT =
            new Color(105, 217, 242);

    private static final Color ENEMY =
            new Color(255, 126, 139);

    private static final Color HP =
            new Color(69, 229, 154);

    private static final Color BOSS_ACCENT = new Color(255, 194, 94);
    private static final Color BOSS_HP = new Color(255, 114, 100);

    private static final Color PANEL =
            new Color(13, 36, 51, 185);

    private final BattleArt assets;
    private final AnimationProvider animationProvider;
    private final BattleStateViewModel battle;
    private final Fighter boss;

    private final CombatController combatController;
    private final BattleViewModel viewModel;
    private final Runnable onBattleEnded;
    private boolean endReported;
    private final StatusEffectsController effectsController;
    private final StatusEffectsViewModel effectsViewModel;
    private final EnemyDropsController dropsController;
    private final EnemyDropsViewModel dropsViewModel;
    private final RunController runController;
    private final NextTurnController nextTurnController;

    private final Map<String, Combat.Action> actions;

    private TargetSelection targetSelection;
    private Consumer<Fighter> targetConfirmation;
    private final TargetSilhouette targetSilhouette = new TargetSilhouette();
    private boolean choosing;
    private boolean hitApplied;

    private Point mouse = new Point(-1, -1);
    private int pressed = -1;

    private static final String ITEMS = "Items";
    private static final String RUN = "Run";

    // Combat actions followed by the Items button.
    private final List<String> buttons;

    private final ItemMenuView itemMenu;
    private final ItemsViewModel itemsViewModel;
    private final TurnMarker turnMarker = new TurnMarker();
    private final TurnOrderTracker turnOrderTracker = new TurnOrderTracker();

    private Fighter popupTarget;
    private DamagePopup popup;

    private final float[] hover;

    private final Map<Fighter, Rectangle> bodies =
            new HashMap<>();

    private final Map<Fighter, Long> deaths =
            new HashMap<>();

    private Fighter target;
    private Fighter actor;
    private Fighter victim;
    private String activeAction = "Attack";

    // 0 ready, 1 approach, 2 strike, 3 return.
    private int phase;
    private boolean paused;
    private boolean changedSinceSave = true;
    private Runnable checkpointAction;

    private long phaseStart;
    private Fighter defendingEffectTarget;
    private long defendingEffectStart;
    private BattleArt.Clip itemEffect;
    private Fighter itemEffectTarget;
    private long itemEffectStart;
    private long readyAt;
    private long hitAt;

    private final long openedAt =
            System.currentTimeMillis();

    private final Timer timer;
    private final HeroPortraitCue portraitCue = new HeroPortraitCue();

    //CONSTRUCTOR

    public BattleView(
            BattleArt assets,
            BattleStateViewModel battle,
            CombatController combatController,
            BattleViewModel viewModel,
            Map<String, Combat.Action> actions,
            ItemMenuView itemMenu,
            ItemsViewModel itemsViewModel,
            StatusEffectsController effectsController,
            StatusEffectsViewModel effectsViewModel,
            EnemyDropsController dropsController,
            EnemyDropsViewModel dropsViewModel,
            RunController runController,
            RunViewModel runViewModel,
            NextTurnController nextTurnController,
            Runnable onBattleEnded) {

        this.assets = assets;
        this.battle = battle;
        this.boss = battle.enemies().stream().filter(Fighter::isBoss).findFirst().orElse(null);
        this.combatController = combatController;
        this.viewModel = viewModel;
        this.actions = actions;
        this.animationProvider = new AssetAnimationProvider(assets);
        this.itemMenu = itemMenu;
        this.itemsViewModel = itemsViewModel;
        this.onBattleEnded = onBattleEnded;
        this.effectsController = effectsController;
        this.effectsViewModel = effectsViewModel;
        this.dropsController = dropsController;
        this.dropsViewModel = dropsViewModel;
        this.runController = runController;
        this.nextTurnController = nextTurnController;

        this.buttons = new ArrayList<>(actions.keySet());
        this.buttons.add(ITEMS);
        this.buttons.add(RUN);

        this.hover = new float[buttons.size()];

        itemsViewModel.addPropertyChangeListener(
                e -> itemUsed((int) e.getNewValue())
        );

        runViewModel.addPropertyChangeListener(e -> {
            if (RunViewModel.RUN_ATTEMPTED.equals(e.getPropertyName())) {
                runAttempted((boolean) e.getNewValue(), runViewModel.getMessage());
            } else {
                viewModel.setMessage(runViewModel.getMessage());
            }
        });

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(10, 24, 34));

        setupInput();
        setupTargetKeys();

        for (Fighter fighter : battle.players()) {
            cacheBody(fighter);
            if (!fighter.alive()) {
                deaths.put(fighter, 0L);
            }
        }

        for (Fighter fighter : battle.enemies()) {
            cacheBody(fighter);
            if (!fighter.alive()) {
                deaths.put(fighter, 0L);
            }
        }

        String entrance = boss == null ? "An enemy group approaches!"
                : boss.name + " blocks your path!";
        viewModel.setMessage(battle.isEnded() ? battle.prompt() : entrance + "\n" + battle.prompt());

        readyAt = System.currentTimeMillis();

        startPortraitCue();
        timer = new Timer(16, e -> {
            update();
            updateHover();
            repaint();
        });

        timer.start();
    }

    public boolean hasUnsavedChanges() {
        return changedSinceSave;
    }

    public void markSaved() {
        changedSinceSave = false;
    }

    public void atCheckpoint(Runnable action) {
        if (phase == 0) {
            paused = true;
            action.run();
        } else {
            checkpointAction = action;
        }
    }

    public void resumeCombat() {
        paused = false;
        readyAt = System.currentTimeMillis();
    }

    //INPUT

    private void setupInput() {

        MouseAdapter input = new MouseAdapter() {

            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
                hoverTarget(mouse);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouse = e.getPoint();
                hoverTarget(mouse);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouse = new Point(-1, -1);
                pressed = -1;
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                mouse = e.getPoint();

                pressed = canAct()
                        ? actionAt(mouse)
                        : -1;

                click(mouse);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = -1;
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (itemMenu.isOpen()) {
                    itemMenu.scroll(e.getWheelRotation());
                }
            }
        };

        addMouseListener(input);
        addMouseMotionListener(input);
        addMouseWheelListener(input);
    }

    /** Reusable entry point for actions or items. No combat-specific rules are hardcoded here. */
    public void beginTargeting(TargetRule rule, List<Fighter> candidates,
                               Consumer<Fighter> onConfirm) {
        if (!canAct()) return;
        targetSelection = new TargetSelection(battle.current(), candidates, rule);
        targetConfirmation = java.util.Objects.requireNonNull(onConfirm);
        target = targetSelection.selected();
        choosing = target != null;
    }

    private void cancelTargeting() {
        targetSelection = null;
        targetConfirmation = null;
        choosing = false;
        target = null;
    }

    private void confirmTarget() {
        if (!canAct() || targetSelection == null) return;
        Fighter chosen = targetSelection.selected();
        Consumer<Fighter> confirmation = targetConfirmation;
        if (chosen == null || confirmation == null) return;
        cancelTargeting();
        confirmation.accept(chosen);
    }

    private void hoverTarget(Point point) {
        if (targetSelection == null) return;
        Fighter fighter = enemyAt(point);
        if (fighter == null) fighter = heroAt(point);
        if (fighter != null && targetSelection.choose(fighter)) {
            target = fighter;
            repaint();
        }
    }

    private void setupTargetKeys() {
        bindTargetKey("LEFT", "previous-target", () -> moveTarget(-1));
        bindTargetKey("RIGHT", "next-target", () -> moveTarget(1));
        bindTargetKey("UP", "previous-item", () -> moveItemHighlight(-1));
        bindTargetKey("DOWN", "next-item", () -> moveItemHighlight(1));
        bindTargetKey("ENTER", "confirm-target", this::confirmOrSelectItem);
        bindTargetKey("ESCAPE", "cancel-target", this::cancelTargetOrItem);
    }

    private void bindTargetKey(String key, String name, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
                repaint();
            }
        });
    }

    private void moveTarget(int direction) {
        if (!canAct() || targetSelection == null) return;
        target = targetSelection.move(direction);
    }

    private boolean canAct() {
        return !paused && !battle.isEnded()
                && phase == 0
                && battle.current() != null
                && battle.current().player;
    }

    private void cacheBody(Fighter fighter) {
        bodies.put(
                fighter,
                BattleArt.bounds(
                        assets.art.get(fighter).idle.frames[0]
                )
        );
    }

    private int actionAt(Point point) {
        for (int i = 0; i < buttons.size(); i++) {
            if (actionBox(i).contains(point)) {
                return i;
            }
        }

        return -1;
    }

    private void updateHover() {
        int over = canAct()
                ? actionAt(mouse)
                : -1;

        for (int i = 0; i < hover.length; i++) {
            float goal = i == over ? 1 : 0;

            hover[i] +=
                    (goal - hover[i]) * .22f;
        }

        boolean hand = canAct()
                && (over >= 0
                || (!itemMenu.isOpen()
                && enemyAt(mouse) != null)
                || (itemMenu.isOpen()
                && itemMenu.contains(mouse, dialogueBox()))
                || (itemMenu.hasSelection()
                && (itemMenu.targetsEnemies()
                ? enemyAt(mouse)
                : heroAt(mouse)) != null));

        setCursor(
                Cursor.getPredefinedCursor(
                        hand
                                ? Cursor.HAND_CURSOR
                                : Cursor.DEFAULT_CURSOR
                )
        );
    }

    private void click(Point point) {
        if (!canAct()) {
            return;
        }

        int action = actionAt(point);

        if (itemMenu.isOpen() && action < 0) {
            clickItems(point);
            return;
        }

        if (action >= 0) {
            String actionName = buttons.get(action);
            if (actionName.equals("Attack") || actionName.equals("Skill")) {
                itemMenu.close();
                if (targetSelection != null && actionName.equals(activeAction)) {
                    confirmTarget();
                } else {
                    activeAction = actionName;
                    beginTargeting(TargetRules.livingEnemies(), battle.enemies(),
                            chosen -> startAttack(chosen, actionName));
                    viewModel.setMessage("Select a target for " + actionName
                            + " (Left/Right, mouse, Enter to confirm).");
                }
            } else if (actionName.equals("Defend")) {
                itemMenu.close();
                if (targetSelection != null && activeAction.equals("Defend")) {
                    confirmTarget();
                } else {
                    activeAction = "Defend";
                    beginTargeting(TargetRules.self(), battle.players(), chosen -> {
                        combatController.execute(actions.get("Defend"), chosen);
                        defendingEffectTarget = chosen;
                        defendingEffectStart = System.currentTimeMillis();
                        finishTurn();
                    });
                    viewModel.setMessage("Defend with " + battle.current().name
                            + "? Press Defend again or Enter to confirm.");
                }
            } else if (actionName.equals(RUN)) {
                cancelTargeting();
                itemMenu.close();
                runController.execute();
            } else if (actionName.equals(ITEMS)) {
                cancelTargeting();
                if (itemMenu.isOpen()) {
                    itemMenu.close();
                    viewModel.setMessage(battle.prompt());
                } else {
                    itemMenu.open();
                }
            }
            return;
        }

        if (targetSelection != null) {
            Fighter selected = enemyAt(point);
            if (selected == null) selected = heroAt(point);
            if (selected != null && targetSelection.choose(selected)) {
                target = selected;
                confirmTarget();
            }
            return;
        }

        Fighter selected = enemyAt(point);
        if (selected != null) {
            target = selected;
            viewModel.setMessage("Target: " + selected.name + ". Choose an action.");
        }
    }

    private void clickItems(Point point) {
        if (itemMenu.clickArrow(point, dialogueBox())) {
            return;
        }

        if (itemMenu.select(point, dialogueBox())) {
            beginItemTargeting();
            return;
        }

        Fighter selected = itemMenu.targetsEnemies() ? enemyAt(point) : heroAt(point);
        if (targetSelection != null && selected != null && targetSelection.choose(selected)) {
            target = selected;
            confirmTarget();
        }
    }

    /**
     * Targets the selected item the same way attacks are targeted: through
     * TargetSelection, with the item's rule from TargetRules.
     */
    private void beginItemTargeting() {
        cancelTargeting();
        List<Fighter> candidates = itemMenu.targetsEnemies()
                ? battle.enemies() : battle.players();
        beginTargeting(TargetRules.item(itemMenu.targetsEnemies(), candidates, itemMenu::canUseAt),
                candidates, chosen -> {
                    int index = candidates.indexOf(chosen);
                    if (index >= 0) itemMenu.useOn(index);
                });
        if (targetSelection != null && targetSelection.selected() == null) {
            cancelTargeting();
            itemMenu.clearSelection();
            itemsViewModel.setMessage("Nobody can use that right now.");
        }
    }

    /** Up/Down in the item list. Moving to another item cancels its targeting. */
    private void moveItemHighlight(int direction) {
        if (!canAct() || !itemMenu.isOpen()) return;
        int before = itemMenu.highlightedIndex();
        itemMenu.moveHighlight(direction);
        if (itemMenu.highlightedIndex() != before) {
            cancelTargeting();
            itemsViewModel.setMessage("Choose an item.");
        }
    }

    /** Enter confirms a target, or picks the highlighted item if none is being targeted. */
    private void confirmOrSelectItem() {
        if (targetSelection != null) {
            confirmTarget();
        } else if (canAct() && itemMenu.isOpen() && itemMenu.selectHighlighted()) {
            beginItemTargeting();
        }
    }

    /** Escape backs out one step: from choosing a target to choosing an item. */
    private void cancelTargetOrItem() {
        boolean wasTargeting = targetSelection != null;
        cancelTargeting();
        if (wasTargeting && itemMenu.hasSelection()) {
            itemMenu.clearSelection();
            itemsViewModel.setMessage("Choose an item.");
        }
    }

    private void itemUsed(int targetIndex) {
        startItemEffect(targetIndex);
        // A revived hero should be drawn again.
        deaths.keySet().removeIf(Fighter::alive);
        viewModel.setMessage(itemsViewModel.getMessage());
        finishTurn();
    }

    // Heroes can be picked by their card or their sprite.
    private Fighter heroAt(Point point) {
        for (int i = 0; i < battle.players().size(); i++) {
            if (cardBox(i).contains(point)) {
                return battle.players().get(i);
            }
        }

        for (Fighter fighter : battle.players()) {
            if (targetBox(fighter).contains(point)) {
                return fighter;
            }
        }

        return null;
    }

    private Rectangle targetBox(Fighter fighter) {
        Point foot = home(fighter);
        Rectangle body = bodies.get(fighter);

        BattleArt.Art art =
                assets.art.get(fighter);

        double scale =
                spriteHeight(fighter)
                        / art.idle.bodyHeight;

        double left = art.mirror
                ? art.idle.anchorX - body.getMaxX()
                : body.x - art.idle.anchorX;

        return new Rectangle(
                foot.x
                        + (int) (left * scale)
                        - 12,

                foot.y
                        + (int) (
                        (body.y - art.idle.anchorY)
                                * scale
                )
                        - 12,

                Math.max(
                        40,
                        (int) Math.ceil(
                                body.width * scale
                        )
                ) + 24,

                Math.max(
                        40,
                        (int) Math.ceil(
                                body.height * scale
                        )
                ) + 48
        );
    }

    private Fighter enemyAt(Point point) {

        Fighter best = null;
        double distance = Double.MAX_VALUE;

        for (Fighter fighter : battle.enemies()) {

            Rectangle box =
                    targetBox(fighter);

            if (!fighter.alive()
                    || !box.contains(point)) {

                continue;
            }

            double currentDistance =
                    point.distanceSq(
                            box.getCenterX(),
                            box.getCenterY()
                    );

            if (currentDistance < distance) {
                best = fighter;
                distance = currentDistance;
            }
        }

        return best;
    }

    //COMBAT ANIMATION

    private void startAttack(
            Fighter chosen,
            String actionName) {

        changedSinceSave = true;
        activeAction = actionName;

        actor = battle.current();
        victim = chosen;
        target = chosen;

        cancelTargeting();
        itemMenu.close();
        hitApplied = false;

        phase = 1;
        phaseStart = System.currentTimeMillis();

        viewModel.setMessage(
                actor.name
                        + " uses "
                        + actionName
                        + " on "
                        + victim.name
                        + "!"
        );
    }

    private void update() {

        if (paused || (battle.isEnded() && phase == 0)) {
            return;
        }

        long now =
                System.currentTimeMillis();

        long elapsed =
                now - phaseStart;

        // Approach target.
        if (phase == 1
                && elapsed >= MOVE_MS) {

            phase = 2;
            phaseStart = now;

            // Attack animation.
        } else if (phase == 2) {

            long duration =
                    attackDuration();

            /*
             * Preserve original behaviour:
             * damage occurs 35% through animation.
             */
            if (!hitApplied
                    && elapsed
                    >= duration * HIT_POINT) {

                hitApplied = true;

                int hpBefore = victim.hp;

                // Clean Architecture:
                // View -> Controller -> Interactor
                combatController.execute(
                        actions.get(activeAction),
                        victim
                );

                hitAt = now;

                popupTarget = victim;
                popup = new DamagePopup(
                        hpBefore - victim.hp,
                        victim.player
                );

                if (!victim.alive()) {
                    deaths.put(victim, now);
                }
            }

            if (elapsed >= duration) {
                phase = 3;
                phaseStart = now;
            }

            // Return home.
        } else if (phase == 3
                && elapsed >= MOVE_MS) {

            phase = 0;
            actor = null;

            finishTurn();

            // Enemy AI.
        } else if (phase == 0
                && battle.current() != null
                && !battle.current().player
                && now - readyAt
                >= ENEMY_WAIT_MS) {

            List<Fighter> living =
                    new ArrayList<>();

            for (Fighter fighter :
                    battle.players()) {

                if (fighter.alive()) {
                    living.add(fighter);
                }
            }

            if (!living.isEmpty()) {

                int index =
                        java.util.concurrent
                                .ThreadLocalRandom
                                .current()
                                .nextInt(
                                        living.size()
                                );

                startAttack(
                        living.get(index),
                        "Attack"
                );
            }
        }
    }

    private long attackDuration() {

        return Math.max(
                250,
                (long) (
                        assets.art
                                .get(actor)
                                .attack
                                .duration
                                / ATTACK_SPEED
                )
        );
    }

    private void runAttempted(boolean escaped, String message) {
        changedSinceSave = true;
        if (escaped) {
            target = null;
            choosing = false;
            itemMenu.close();
            viewModel.setMessage(message);
            reportBattleEnded();
            return;
        }

        // A failed attempt uses up the hero's turn.
        viewModel.setMessage(message);
        finishTurn();
    }

    private void finishTurn() {

        changedSinceSave = true;
        // Defeated enemies may drop items before the next turn starts.
        dropsController.collectDrops();
        String drops = dropsViewModel.getMessage();

        nextTurnController.execute();

        // Status effects such as poison act as the next turn starts.
        effectsController.startTurn();
        startPortraitCue();
        String effects = effectsViewModel.getMessage();
        // Start the death animation for anything an effect defeated.
        for (Fighter enemy : battle.enemies()) {
            if (!enemy.alive()) {
                deaths.putIfAbsent(enemy, System.currentTimeMillis());
            }
        }
        // Enemies defeated by an effect drop items straight away too.
        dropsController.collectDrops();
        String poisonDrops = dropsViewModel.getMessage();

        cancelTargeting();
        itemMenu.close();

        viewModel.setMessage(
                viewModel.getMessage()
                        + (drops.isEmpty() ? "" : "\n" + drops)
                        + (effects.isEmpty() ? "" : "\n" + effects)
                        + (poisonDrops.isEmpty() ? "" : "\n" + poisonDrops)
                        + "\n"
                        + battle.prompt()
        );

        readyAt =
                System.currentTimeMillis();
        // Victory or defeat: report it once so the results screen can open.
        reportBattleEnded();
        if (checkpointAction != null) {
            Runnable action = checkpointAction;
            checkpointAction = null;
            atCheckpoint(action);
        }
    }

    // Victory, defeat or escape: report it once so the results screen can open.
    private void reportBattleEnded() {
        if (battle.isEnded() && !endReported) {
            endReported = true;
            onBattleEnded.run();
        }
    }

    //POSITIONING

    private int sideIndex(Fighter fighter) {

        return (
                fighter.player
                        ? battle.players()
                        : battle.enemies()
        ).indexOf(fighter);
    }

    private double spriteHeight(
            Fighter fighter) {

        double[] sizes =
                fighter.player
                        ? HERO_SIZES
                        : ENEMY_SIZES;

        int index =
                sideIndex(fighter);

        double multiplier =
                index < sizes.length
                        ? sizes[index]
                        : 1;

        return (
                fighter.player
                        ? HERO_HEIGHT
                        : ENEMY_HEIGHT
        ) * multiplier * (fighter.isBoss() ? 1.5 : 1.0);
    }

    private Point home(Fighter fighter) {

        if (fighter.isBoss()) {
            return new Point((int) (getWidth() * .24), (int) (getHeight() * .64));
        }

        double[][] positions =
                fighter.player
                        ? HERO_POSITIONS
                        : ENEMY_POSITIONS;

        double[] position =
                positions[
                        sideIndex(fighter)
                        ];

        return new Point(
                (int) (
                        getWidth()
                                * position[0]
                ),
                (int) (
                        getHeight()
                                * position[1]
                )
        );
    }

    private Point contact() {

        Point point =
                home(victim);

        int gap = (int) (
                spriteHeight(actor) * .40
                        + spriteHeight(victim) * .35
        );

        point.x +=
                actor.player
                        ? gap
                        : -gap;

        return point;
    }

    private Point position(
            Fighter fighter) {

        Point start =
                home(fighter);

        if (fighter != actor
                || phase == 0) {

            return start;
        }

        Point end =
                contact();

        double t =
                Math.min(
                        1,
                        (System.currentTimeMillis()
                                - phaseStart)
                                / (double) MOVE_MS
                );

        if (phase == 2) {
            return end;
        }

        t = t * t * (3 - 2 * t);

        if (phase == 3) {
            t = 1 - t;
        }

        return new Point(
                (int) (
                        start.x
                                + (end.x - start.x)
                                * t
                ),
                (int) (
                        start.y
                                + (end.y - start.y)
                                * t
                )
        );
    }

    //UI BOXES

    private Rectangle actionBox(int index) {

        return new Rectangle(
                (int) (getWidth() * .81),
                42 + index * 37,
                (int) (getWidth() * .17),
                32
        );
    }

    private Rectangle dialogueBox() {

        return new Rectangle(
                20,
                getHeight() - 142,
                (int) (getWidth() * .36),
                126
        );
    }

    private Rectangle cardBox(int index) {

        int left =
                (int) (getWidth() * .39);

        int total =
                (int) (getWidth() * .59);

        int width =
                total / battle.players().size();

        int rise = portraitCue.lift(battle.players().get(index), battle.isEnded(), System.nanoTime());
        return new Rectangle(
                left + index * width,
                getHeight() - 164 - rise,
                width - 6,
                148 + rise
        );
    }

    //MAIN

    @Override
    protected void paintComponent(
            Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g =
                (Graphics2D)
                        graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints
                        .VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        BufferedImage background =
                assets.background;

        double scale =
                Math.max(
                        getWidth()
                                / (double)
                                background.getWidth(),

                        getHeight()
                                / (double)
                                background.getHeight()
                ) * BACKGROUND_ZOOM;

        int width =
                (int) (
                        background.getWidth()
                                * scale
                );

        int height =
                (int) (
                        background.getHeight()
                                * scale
                );

        g.drawImage(
                background,
                (getWidth() - width) / 2
                        + BACKGROUND_X,
                (getHeight() - height) / 2
                        + BACKGROUND_Y,
                width,
                height,
                null
        );

        // Enemies first.
        for (Fighter fighter :
                battle.enemies()) {

            drawFighter(g, fighter);
        }

        // Heroes over enemies.
        for (Fighter fighter :
                battle.players()) {

            drawFighter(g, fighter);
        }

        drawDefendEffect(g);
        drawItemEffect(g);

        if (popup != null) {
            popup.draw(g, targetBox(popupTarget));
        }

        turnOrderTracker.draw(g, battle.preview(5), assets.art, getWidth(), System.currentTimeMillis() - openedAt);

        for (int i = 0;
             i < battle.players().size();
             i++) {

            drawCard(g, i);
        }

        if (boss == null) {
            text(g, "WAVE " + battle.wave(), 24, 27, 17, TEXT);
        } else {
            panel(g, new Rectangle(20, 8, 210, 29), BOSS_ACCENT);
            text(g, "BOSS WAVE " + battle.wave(), 30, 28, 17, BOSS_ACCENT);
        }

        drawActions(g);

        if (phase == 2 && actor != null && victim != null) {
            drawCombatEffect(g);
        }

        turnOrderTracker.draw(g, battle.preview(5), assets.art, getWidth(), System.currentTimeMillis() - openedAt);

        Rectangle dialogue =
                dialogueBox();

        panel(
                g,
                dialogue,
                ACCENT
        );

        if (itemMenu.isOpen()) {
            itemMenu.draw(g, dialogue, mouse);
        } else {
            wrap(g, viewModel.getMessage(), dialogue);
        }

        g.dispose();
    }

    //ACTION BUTTONS

    private void drawActions(
            Graphics2D g) {

        boolean enabled =
                canAct();

        List<String> actionNames =
                buttons;

        for (int i = 0;
             i < actionNames.size();
             i++) {

            Rectangle rectangle =
                    actionBox(i);

            float glow =
                    hover[i];

            boolean itemsOpen =
                    actionNames.get(i).equals(ITEMS)
                            && itemMenu.isOpen();

            boolean selected =
                    enabled
                            && (i == 0 && choosing
                            || itemsOpen);

            Color top =
                    new Color(
                            21
                                    + (int)
                                    (glow * 19),
                            53
                                    + (int)
                                    (glow * 24),
                            73
                                    + (int)
                                    (glow * 28),
                            205
                    );

            if (pressed == i
                    && enabled) {

                top = new Color(
                        35,
                        95,
                        115,
                        225
                );
            }

            g.setPaint(
                    new GradientPaint(
                            rectangle.x,
                            rectangle.y,
                            top,

                            rectangle.x,
                            rectangle.y
                                    + rectangle.height,
                            PANEL
                    )
            );

            g.fillRoundRect(
                    rectangle.x,
                    rectangle.y,
                    rectangle.width,
                    rectangle.height,
                    8,
                    8
            );

            g.setColor(
                    selected
                            || glow > .05
                            ? ACCENT
                            : new Color(
                            65,
                            111,
                            135
                    )
            );

            g.setStroke(
                    new BasicStroke(
                            selected
                                    ? 2
                                    : 1
                    )
            );

            g.drawRoundRect(
                    rectangle.x,
                    rectangle.y,
                    rectangle.width,
                    rectangle.height,
                    8,
                    8
            );

            g.setColor(
                    new Color(
                            105,
                            217,
                            242,
                            selected
                                    ? 230
                                    : (int)
                                    (glow * 210)
                    )
            );

            g.fillRoundRect(
                    rectangle.x,
                    rectangle.y + 4,
                    3,
                    rectangle.height - 8,
                    3,
                    3
            );

            drawActionIcon(g, actionNames.get(i), rectangle);

            text(
                    g,
                    itemsOpen
                            ? "Close items"
                            : selected
                            ? "Choose target..."
                            : actionNames.get(i),

                    rectangle.x
                            + 39
                            + (int)
                            (glow * 4),

                    rectangle.y + 22,
                    16,

                    enabled
                            ? TEXT
                            : new Color(
                            130,
                            150,
                            163
                    )
            );
        }
    }

    private BattleArt.Clip actionEffect(String actionName, Fighter fighter) {
        Combat.Action action = actions.get(actionName);
        return action == null ? null : animationProvider.effect(action.animationType(), fighter);
    }

    private void drawCombatEffect(Graphics2D g) {
        BattleArt.Clip clip = actionEffect(activeAction, actor);
        if (clip == null || victim == null) {
            return;
        }
        Point point = position(victim);
        clip.draw(g, point.x, point.y - 15, 1.5, false,
                System.currentTimeMillis() - phaseStart, false);
    }

    /** Plays the effect for the item just used on its target, if one is loaded. */
    private void startItemEffect(int targetIndex) {
        List<Fighter> side = itemsViewModel.isLastTargetEnemy() ? battle.enemies() : battle.players();
        BattleArt.Clip clip = assets.itemEffects.get(itemsViewModel.getLastItemKind());
        if (clip == null || targetIndex < 0 || targetIndex >= side.size()) {
            itemEffect = null;
            return;
        }
        itemEffect = clip;
        itemEffectTarget = side.get(targetIndex);
        itemEffectStart = System.currentTimeMillis();
    }

    private void drawItemEffect(Graphics2D g) {
        if (itemEffect == null || itemEffectTarget == null) {
            return;
        }
        long elapsed = System.currentTimeMillis() - itemEffectStart;
        if (elapsed >= itemEffect.duration) {
            itemEffect = null;
            return;
        }
        Point point = position(itemEffectTarget);
        itemEffect.draw(g, point.x, point.y - 15, 1.3, false, elapsed, false);
    }

    private void drawDefendEffect(Graphics2D g) {
        if (defendingEffectTarget == null || assets.defendEffect == null) {
            return;
        }
        long elapsed = System.currentTimeMillis() - defendingEffectStart;
        if (elapsed >= assets.defendEffect.duration) {
            defendingEffectTarget = null;
            return;
        }
        Point point = position(defendingEffectTarget);
        assets.defendEffect.draw(g, point.x, point.y - 15, 1.2,
                false, elapsed, false);
    }

    private void drawActionIcon(Graphics2D g, String actionName, Rectangle button) {
        // Combat actions use the first frame of their effect; Items and Run use a static icon.
        BattleArt.Clip clip = actionEffect(actionName, battle.current());
        BufferedImage frame = clip != null && clip.frames.length > 0
                ? clip.frames[0]
                : assets.actionIcons.get(actionName);
        if (frame == null) {
            return;
        }
        Rectangle bounds = BattleArt.bounds(frame);
        if (bounds.width <= 1 || bounds.height <= 1) {
            return;
        }
        Rectangle icon = iconBox(button, bounds.width, bounds.height);
        g.drawImage(frame, icon.x, icon.y, icon.x + icon.width, icon.y + icon.height,
                bounds.x, bounds.y, bounds.x + bounds.width,
                bounds.y + bounds.height, null);
    }

    static final int ACTION_ICON_SIZE = 25;

    /** Where an icon of this size goes on a button: fitted into 25px and centred. */
    static Rectangle iconBox(Rectangle button, int width, int height) {
        double scale = Math.min(ACTION_ICON_SIZE / (double) width,
                ACTION_ICON_SIZE / (double) height);
        int w = Math.max(1, (int) (width * scale));
        int h = Math.max(1, (int) (height * scale));
        return new Rectangle(button.x + 8 + (ACTION_ICON_SIZE - w) / 2,
                button.y + (button.height - h) / 2, w, h);
    }

    private void drawFighter(
            Graphics2D graphics,
            Fighter fighter) {

        Graphics2D g =
                (Graphics2D)
                        graphics.create();

        Point point =
                position(fighter);

        BattleArt.Art art =
                assets.art.get(fighter);

        BattleArt.Clip clip =
                art.idle;

        long now =
                System.currentTimeMillis();

        long time =
                now - openedAt;

        boolean loop = true;
        boolean mirror =
                art.mirror;

        if (!fighter.alive()) {

            long since =
                    now - deaths.getOrDefault(
                            fighter,
                            now
                    );

            if (art.dead != null) {
                clip = art.dead;
                time = since;
                loop = false;
            }

            float alpha =
                    art.dead == null
                            ? Math.max(
                            0,
                            1 - since / 350f
                    )
                            : 1f;

            g.setComposite(
                    AlphaComposite
                            .SrcOver
                            .derive(alpha)
            );

        } else if (
                fighter == actor
                        && phase > 0) {

            if (phase == 2) {
                Combat.Action action = actions.get(activeAction);

                clip = action.animationType()
                        == Combat.AnimationType.SKILL
                        ? art.skill
                        : art.attack;
            } else {
                clip = art.move;
            }

            time =
                    now - phaseStart;

            if (phase == 2) {

                time =
                        (long) (
                                time
                                        * ATTACK_SPEED
                        );

                loop = false;
            }

            if (phase == 3) {
                mirror = !mirror;
            }
        }

        if (!battle.isEnded()
                && fighter == battle.current()) {

            turnMarker.draw(
                    g,
                    point,
                    targetBox(fighter).width,
                    fighter.player
            );
        }

        if (fighter == victim
                && hitAt > 0
                && now - hitAt < 300) {

            point.x +=
                    now / 60 % 2 == 0
                            ? -3
                            : 3;
        }

        double scale =
                spriteHeight(fighter)
                        / art.idle.bodyHeight;

        if (canAct() && targetSelection != null && fighter == targetSelection.selected()) {
            targetSilhouette.draw(g, clip, point, scale, mirror, time, loop);
        }

        clip.draw(
                g,
                point.x,
                point.y,
                scale,
                mirror,
                time,
                loop
        );

        boolean bossFighter = fighter.isBoss();
        if (bossFighter) {
            panel(g, new Rectangle(point.x - 88, point.y + 9, 176, 38), BOSS_ACCENT);
        }

        int nameWidth =
                g.getFontMetrics(
                                new Font(
                                        "Dialog",
                                        Font.BOLD,
                                        14
                                )
                        )
                        .stringWidth(
                                fighter.name
                        );

        text(
                g,
                fighter.name,
                point.x
                        - nameWidth / 2,
                point.y + 26,
                14,
                bossFighter ? BOSS_ACCENT : TEXT
        );

        if (!fighter.player) {
            int barWidth = bossFighter ? 156 : 72;

            hpBar(
                    g,
                    point.x - barWidth / 2,
                    point.y + 33,
                    barWidth,
                    bossFighter ? 8 : 5,
                    fighter
            );

            drawDebuffs(g, fighter, point);
        }

        g.dispose();
    }

    // Shows "ATK\u2193 DEF\u2193" under a monster that items have weakened,
    // and its status effects with turns left, such as "Poison 2".
    private void drawDebuffs(
            Graphics2D g,
            Fighter fighter,
            Point point) {

        StringBuilder stats = new StringBuilder();

        for (Stat stat : Stat.values()) {
            if (fighter.isWeakened(stat)) {
                if (stats.length() > 0) {
                    stats.append(' ');
                }

                stats.append(stat.label()).append('\u2193');
            }
        }

        StringBuilder effects = new StringBuilder();

        for (StatusEffect effect : fighter.getEffects()) {
            if (effects.length() > 0) {
                effects.append("  ");
            }

            effects.append(effect.getName()).append(' ').append(effect.getTurnsLeft());
        }

        int y = point.y + 52;

        if (stats.length() > 0) {
            centeredLabel(g, stats.toString(), point.x, y, new Color(196, 140, 255));
            y += 14;
        }

        if (effects.length() > 0) {
            centeredLabel(g, effects.toString(), point.x, y, new Color(140, 230, 110));
        }
    }

    // A small label on a dark pill so it stays readable on any background.
    private void centeredLabel(Graphics2D g, String label, int centerX, int y, Color color) {
        int width =
                g.getFontMetrics(
                                new Font("Dialog", Font.BOLD, 11)
                        )
                        .stringWidth(label);

        g.setColor(new Color(8, 18, 26, 190));
        g.fillRoundRect(centerX - width / 2 - 5, y - 11, width + 10, 15, 8, 8);

        text(g, label, centerX - width / 2, y, 11, color);
    }

    //PLAYER CARDS

    private void startPortraitCue() {
        portraitCue.start(battle.isEnded() ? null : battle.current(), System.nanoTime());
    }

    private void drawCard(
            Graphics2D g,
            int index) {

        Fighter fighter =
                battle.players().get(index);

        Rectangle rectangle =
                cardBox(index);

        panel(
                g,
                rectangle,

                (!battle.isEnded()
                        && fighter
                        == battle.current())
                        || (itemMenu.hasSelection()
                        && !itemMenu.targetsEnemies()
                        && itemMenu.canUseAt(index))

                        ? ACCENT
                        : new Color(
                        79,
                        111,
                        130
                )
        );

        BufferedImage portrait =
                assets.art
                        .get(fighter)
                        .portrait;

        Font nameFont = new Font("Dialog", Font.BOLD, 12);
        int nameWidth = g.getFontMetrics(nameFont).stringWidth(fighter.name);
        int rise = rectangle.height - 148;
        double progress = (double) rise / HeroPortraitCue.HEIGHT_GAIN;
        int restingWidth = Math.max(1, Math.min(84, rectangle.width - nameWidth - 20));
        int raisedWidth = Math.min(120, rectangle.width - 16);
        int portraitWidth = restingWidth + (int) Math.round((raisedWidth - restingWidth) * progress);
        int portraitX = rectangle.x + 8 + (int) Math.round((rectangle.width - 16 - portraitWidth) * progress / 2);
        if (portrait != null) {
            double scale = Math.min((double) portraitWidth / portrait.getWidth(),
                    (60 + 32 * progress) / portrait.getHeight());
            int width = Math.max(1, (int) (portrait.getWidth() * scale));
            int height = Math.max(1, (int) (portrait.getHeight() * scale));
            g.drawImage(portrait, portraitX + (portraitWidth - width) / 2,
                    rectangle.y + 72 + (int) Math.round(28 * progress) - height, width, height, null);
        }

        int restingNameX = restingWidth + 13;
        int centeredNameX = (rectangle.width - nameWidth) / 2;
        text(g, fighter.name, rectangle.x + restingNameX + (int) Math.round((centeredNameX - restingNameX) * progress),
                rectangle.y + 43 + (int) Math.round(73 * progress), 12, TEXT);

        hpBar(
                g,
                rectangle.x + 9,
                rectangle.y + rise + 76,
                rectangle.width - 18,
                7,
                fighter
        );

        text(
                g,
                fighter.hp
                        + " / "
                        + fighter.getMaxHp()
                        + " HP",

                rectangle.x + 9,
                rectangle.y + rise + 103,
                12,
                TEXT
        );

        int x = rectangle.x + 9;
        int y = rectangle.y + rise + 122;
        int end = drawCardStat(g, "ATK " + fighter.getAttack(), battle.statArrows(fighter, Stat.ATTACK), x, y);
        drawCardStat(g, "DEF " + fighter.getDefense(), battle.statArrows(fighter, Stat.DEFENSE), end + 6, y);
        end = drawCardStat(g, "SPD " + fighter.getSpeed(), battle.speedArrows(), x, y + 16);
        if (battle.skillArrows() > 0) {
            drawCardStat(g, "SKL +" + battle.skillBonusPercent() + "%", battle.skillArrows(), end + 6, y + 16);
        }
    }

    private void hpBar(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height,
            Fighter fighter) {

        g.setColor(
                new Color(
                        7,
                        19,
                        27
                )
        );

        g.fillRect(
                x,
                y,
                width,
                height
        );

        g.setColor(fighter.isBoss() ? BOSS_HP : HP);

        g.fillRect(
                x,
                y,

                (int) (
                        width
                                * fighter.hp
                                / (double)
                                fighter.getMaxHp()
                ),

                height
        );
    }

    private void panel(
            Graphics2D g,
            Rectangle rectangle,
            Color border) {

        g.setColor(PANEL);

        g.fillRect(
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height
        );

        g.setColor(border);

        g.setStroke(
                new BasicStroke(1.5f)
        );

        g.drawRect(
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height
        );
    }

    private int drawCardStat(Graphics2D g, String value, int arrows, int x, int y) {
        text(g, value, x, y, 10, arrows > 0 ? BUFFED : TEXT);
        int end = x + g.getFontMetrics().stringWidth(value);
        if (arrows == 0) return end;

        int iconX = end + 3;
        int iconHeight = 7 + 6 * (arrows - 1);
        Graphics2D icon = (Graphics2D) g.create();
        try {
            icon.setColor(BUFF_CHEVRON_COLOR);
            icon.translate(iconX, y - 4 - iconHeight / 2);
            for (int i = 0; i < arrows; i++) {
                icon.fill(BUFF_CHEVRON);
                icon.translate(0, 6);
            }
        } finally {
            icon.dispose();
        }
        return iconX + BUFF_CHEVRON.getBounds().width;
    }

    private void text(
            Graphics2D g,
            String text,
            int x,
            int y,
            int size,
            Color color) {

        g.setFont(
                new Font(
                        "Dialog",
                        Font.BOLD,
                        size
                )
        );

        g.setColor(color);

        g.drawString(
                text,
                x,
                y
        );
    }

    /*
     * This "message" is only a local parameter.
     * It is NOT battle message state, so this is fine.
     */
    private void wrap(
            Graphics2D graphics,
            String message,
            Rectangle rectangle) {

        Graphics2D g =
                (Graphics2D)
                        graphics.create();

        g.clipRect(
                rectangle.x + 10,
                rectangle.y + 8,
                rectangle.width - 20,
                rectangle.height - 16
        );

        g.setFont(
                new Font(
                        "Dialog",
                        Font.PLAIN,
                        16
                )
        );

        g.setColor(TEXT);

        int x =
                rectangle.x + 13;

        int y =
                rectangle.y + 26;

        for (String paragraph :
                message.split("\n")) {

            String line = "";

            for (String word :
                    paragraph.split(" ")) {

                if (g.getFontMetrics()
                        .stringWidth(
                                line + word
                        )
                        > rectangle.width - 26) {

                    g.drawString(
                            line,
                            x,
                            y
                    );

                    y += 21;
                    line = "";
                }

                line += word + " ";
            }

            g.drawString(
                    line,
                    x,
                    y
            );

            y += 21;
        }

        g.dispose();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }
}
