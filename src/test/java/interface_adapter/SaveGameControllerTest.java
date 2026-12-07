package interface_adapter;

import entity.Battle;
import entity.EnemyDefinition;
import entity.HeroDefinition;
import org.junit.jupiter.api.Test;
import use_case.save_load.GameState;
import use_case.save_load.SaveGameInputBoundary;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that a pending save uses the checkpoint captured before combat changed. */
class SaveGameControllerTest {
    @Test
    void pendingWriteUsesTheCheckpointCapturedBeforeCombatChanges() throws IOException {
        Battle battle = new Battle(List.of(HeroDefinition.WARRIOR.createFighter()),
                List.of(EnemyDefinition.SLIME.createFighter()));
        RecordingSave interactor = new RecordingSave(battle);
        SaveGameController controller = new SaveGameController(interactor);

        SaveGameController.PendingSave first = controller.capture();
        assertFalse(controller.hasSave());
        battle.recordEvent("Later turn");
        SaveGameController.PendingSave second = controller.capture();

        first.write();
        assertTrue(controller.hasSave());
        assertFalse(interactor.written.battle.log.stream().anyMatch(entry -> entry.endsWith("Later turn")));

        second.write();
        assertTrue(interactor.written.battle.log.stream().anyMatch(entry -> entry.endsWith("Later turn")));
    }

    @Test
    void pendingWritePropagatesThePersistenceError() {
        IOException diskError = new IOException("Disk unavailable");
        SaveGameController controller = new SaveGameController(new SaveGameInputBoundary() {
            @Override
            public boolean hasSave() {
                return false;
            }

            @Override
            public GameState capture() {
                return null;
            }

            @Override
            public void execute(GameState state) throws IOException {
                throw diskError;
            }
        });

        SaveGameController.PendingSave pending = controller.capture();

        assertSame(diskError, assertThrows(IOException.class, pending::write));
    }

    private static final class RecordingSave implements SaveGameInputBoundary {
        private final Battle battle;
        private GameState written;

        private RecordingSave(Battle battle) {
            this.battle = battle;
        }

        @Override
        public boolean hasSave() {
            return written != null;
        }

        @Override
        public GameState capture() {
            return new GameState("2026-12-03T12:00:00Z", 1, battle.snapshot(), Map.of(), 0);
        }

        @Override
        public void execute(GameState state) {
            written = state;
        }
    }
}
