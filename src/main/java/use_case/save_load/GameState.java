package use_case.save_load;

import entity.BattleSnapshot;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/** Everything in a save file: the battle, background, inventory, items used and save time. */
public final class GameState {
    public final String savedAt;
    public final int backgroundId;
    public final BattleSnapshot battle;
    public final Map<String, Integer> inventory;
    public final int itemsUsed;

    public GameState(String savedAt, int backgroundId, BattleSnapshot battle,
                     Map<String, Integer> inventory, int itemsUsed) {
        Instant.parse(savedAt);
        if (backgroundId < 1 || backgroundId > 24 || itemsUsed < 0) {
            throw new IllegalArgumentException("Invalid saved background or item count");
        }
        this.savedAt = savedAt;
        this.backgroundId = backgroundId;
        this.battle = Objects.requireNonNull(battle);
        this.inventory = Map.copyOf(inventory);
        this.itemsUsed = itemsUsed;
        this.inventory.forEach((item, quantity) -> {
            if (item.isBlank() || quantity < 0) {
                throw new IllegalArgumentException("Invalid inventory entry");
            }
        });
    }
}
