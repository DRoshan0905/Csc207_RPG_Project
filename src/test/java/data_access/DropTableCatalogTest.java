package data_access;

import entity.DropTable;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the drop table for each enemy, boss drops and unknown names. */
class DropTableCatalogTest {

    private final ItemCatalog items = new ItemCatalog();
    private final DropTableCatalog catalog = new DropTableCatalog(items);

    @Test
    void eachStarterEnemyHasATable() {
        for (String name : new String[] {"Slime", "Bat", "Mushroom"}) {
            DropTable table = catalog.forEnemy(new Fighter(name, false, 50, 10, 5, 10));
            assertFalse(table.getDrops().isEmpty(), name);
        }
    }

    @Test
    void dropsUseTheCatalogItems() {
        DropTable slime = catalog.forEnemy(new Fighter("Slime", false, 50, 10, 5, 10));

        assertSame(items.item("Potion"), slime.roll(0.0));
    }

    @Test
    void bossesAlwaysDropSomething() {
        Fighter boss = new Fighter("Slime Boss", false, 200, 20, 5, 10, true);
        DropTable table = catalog.forEnemy(boss);

        for (double roll = 0; roll < 1; roll += 0.05) {
            assertNotNull(table.roll(roll), "roll " + roll);
        }
    }

    @Test
    void unknownEnemyDropsNothing() {
        assertSame(DropTable.NONE, catalog.forEnemy(new Fighter("Dragon", false, 50, 10, 5, 10)));
    }

    @Test
    void unknownItemNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> items.item("Elixir"));
    }
}
