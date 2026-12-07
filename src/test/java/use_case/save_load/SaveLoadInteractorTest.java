package use_case.save_load;

import entity.Battle;
import entity.Fighter;
import entity.HealingItem;
import entity.Inventory;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests saving and loading games through the repository, including errors. */
class SaveLoadInteractorTest {
    private final RecordingRepository repository = new RecordingRepository();
    private final Instant savedAt = Instant.parse("2026-12-01T17:00:00Z");
    private final LoadGameInteractor load = new LoadGameInteractor(repository);
    private final Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90, false, "warrior");
    private final Fighter enemy = new Fighter("Slime", false, 50, 15, 8, 60, false, "slime");
    private final Battle battle = new Battle(List.of(hero), List.of(enemy));
    private final Inventory inventory = new Inventory();
    private final SaveGameInteractor save = saveInteractor(0);

    @Test
    void captureUsesTheInjectedClockAndKeepsOnlyThisBattlesItemUseCount() {
        HealingItem potion = new HealingItem("Potion", 30);
        inventory.add(potion, 3);
        inventory.consume(potion);
        int itemsUsedAtStart = inventory.getUsedCount();
        inventory.consume(potion);
        battle.defend();
        battle.next();

        GameState checkpoint = saveInteractor(itemsUsedAtStart).capture();
        hero.takeDamage(10);
        inventory.consume(potion);

        assertEquals(savedAt.toString(), checkpoint.savedAt);
        assertEquals(19, checkpoint.backgroundId);
        assertEquals(1, checkpoint.itemsUsed);
        assertEquals(1, checkpoint.inventory.get("Potion"));
        assertEquals(100, checkpoint.battle.players.get(0).hp);
        assertEquals(checkpoint.battle.enemies.get(0).id, checkpoint.battle.turnOrder.get(checkpoint.battle.cursor));
        assertFalse(save.hasSave());
    }

    @Test
    void executeWritesTheCapturedStateAndMakesTheSlotAvailable() throws IOException {
        GameState checkpoint = save.capture();

        save.execute(checkpoint);

        assertSame(checkpoint, repository.state);
        assertTrue(save.hasSave());
    }

    @Test
    void loadReadsAnExistingSlotThroughTheRepository() throws IOException {
        assertFalse(load.hasSave());
        GameState checkpoint = new GameState(savedAt.toString(), 19, battle.snapshot(), inventory.snapshot(), 0);
        repository.state = checkpoint;

        assertTrue(load.hasSave());
        assertSame(checkpoint, load.execute());
    }

    @Test
    void savedLogExposesTheSavedEntriesAndTimestamp() throws IOException {
        GameState checkpoint = save.capture();
        repository.state = checkpoint;

        assertEquals(checkpoint.battle.log, load.loadLog().entries);
        assertEquals(checkpoint.savedAt, load.loadLog().savedAt);
    }

    @Test
    void loadPassesAMissingSlotErrorToTheCaller() {
        assertFalse(load.hasSave());
        assertSame(repository.missingSlot, assertThrows(IOException.class, load::execute));
    }

    @Test
    void savePassesAWriteFailureToTheCaller() {
        GameState checkpoint = save.capture();
        repository.writeFailure = new IOException("Could not write checkpoint");

        assertSame(repository.writeFailure, assertThrows(IOException.class, () -> save.execute(checkpoint)));
        assertFalse(save.hasSave());
    }

    private SaveGameInteractor saveInteractor(int itemsUsedAtStart) {
        return new SaveGameInteractor(repository, Clock.fixed(savedAt, ZoneOffset.UTC),
                battle, inventory, 19, itemsUsedAtStart);
    }

    private static final class RecordingRepository implements GameSaveRepository {
        private final IOException missingSlot = new IOException("No saved game");
        private IOException writeFailure;
        private GameState state;

        @Override
        public boolean exists() {
            return state != null;
        }

        @Override
        public void save(GameState state) throws IOException {
            if (writeFailure != null) {
                throw writeFailure;
            }
            this.state = state;
        }

        @Override
        public GameState load() throws IOException {
            if (!exists()) {
                throw missingSlot;
            }
            return state;
        }
    }
}
