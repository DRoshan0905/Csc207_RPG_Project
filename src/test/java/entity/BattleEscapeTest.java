package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that escaping ends a battle without a winner. */
class BattleEscapeTest {

    private Battle battle() {
        return new Battle(
                List.of(new Fighter("Warrior", true, 100, 20, 10, 50)),
                List.of(new Fighter("Slime", false, 50, 10, 5, 10)));
    }

    @Test
    void escapingEndsTheBattleWithoutAWinner() {
        Battle battle = battle();

        battle.escape();

        assertTrue(battle.isEnded());
        assertTrue(battle.isEscaped());
        assertFalse(battle.isVictory());
        assertNull(battle.current());
        assertEquals("The party escaped!", battle.prompt());
    }

    @Test
    void battleStaysOverAfterEscapeEvenIfTurnAdvances() {
        Battle battle = battle();

        battle.escape();
        battle.next();

        assertTrue(battle.isEnded());
    }

    @Test
    void newBattleHasNotEscaped() {
        assertFalse(battle().isEscaped());
    }
}
