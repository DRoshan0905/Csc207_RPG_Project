package data_access;

import entity.DropTable;
import entity.Fighter;
import entity.ItemDrop;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Drop tables by enemy type. Bosses share one table with a guaranteed drop. */
public class DropTableCatalog {
    private final Map<String, DropTable> byName = new HashMap<>();
    private final DropTable bossTable;

    public DropTableCatalog(ItemCatalog items) {
        // To change what an enemy drops, edit its table here.
        byName.put("Slime", new DropTable(List.of(
                new ItemDrop(items.item("Potion"), 0.40))));
        byName.put("Bat", new DropTable(List.of(
                new ItemDrop(items.item("Potion"), 0.30),
                new ItemDrop(items.item("Super Potion"), 0.10))));
        byName.put("Mushroom", new DropTable(List.of(
                new ItemDrop(items.item("Potion"), 0.25),
                new ItemDrop(items.item("Revive"), 0.15))));

        bossTable = new DropTable(List.of(
                new ItemDrop(items.item("Super Potion"), 0.60),
                new ItemDrop(items.item("Revive"), 0.40)));
    }

    /** The table for this enemy, or DropTable.NONE for an unknown type. */
    public DropTable forEnemy(Fighter enemy) {
        if (enemy.isBoss()) {
            return bossTable;
        }
        return byName.getOrDefault(enemy.name, DropTable.NONE);
    }
}
