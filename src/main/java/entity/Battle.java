
package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** One fight between heroes and enemies: turn order, attacks, defending, escape, log and outcome. */
public class Battle {

    private final List<Fighter> players;
    private final List<Fighter> enemies;

    private final TurnScheduler turnScheduler;
    private final DamagePolicy damagePolicy;
    private final boolean magePair;
    private final int wave;
    private final Random buffRandom;

    private final List<String> log = new ArrayList<>();
    private int turnsTaken;
    private boolean lastTurnCounted;

    private boolean ended;

    private boolean escaped;

    public Battle(List<Fighter> players, List<Fighter> enemies) {
        this(players, enemies, 1);
    }

    public Battle(List<Fighter> players, List<Fighter> enemies, int wave) {
        this(players, enemies, wave, new Random());
    }

    Battle(List<Fighter> players, List<Fighter> enemies,
           int wave, Random buffRandom) {
        this(players, enemies, wave, buffRandom,
                new BasicDamagePolicy());
    }

    Battle(List<Fighter> players, List<Fighter> enemies,
           int wave, Random buffRandom, DamagePolicy damagePolicy) {

        java.util.Set<HeroDefinition> roster = java.util.EnumSet.noneOf(HeroDefinition.class);
        for (Fighter player : players) {
            HeroDefinition.findById(player.assetId).ifPresent(roster::add);
        }
        boolean warriorPair = HeroDefinition.hasPair(roster, HeroDefinition.PairType.WARRIOR);
        magePair = HeroDefinition.hasPair(roster, HeroDefinition.PairType.MAGE);
        players.forEach(player -> player.setWarriorPair(warriorPair));
        this.players = players;
        this.enemies = enemies;
        this.wave = wave;
        this.buffRandom = java.util.Objects.requireNonNull(buffRandom);
        this.damagePolicy = java.util.Objects.requireNonNull(damagePolicy);

        List<Fighter> fighters = new ArrayList<>(players);
        fighters.addAll(enemies);
        this.turnScheduler = new TurnScheduler(fighters, new SpeedTurnOrderPolicy());
        ended = false;

        recordEvent("Encounter begins.");
    }

    public List<String> getLog() {
        return List.copyOf(log);
    }

    public void recordEvent(String message) {
        int eventTurn = lastTurnCounted ? turnsTaken : turnsTaken + 1;
        log.add("Wave " + wave + ", turn " + eventTurn + ": " + message);
    }

    public void carryLogFrom(Battle previous) {
        log.addAll(0, previous.log);
    }

    public BattleSnapshot snapshot() {
        List<Fighter> roster = new ArrayList<>(players);
        roster.addAll(enemies);
        Map<Fighter, String> ids = new HashMap<>();
        List<BattleSnapshot.FighterState> savedPlayers = new ArrayList<>();
        List<BattleSnapshot.FighterState> savedEnemies = new ArrayList<>();
        for (int index = 0; index < roster.size(); index++) {
            Fighter fighter = roster.get(index);
            String id = Integer.toString(index);
            ids.put(fighter, id);
            (fighter.player ? savedPlayers : savedEnemies).add(fighter.snapshot(id));
        }
        List<String> order = new ArrayList<>();
        turnScheduler.savedOrder().forEach(fighter -> order.add(ids.get(fighter)));
        return new BattleSnapshot(wave, savedPlayers, savedEnemies, order, turnScheduler.savedIndex(),
                ended, escaped, turnsTaken, lastTurnCounted, log);
    }

    public static Battle restore(BattleSnapshot state) {
        Map<String, Fighter> roster = new HashMap<>();
        List<Fighter> players = restoreTeam(state.players, roster);
        List<Fighter> enemies = restoreTeam(state.enemies, roster);
        Battle battle = new Battle(players, enemies, state.wave);
        List<Fighter> order = new ArrayList<>();
        state.turnOrder.forEach(id -> order.add(roster.get(id)));
        battle.turnScheduler.restore(order, state.cursor);
        battle.turnsTaken = state.turnsTaken;
        battle.lastTurnCounted = state.lastTurnCounted;
        battle.ended = state.ended;
        battle.escaped = state.escaped;
        battle.log.clear();
        battle.log.addAll(state.log);
        return battle;
    }

    private static List<Fighter> restoreTeam(List<BattleSnapshot.FighterState> states, Map<String, Fighter> roster) {
        List<Fighter> fighters = new ArrayList<>();
        for (BattleSnapshot.FighterState state : states) {
            Fighter fighter = Fighter.restore(state);
            fighters.add(fighter);
            roster.put(state.id, fighter);
        }
        return fighters;
    }

    public int getWave() {
        return wave;
    }

    /** True once the party has run away. Ends the battle without a winner. */
    /** The heroes, in party order. Read-only; change fighters through their own methods. */
    public List<Fighter> getPlayers() {
        return java.util.Collections.unmodifiableList(players);
    }

    /** The enemies, in display order. Read-only. */
    public List<Fighter> getEnemies() {
        return java.util.Collections.unmodifiableList(enemies);
    }

    /** True once the battle is won, lost or escaped. */
    public boolean isEnded() {
        return ended;
    }

    public boolean isEscaped() {
        return escaped;
    }

    /** The party runs away; the battle ends and nobody wins. */
    public void escape() {
        escaped = true;
        ended = true;
    }

    public boolean isVictory() {
        return ended && !escaped
                && players.stream().anyMatch(Fighter::alive)
                && enemies.stream().noneMatch(Fighter::alive);
    }

    public Fighter current() {
        return ended ? null : turnScheduler.current();
    }

    public boolean isValidTarget(Fighter attacker, Fighter target) {
        if (ended || attacker == null || target == null) {
            return false;
        }

        if (!attacker.alive() || !target.alive()) {
            return false;
        }

        if (attacker == target || attacker.player == target.player) {
            return false;
        }

        if (attacker.player) {
            return players.contains(attacker) && enemies.contains(target);
        }

        return enemies.contains(attacker) && players.contains(target);
    }

    public String attack(Fighter target) {
        return attackWithPolicy(target, damagePolicy);
    }

    public boolean hasMagePair() {
        return magePair;
    }

    public String attackWithPolicy(Fighter target, DamagePolicy policy) {
        java.util.Objects.requireNonNull(policy);
        Fighter attacker = current();

        if (attacker == null) {
            return "Nobody can attack.";
        }

        if (!isValidTarget(attacker, target)) {
            return "Invalid target.";
        }

        int damage = policy.calculate(attacker, target);
        if (magePair && attacker.player && policy instanceof SkillDamagePolicy) {
            damage += damage / 10;
        }
        damage = Math.max(1, damage);
        damage = Math.min(damage, target.getHp());

        target.takeDamage(damage);
        target.stopDefending();

        String message = attacker.name
                + " dealt "
                + damage
                + " damage to "
                + target.name
                + ".";

        if (!target.alive()) {
            message += "\n" + target.name + " was defeated!";

            if (attacker.player && enemies.contains(target)) {
                String reward = attacker.recordFinishingBlow(buffRandom);

                if (!reward.isEmpty()) {
                    message += "\n" + reward;
                }
            }
        }

        updateBattleState();
        recordEvent(message);
        if (ended) {
            recordEvent(prompt());
        }
        return message;
    }

    public String defend() {
        Fighter fighter = current();

        if (fighter == null || !fighter.alive()) {
            return "Nobody can defend.";
        }

        fighter.defend();
        String message = fighter.name + " is defending!";
        recordEvent(message);
        return message;
    }

    /** How many turns have been completed in this battle, by heroes and enemies. */
    public int getTurnsTaken() {
        return turnsTaken;
    }

    public void next() {
        if (turnScheduler.current() == null) {
            return;
        }

        if (ended) {
            // The turn that ended the battle still counts, but only once.
            if (!lastTurnCounted) {
                turnsTaken++;
                lastTurnCounted = true;
            }
            return;
        }

        turnsTaken++;

        updateBattleState();

        if (ended) {
            lastTurnCounted = true;
            recordEvent(prompt());
            return;
        }

        turnScheduler.advance();
    }

    public List<Fighter> preview(int amount) {
        return ended ? new ArrayList<>() : turnScheduler.preview(amount);
    }

    private void updateBattleState() {
        boolean playersAlive =
                players.stream().anyMatch(Fighter::alive);

        boolean enemiesAlive =
                enemies.stream().anyMatch(Fighter::alive);

        ended = escaped || !playersAlive || !enemiesAlive;
    }

    public String prompt() {
        if (escaped) {
            return "The party escaped!";
        }

        if (players.stream().noneMatch(Fighter::alive)) {
            return "Your party was defeated.";
        }

        if (enemies.stream().noneMatch(Fighter::alive)) {
            return "Enemy party defeated!";
        }

        Fighter fighter = current();

        if (fighter == null) {
            return "";
        }

        if (fighter.player) {
            return fighter.name + "'s turn.";
        }

        return fighter.name + " is preparing to attack.";
    }
}
