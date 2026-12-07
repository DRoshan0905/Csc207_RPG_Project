package entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that Battle's teams and ended flag cannot be changed from outside. */
class BattleEncapsulationTest {
    private final Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
    private final Fighter slime = new Fighter("Slime", false, 50, 10, 5, 40);
    private final Battle battle = new Battle(List.of(hero), List.of(slime));

    @Test
    void fieldsArePrivate() {
        for (Field field : Battle.class.getDeclaredFields()) {
            assertTrue(Modifier.isPrivate(field.getModifiers()),
                    "Battle." + field.getName() + " should be private");
        }
    }

    @Test
    void teamsCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> battle.getPlayers().clear());
        assertThrows(UnsupportedOperationException.class, () -> battle.getEnemies().add(hero));
    }

    @Test
    void endedChangesOnlyThroughBattleMethods() {
        assertFalse(battle.isEnded());

        battle.escape();

        assertTrue(battle.isEnded());
    }

    @Test
    void readOnlyListsStillShowTheFighters() {
        assertEquals(List.of(hero), battle.getPlayers());
        assertEquals(List.of(slime), battle.getEnemies());
    }
}
