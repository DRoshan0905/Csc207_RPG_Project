package use_case;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the Combat use case's attack and defend actions. */
class CombatInteractorTest {
    private final Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90);
    private final Fighter ally = new Fighter("Mage", true, 80, 20, 10, 70);
    private final Fighter enemy = new Fighter("Slime", false, 50, 15, 8, 60);
    private final Battle battle = new Battle(List.of(hero, ally), List.of(enemy));
    private final Combat.InputBoundary combat = new Combat.Interactor();
    private final RecordingOutput presenter = new RecordingOutput();

    @Test
    void attackDamagesTheChosenEnemyAndReportsSuccess() {
        combat.execute(new Combat.Attack(battle, presenter), enemy);

        assertEquals(24, enemy.getHp());
        assertSame(hero, battle.current());
        assertEquals("Warrior dealt 26 damage to Slime.", presenter.success);
        assertNull(presenter.failure);
    }

    @Test
    void attackRejectsAnAllyAndLeavesHealthIntact() {
        combat.execute(new Combat.Attack(battle, presenter), ally);

        assertEquals(80, ally.getHp());
        assertEquals(50, enemy.getHp());
        assertEquals("Choose a living enemy target.", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void defendGuardsOnlyTheActiveFighter() {
        combat.execute(new Combat.Defend(battle, presenter), hero);

        assertTrue(hero.guarding);
        assertFalse(ally.guarding);
        assertFalse(enemy.guarding);
        assertSame(hero, battle.current());
        assertEquals("Warrior is defending!", presenter.success);
        assertNull(presenter.failure);
    }

    @Test
    void defendReportsFailureWhenThereIsNoActiveFighter() {
        battle.escape();

        combat.execute(new Combat.Defend(battle, presenter), hero);

        assertFalse(hero.guarding);
        assertEquals("No active fighter.", presenter.failure);
        assertNull(presenter.success);
    }

    private static final class RecordingOutput implements Combat.OutputBoundary {
        private String success;
        private String failure;

        @Override
        public void success(String message) {
            success = message;
        }

        @Override
        public void fail(String message) {
            failure = message;
        }
    }
}
