package use_case.save_load;

import entity.Battle;
import entity.Inventory;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;

/** Captures the battle and inventory as a GameState and saves it through the repository. */
public final class SaveGameInteractor implements SaveGameInputBoundary {
    private final GameSaveRepository repository;
    private final Clock clock;
    private final Battle battle;
    private final Inventory inventory;
    private final int backgroundId;
    private final int itemsUsedAtStart;

    public SaveGameInteractor(GameSaveRepository repository, Clock clock, Battle battle,
                              Inventory inventory, int backgroundId, int itemsUsedAtStart) {
        this.repository = repository;
        this.clock = clock;
        this.battle = battle;
        this.inventory = inventory;
        this.backgroundId = backgroundId;
        this.itemsUsedAtStart = itemsUsedAtStart;
    }

    @Override
    public boolean hasSave() {
        return repository.exists();
    }

    /** Call on the game thread while combat is paused at a completed action. */
    @Override
    public GameState capture() {
        return new GameState(Instant.now(clock).toString(), backgroundId, battle.snapshot(),
                inventory.snapshot(), inventory.getUsedCount() - itemsUsedAtStart);
    }

    /** The detached snapshot can safely be written on a background thread. */
    @Override
    public void execute(GameState state) throws IOException {
        repository.save(state);
    }
}
