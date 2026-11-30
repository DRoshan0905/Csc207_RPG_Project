
package entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Battle {

    public final List<Fighter> players;
    public final List<Fighter> enemies;

    private final List<Fighter> turnOrder;
    private final DamagePolicy damagePolicy;
    private final int wave;
    private final Random buffRandom;

    private int turnIndex;
    private int turnsTaken;
    private boolean lastTurnCounted;

    public boolean ended;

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
    }

    public int getWave() {
        return wave;
    }

    /** True once the party has run away. Ends the battle without a winner. */
    public boolean isEscaped() {
        return escaped;
    }

    /** The party runs away; the battle ends and nobody wins. */
    public void escape() {
        escaped = true;
        ended = true;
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
        return message;
    }

    public String defend() {
        Fighter fighter = current();

        if (fighter == null || !fighter.alive()) {
            return "Nobody can defend.";
        }

        fighter.defend();
        return fighter.name + " is defending!";
    }

    /** How many turns have been completed in this battle, by heroes and enemies. */
    public int getTurnsTaken() {
        return turnsTaken;
    }

    public void next() {
        if (turnOrder.isEmpty()) {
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
            return;
        }

        turnIndex = (turnIndex + 1) % turnOrder.size();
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
