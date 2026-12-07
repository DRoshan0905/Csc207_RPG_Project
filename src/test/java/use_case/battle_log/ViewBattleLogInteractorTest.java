package use_case.battle_log;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that the battle log use case returns an independent copy of the log. */
class ViewBattleLogInteractorTest {
    @Test
    void returnsAnIndependentLogWithTheCurrentBattleStatus() {
        Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90);
        Fighter enemy = new Fighter("Slime", false, 10, 15, 8, 60);
        Battle battle = new Battle(List.of(hero), List.of(enemy));
        ViewBattleLogInteractor interactor = new ViewBattleLogInteractor(battle);
        BattleLogOutputData before = interactor.execute();

        battle.attack(enemy);
        BattleLogOutputData after = interactor.execute();

        assertFalse(before.battleEnded);
        assertEquals(List.of("Wave 1, turn 1: Encounter begins."), before.entries);
        assertTrue(after.battleEnded);
        assertEquals(battle.getLog(), after.entries);
        assertNull(after.savedAt);
    }
}
