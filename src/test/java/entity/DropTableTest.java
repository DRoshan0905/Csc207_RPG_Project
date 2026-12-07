package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests rolling a drop table, its probabilities and stacking dropped items. */
class DropTableTest {

    private final Item potion = new HealingItem("Potion", 30);
    private final Item revive = new ReviveItem("Revive");
    private final DropTable table = new DropTable(List.of(
            new ItemDrop(potion, 0.30),
            new ItemDrop(revive, 0.10)));

    @Test
    void rollPicksItemByItsSliceOfTheRange() {
        assertSame(potion, table.roll(0.0));
        assertSame(potion, table.roll(0.299));
        assertSame(revive, table.roll(0.30));
        assertSame(revive, table.roll(0.399));
    }

    @Test
    void restOfTheRangeDropsNothing() {
        assertNull(table.roll(0.40));
        assertNull(table.roll(0.999));
    }

    @Test
    void emptyTableNeverDrops() {
        assertNull(DropTable.NONE.roll(0.0));
    }

    @Test
    void chancesMayNotAddUpToMoreThanOne() {
        assertThrows(IllegalArgumentException.class, () -> new DropTable(List.of(
                new ItemDrop(potion, 0.7), new ItemDrop(revive, 0.4))));
    }

    @Test
    void chanceMustBeBetweenZeroAndOne() {
        assertThrows(IllegalArgumentException.class, () -> new ItemDrop(potion, 1.5));
        assertThrows(IllegalArgumentException.class, () -> new ItemDrop(potion, -0.1));
    }

    @Test
    void itemsWithTheSameNameStackInInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new HealingItem("Potion", 30), 2);

        // e.g. a drop created by the next wave's catalog
        inventory.add(new HealingItem("Potion", 30), 1);

        assertEquals(1, inventory.available().size());
        assertEquals(3, inventory.count(inventory.find("Potion")));
    }
}
