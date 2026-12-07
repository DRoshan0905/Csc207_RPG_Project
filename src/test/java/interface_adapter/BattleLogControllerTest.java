package interface_adapter;

import org.junit.jupiter.api.Test;
import use_case.battle_log.BattleLogOutputData;
import use_case.save_load.GameState;
import use_case.save_load.LoadGameInputBoundary;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the live and saved battle log data the controller returns. */
class BattleLogControllerTest {
    @Test
    void liveLogKeepsTheEntriesAndEndedFlagWithoutASavedTimestamp() {
        BattleLogController controller = new BattleLogController(
                () -> new BattleLogOutputData(List.of("Victory"), true, null));

        BattleLogViewData log = controller.read();

        assertEquals(List.of("Victory"), log.entries);
        assertTrue(log.battleEnded);
        assertNull(log.subtitle);
        assertThrows(UnsupportedOperationException.class, () -> log.entries.add("Changed"));
    }

    @Test
    void savedLogUsesItsDedicatedInputAndShowsTheCheckpointTimestamp() throws IOException {
        LoadGameController controller = new LoadGameController(new LoadGameInputBoundary() {
            @Override
            public boolean hasSave() {
                return true;
            }

            @Override
            public GameState execute() {
                throw new AssertionError("Viewing the log must use its own input method");
            }

            @Override
            public BattleLogOutputData loadLog() {
                return new BattleLogOutputData(List.of("Warrior defended"), false, "2026-12-03T12:00:00Z");
            }
        });

        assertTrue(controller.hasSave());
        BattleLogViewData log = controller.loadLog();

        assertEquals(List.of("Warrior defended"), log.entries);
        assertFalse(log.battleEnded);
        assertEquals("Saved 2026-12-03T12:00:00Z", log.subtitle);
    }
}
