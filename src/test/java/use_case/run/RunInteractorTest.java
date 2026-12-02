package use_case.run;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RunInteractorTest {

    private final Recorder presenter = new Recorder();

    private static Fighter hero(int speed) {
        return new Fighter("Bowman", true, 100, 20, 10, speed);
    }

    private static Fighter enemy(int speed) {
        return new Fighter("Slime", false, 50, 10, 5, speed);
    }

    @Test
    void chanceComparesAverageSpeeds() {
        Battle battle = new Battle(List.of(hero(60), hero(40)), List.of(enemy(50)));

        // The two Bowmen have effective speeds of 66 and 44.
        assertEquals(55.0 / 105.0, RunInteractor.escapeChance(battle), 1e-9);

        Fighter warrior = new Fighter("Warrior", true, 100, 20, 10, 40);
        Battle distinctParty = new Battle(List.of(hero(60), warrior), List.of(enemy(50)));
        assertEquals(0.5, RunInteractor.escapeChance(distinctParty), 1e-9);
    }

    @Test
    void chanceIsCappedAtNinetyPercent() {
        Battle battle = new Battle(List.of(hero(100)), List.of(enemy(1)));

        assertEquals(0.9, RunInteractor.escapeChance(battle), 1e-9);
    }

    @Test
    void chanceIsAtLeastTwentyPercent() {
        Battle battle = new Battle(List.of(hero(1)), List.of(enemy(100)));

        assertEquals(0.2, RunInteractor.escapeChance(battle), 1e-9);
    }

    @Test
    void defeatedFightersDoNotCount() {
        Fighter slowEnemy = enemy(10);
        Fighter fastEnemy = enemy(90);
        Battle battle = new Battle(List.of(hero(60)), List.of(slowEnemy, fastEnemy));
        fastEnemy.takeDamage(fastEnemy.maxHp);

        // party 60 vs enemies 10 -> 60/70, capped at 0.9 is not reached
        assertEquals(60.0 / 70.0, RunInteractor.escapeChance(battle), 1e-9);
    }

    @Test
    void escapesWhenRollIsBelowChance() {
        Battle battle = new Battle(List.of(hero(60)), List.of(enemy(40)));

        new RunInteractor(battle, presenter, () -> 0.59).execute();

        assertTrue(presenter.output.isEscaped());
        assertEquals(60, presenter.output.getChancePercent());
        assertEquals("Bowman", presenter.output.getRunnerName());
        assertTrue(battle.isEscaped());
        assertTrue(battle.ended);
    }

    @Test
    void escapingCountsAsOneTurn() {
        Battle battle = new Battle(List.of(hero(60)), List.of(enemy(40)));

        new RunInteractor(battle, presenter, () -> 0.0).execute();

        assertEquals(1, battle.getTurnsTaken());
        assertEquals(List.of("Wave 1, turn 1: Encounter begins.",
                "Wave 1, turn 1: Bowman led the party away. You escaped!"), battle.getLog());
    }

    @Test
    void failedRunLeavesTurnForTheCallerToEnd() {
        Battle battle = new Battle(List.of(hero(60)), List.of(enemy(40)));
        Fighter runner = battle.current();

        new RunInteractor(battle, presenter, () -> 0.99).execute();

        assertEquals(0, battle.getTurnsTaken());
        assertSame(runner, battle.current());
        assertEquals("Wave 1, turn 1: Bowman tried to run (60% chance) but couldn't get away!",
                battle.getLog().get(1));
    }

    @Test
    void failsWhenRollIsAtOrAboveChance() {
        Battle battle = new Battle(List.of(hero(60)), List.of(enemy(40)));

        new RunInteractor(battle, presenter, () -> 0.6).execute();

        assertFalse(presenter.output.isEscaped());
        assertFalse(battle.ended);
        assertNull(presenter.error);
    }

    @Test
    void cannotRunFromBoss() {
        Fighter boss = new Fighter("King Slime", false, 300, 30, 15, 5, true);
        Battle battle = new Battle(List.of(hero(60)), List.of(boss));

        new RunInteractor(battle, presenter, () -> 0.0).execute();

        assertEquals("You can't run from a boss!", presenter.error);
        assertNull(presenter.output);
        assertFalse(battle.ended);
    }

    @Test
    void cannotRunOnEnemyTurn() {
        // the enemy is faster, so it acts first
        Battle battle = new Battle(List.of(hero(10)), List.of(enemy(90)));

        new RunInteractor(battle, presenter, () -> 0.0).execute();

        assertEquals("You can't run right now.", presenter.error);
        assertFalse(battle.ended);
    }

    @Test
    void cannotRunAfterBattleEnded() {
        Battle battle = new Battle(List.of(hero(60)), List.of(enemy(40)));
        battle.escape();

        new RunInteractor(battle, presenter, () -> 0.0).execute();

        assertEquals("You can't run right now.", presenter.error);
    }

    private static final class Recorder implements RunOutputBoundary {
        RunOutputData output;
        String error;

        @Override
        public void prepareSuccessView(RunOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }
}
