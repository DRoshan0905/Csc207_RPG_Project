package use_case.next_turn;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests moving to the next turn by speed and detecting the end of battle. */
class NextTurnInteractorTest {

    private final Recorder presenter = new Recorder();

    @Test
    void movesToTheNextFighterBySpeed() {
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 90);
        Fighter slime = new Fighter("Slime", false, 50, 10, 5, 40);
        Battle battle = new Battle(List.of(hero), List.of(slime));

        new NextTurnInteractor(battle, presenter).execute();

        assertSame(slime, battle.current());
        assertEquals(1, battle.getTurnsTaken());
        assertFalse(presenter.output.isBattleEnded());
        assertEquals("Slime", presenter.output.getNextFighterName());
    }

    @Test
    void skipsDefeatedFighters() {
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 90);
        Fighter bat = new Fighter("Bat", false, 50, 10, 5, 60);
        Fighter slime = new Fighter("Slime", false, 50, 10, 5, 40);
        Battle battle = new Battle(List.of(hero), List.of(bat, slime));
        bat.takeDamage(bat.maxHp);

        new NextTurnInteractor(battle, presenter).execute();

        assertEquals("Slime", presenter.output.getNextFighterName());
    }

    @Test
    void reportsWhenTheBattleIsOver() {
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 90);
        Fighter slime = new Fighter("Slime", false, 50, 10, 5, 40);
        Battle battle = new Battle(List.of(hero), List.of(slime));
        slime.takeDamage(slime.maxHp);

        new NextTurnInteractor(battle, presenter).execute();

        assertTrue(battle.isEnded());
        assertTrue(presenter.output.isBattleEnded());
        assertEquals("", presenter.output.getNextFighterName());
        assertEquals(1, battle.getTurnsTaken());
    }

    private static final class Recorder implements NextTurnOutputBoundary {
        NextTurnOutputData output;

        @Override
        public void prepareSuccessView(NextTurnOutputData outputData) {
            output = outputData;
        }
    }
}
