package app;

import data_access.GameAssets;
import data_access.music.BattleMusicPlayer;
import use_case.music.BattleMusic;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import data_access.GameDataAccessInterface;
import data_access.EnemyDropsDataAccess;
import data_access.GameDataAccessObject;
import data_access.JsonGameSaveRepository;
import entity.Battle;
import interface_adapter.party.PartyController;
import interface_adapter.party.PartyPresenter;
import interface_adapter.party.PartyViewModel;
import use_case.party_management.PartyInteractor;
import java.awt.Container;
import java.util.concurrent.Callable;
import view.PartyPicker;
import interface_adapter.BattleLogController;
import interface_adapter.LoadGameController;
import interface_adapter.SaveGameController;
import interface_adapter.battle_results.BattleResultsController;
import interface_adapter.battle_results.BattleResultsPresenter;
import interface_adapter.battle_results.BattleResultsViewModel;
import interface_adapter.enemy_drops.EnemyDropsController;
import interface_adapter.enemy_turn.EnemyTurnController;
import interface_adapter.enemy_turn.EnemyTurnPresenter;
import interface_adapter.enemy_turn.EnemyTurnViewModel;
import interface_adapter.enemy_drops.EnemyDropsPresenter;
import interface_adapter.enemy_drops.EnemyDropsViewModel;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.combat.BattleStateViewModel;
import interface_adapter.combat.BattleViewModel;
import interface_adapter.combat.CombatController;
import interface_adapter.combat.CombatPresenter;
import interface_adapter.run.RunController;
import interface_adapter.run.RunPresenter;
import interface_adapter.run.RunViewModel;
import interface_adapter.next_turn.NextTurnController;
import interface_adapter.next_turn.NextTurnPresenter;
import interface_adapter.next_turn.NextTurnViewModel;
import interface_adapter.status_effects.StatusEffectsController;
import interface_adapter.status_effects.StatusEffectsPresenter;
import interface_adapter.status_effects.StatusEffectsViewModel;
import use_case.Combat;
import use_case.encounter.EncounterInputBoundary;
import use_case.encounter.EncounterInteractor;
import use_case.WaveProgression;
import use_case.WaveProgressionInputBoundary;
import use_case.battle_log.ViewBattleLogInteractor;
import use_case.battle_results.BattleResultsInteractor;
import use_case.enemy_drops.EnemyDropsInteractor;
import use_case.enemy_turn.EnemyTurnInteractor;
import view.BattleResultsView;
import use_case.run.RunInteractor;
import use_case.next_turn.NextTurnInteractor;
import use_case.save_load.GameSaveRepository;
import use_case.save_load.LoadGameInteractor;
import use_case.save_load.SaveGameInteractor;
import use_case.status_effects.StatusEffectsInteractor;
import view.BattleView;
import view.GameWindow;
import view.ItemMenuView;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutionException;

public class Main {

    private static final int RESULTS_DELAY_MS = 1400;
    private final WaveProgressionInputBoundary waveProgression = new WaveProgression();
    private final EncounterInputBoundary encounters = new EncounterInteractor(new Random()::nextInt);
    private final BattleMusic music = new BattleMusic(new BattleMusicPlayer());
    private final Clock clock = Clock.systemUTC();
    private final GameSaveRepository repository = new JsonGameSaveRepository(
            Path.of(System.getProperty("user.home"), ".rpg-project", "save.json"));
    private final LoadGameController loader = new LoadGameController(new LoadGameInteractor(repository));

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    private void start() {
        GameDataAccessInterface dataAccess = new GameDataAccessObject();
        GameWindow window = new GameWindow(loader);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                music.close();
            }
        });
        window.setMinimumSize(new Dimension(1120, 700));
        window.showTitleMenu(() -> chooseParty(window, dataAccess),
                () -> loadBattle(window, dataAccess, null, true, () -> dataAccess.load(loader.load())));
    }

    private void chooseParty(GameWindow window, GameDataAccessInterface dataAccess) {
        if (window.isBusy()) {
            return;
        }
        Container previous = window.getContentPane();
        PartyViewModel model = new PartyViewModel();
        PartyPresenter presenter = new PartyPresenter(model, party ->
                loadBattle(window, dataAccess, null, false, () -> dataAccess.load(encounters.start(party))));
        PartyController controller = new PartyController(new PartyInteractor(presenter));
        window.setContentPane(new PartyPicker(controller, model, () -> {
            window.setContentPane(previous);
            window.validate();
            window.repaint();
        }));
        window.validate();
        window.repaint();
    }

    private void loadBattle(GameWindow window, GameDataAccessInterface dataAccess,
                            GameAssets previous, boolean continuing, Callable<GameAssets> load) {
        if (window.isBusy()) {
            return;
        }
        window.setLoading(true, continuing);
        new SwingWorker<GameAssets, Void>() {
            @Override
            protected GameAssets doInBackground() throws Exception {
                return load.call();
            }

            @Override
            protected void done() {
                try {
                    GameAssets assets = get();
                    if (previous != null) {
                        Battle next = waveProgression.nextWave(previous.battle, assets.battle.enemies);
                        assets.useNextBattle(next, previous);
                    } else if (!continuing) {
                        window.startNewRun();
                    }
                    showBattle(window, dataAccess, assets, continuing);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showLoadError(window, exception, continuing);
                } catch (ExecutionException exception) {
                    showLoadError(window, exception.getCause(), continuing);
                } finally {
                    window.setLoading(false, continuing);
                }
            }
        }.execute();
    }

    private void showBattle(GameWindow window, GameDataAccessInterface dataAccess, GameAssets assets,
                                   boolean continuing) {
        Battle battle = assets.battle;
        BattleViewModel viewModel = new BattleViewModel();
        Combat.OutputBoundary presenter = new CombatPresenter(viewModel);

        Map<String, Combat.Action> actions = new LinkedHashMap<>();
        actions.put("Attack", new Combat.Attack(battle, presenter));
        actions.put("Defend", new Combat.Defend(battle, presenter));
        actions.put("Skill", new Combat.Skill(battle, presenter));
        CombatController controller = new CombatController(new Combat.Interactor());

        ItemsViewModel itemsViewModel = new ItemsViewModel();
        ItemMenuView itemMenu = ItemMenuFactory.create(battle, assets.inventory, assets.icons, itemsViewModel);

        StatusEffectsViewModel effectsViewModel = new StatusEffectsViewModel();
        StatusEffectsController effectsController = new StatusEffectsController(
                new StatusEffectsInteractor(battle, new StatusEffectsPresenter(effectsViewModel)));
        EnemyDropsViewModel dropsViewModel = new EnemyDropsViewModel();
        Random random = new Random();
        EnemyDropsController dropsController = new EnemyDropsController(new EnemyDropsInteractor(
                new EnemyDropsDataAccess(battle, assets.inventory, assets.dropTables),
                new EnemyDropsPresenter(dropsViewModel), random::nextDouble, continuing));
        RunViewModel runViewModel = new RunViewModel();
        RunController runController = new RunController(
                new RunInteractor(battle, new RunPresenter(runViewModel), random::nextDouble));
        NextTurnController nextTurnController = new NextTurnController(
                new NextTurnInteractor(battle, new NextTurnPresenter(new NextTurnViewModel())));
        EnemyTurnViewModel enemyTurnViewModel = new EnemyTurnViewModel();
        EnemyTurnController enemyTurnController = new EnemyTurnController(
                new EnemyTurnInteractor(battle, random::nextInt, new EnemyTurnPresenter(enemyTurnViewModel)));

        BattleResultsViewModel resultsViewModel = new BattleResultsViewModel();
        // Created now so it counts only the items used during this battle.
        BattleResultsController resultsController = new BattleResultsController(
                new BattleResultsInteractor(battle, assets.inventory,
                         new BattleResultsPresenter(resultsViewModel), assets.itemsUsedAtStart));

        BattleView[] view = new BattleView[1];
        view[0] = new BattleView(assets.visuals(), new BattleStateViewModel(battle), controller, viewModel,
                actions, itemMenu, itemsViewModel,
                effectsController, effectsViewModel,
                dropsController, dropsViewModel,
                runController, runViewModel, nextTurnController,
                enemyTurnController, enemyTurnViewModel,
                () -> showResults(window, dataAccess, assets, view[0],
                        resultsController, resultsViewModel));
        JPanel content = new JPanel(new BorderLayout());
        content.add(view[0], BorderLayout.CENTER);
        SaveGameController saver = new SaveGameController(new SaveGameInteractor(
                repository, clock, battle, assets.inventory, assets.backgroundId, assets.itemsUsedAtStart));
        window.bindBattle(view[0], saver, new BattleLogController(new ViewBattleLogInteractor(battle)), continuing);
        window.setContentPane(window.withSaveControls(content));

        if (window.isVisible()) {
            window.validate();
            window.repaint();
        } else {
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        }
        music.enter(battle, assets.backgroundId);
        if (continuing && battle.ended) {
            showResults(window, dataAccess, assets, view[0], resultsController, resultsViewModel);
        }
    }

    /** After a short pause for the last animation, swap the battle for the results screen. */
    private void showResults(GameWindow window, GameDataAccessInterface dataAccess,
                                    GameAssets assets, BattleView battleView,
                                    BattleResultsController resultsController,
                                    BattleResultsViewModel resultsViewModel) {
        Timer delay = new Timer(RESULTS_DELAY_MS, event -> {
            if (!window.isDisplayable()) {
                return;
            }
            BufferedImage backdrop = new BufferedImage(
                    Math.max(1, battleView.getWidth()), Math.max(1, battleView.getHeight()),
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g = backdrop.createGraphics();
            battleView.paint(g);
            g.dispose();

            BattleResultsView results = new BattleResultsView(resultsViewModel, backdrop,
                    () -> loadBattle(window, dataAccess, assets, false,
                            () -> dataAccess.load(encounters.prepareNextWave(assets.battle))),
                    () -> chooseParty(window, dataAccess),
                    window::requestExit);
            music.leave();
            resultsController.showResults();
            window.setContentPane(window.withSaveControls(results));
            window.validate();
            window.repaint();
        });
        delay.setRepeats(false);
        delay.start();
    }

    private static void showLoadError(GameWindow window, Throwable error, boolean continuing) {
        if (continuing) {
            window.showSavedLoadError(error);
            return;
        }
        JOptionPane.showMessageDialog(window.isVisible() ? window : null,
                "Could not load game:\n" + error.getMessage(), "Loading Error", JOptionPane.ERROR_MESSAGE);
    }
}
