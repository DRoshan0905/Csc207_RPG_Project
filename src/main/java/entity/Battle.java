
package entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Battle {

    public final List<Fighter> players;
    public final List<Fighter> enemies;

    private final List<Fighter> turnOrder;
    private final DamagePolicy damagePolicy;
    private final int wave;
    private final Random buffRandom;

    private int turnIndex;
    private int turnNumber = 1;
    private final List<String> log = new ArrayList<>();

    public boolean ended;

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

        this.players = players;
        this.enemies = enemies;
        this.wave = wave;
        this.buffRandom = java.util.Objects.requireNonNull(buffRandom);
        this.damagePolicy = java.util.Objects.requireNonNull(damagePolicy);

        this.turnOrder = new ArrayList<>();
        turnOrder.addAll(players);
        turnOrder.addAll(enemies);

        turnOrder.sort(
                Comparator.comparingInt(
                        (Fighter fighter) -> fighter.speed
                ).reversed()
        );

        turnIndex = 0;
        ended = false;

        skipDeadFighters();
        recordEvent("Encounter begins.");
    }

    public List<String> getLog() {
        return List.copyOf(log);
    }

    public void recordEvent(String message) {
        log.add("Wave " + wave + ", turn " + turnNumber + ": " + message);
    }

    public void carryLogFrom(Battle previous) {
        log.addAll(0, previous.log);
    }

    public GameState snapshot(String savedAt, int backgroundId, Inventory inventory) {
        List<Fighter> roster = new ArrayList<>(players);
        roster.addAll(enemies);
        Map<Fighter, String> ids = new HashMap<>();
        List<GameState.FighterState> savedPlayers = new ArrayList<>();
        List<GameState.FighterState> savedEnemies = new ArrayList<>();
        for (int index = 0; index < roster.size(); index++) {
            Fighter fighter = roster.get(index);
            String id = Integer.toString(index);
            ids.put(fighter, id);
            (fighter.player ? savedPlayers : savedEnemies).add(fighter.snapshot(id));
        }
        List<String> order = new ArrayList<>();
        turnOrder.forEach(fighter -> order.add(ids.get(fighter)));
        return new GameState(savedAt, backgroundId, wave, savedPlayers, savedEnemies,
                order, turnIndex, ended, turnNumber, log, inventory.snapshot());
    }

    public static Battle restore(GameState state) {
        state.validate();
        Map<String, Fighter> roster = new HashMap<>();
        List<Fighter> players = restoreTeam(state.players, roster);
        List<Fighter> enemies = restoreTeam(state.enemies, roster);
        Battle battle = new Battle(players, enemies, state.wave);
        battle.turnOrder.clear();
        state.turnOrder.forEach(id -> battle.turnOrder.add(roster.get(id)));
        battle.turnIndex = state.cursor;
        battle.turnNumber = state.turnNumber;
        battle.ended = state.ended;
        battle.log.clear();
        battle.log.addAll(state.log);
        return battle;
    }

    private static List<Fighter> restoreTeam(List<GameState.FighterState> states, Map<String, Fighter> roster) {
        List<Fighter> fighters = new ArrayList<>();
        for (GameState.FighterState state : states) {
            Fighter fighter = Fighter.restore(state);
            fighters.add(fighter);
            roster.put(state.id, fighter);
        }
        return fighters;
    }

    public int getWave() {
        return wave;
    }

    public boolean isVictory() {
        return ended
                && players.stream().anyMatch(Fighter::alive)
                && enemies.stream().noneMatch(Fighter::alive);
    }

    public Fighter current() {
        if (ended || turnOrder.isEmpty()) {
            return null;
        }

        return turnOrder.get(turnIndex);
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

    public void next() {
        if (ended || turnOrder.isEmpty()) {
            return;
        }

        updateBattleState();

        if (ended) {
            recordEvent(prompt());
            return;
        }

        turnIndex = (turnIndex + 1) % turnOrder.size();
        turnNumber++;
        skipDeadFighters();
    }

    private void skipDeadFighters() {
        if (turnOrder.isEmpty()) {
            return;
        }

        int checked = 0;

        while (!turnOrder.get(turnIndex).alive()
                && checked < turnOrder.size()) {

            turnIndex = (turnIndex + 1) % turnOrder.size();
            checked++;
        }
    }

    public List<Fighter> preview(int amount) {
        List<Fighter> result = new ArrayList<>();

        if (ended || turnOrder.isEmpty() || amount <= 0) {
            return result;
        }

        int index = turnIndex;

        if (turnOrder.stream().noneMatch(Fighter::alive)) {
            return result;
        }

        while (result.size() < amount) {
            Fighter fighter = turnOrder.get(index);

            if (fighter.alive()) {
                result.add(fighter);
            }

            index = (index + 1) % turnOrder.size();
        }

        return result;
    }

    private void updateBattleState() {
        boolean playersAlive =
                players.stream().anyMatch(Fighter::alive);

        boolean enemiesAlive =
                enemies.stream().anyMatch(Fighter::alive);

        ended = !playersAlive || !enemiesAlive;
    }

    public String prompt() {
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
