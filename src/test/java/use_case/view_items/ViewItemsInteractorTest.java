package use_case.view_items;

import entity.Fighter;
import entity.HealingItem;
import entity.Inventory;
import entity.ItemTarget;
import entity.ReviveItem;
import entity.Stat;
import entity.WeakenItem;
import org.junit.jupiter.api.Test;
import use_case.ItemDataAccessInterface;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the inventory listing and each item's eligible targets. */
class ViewItemsInteractorTest {
    private final Fighter warrior = new Fighter("Warrior", true, 100, 30, 20, 90);
    private final Fighter mage = new Fighter("Mage", true, 80, 20, 10, 70);
    private final Fighter bowman = new Fighter("Bowman", true, 90, 20, 10, 80);
    private final Fighter slime = new Fighter("Slime", false, 50, 15, 8, 60);
    private final Fighter bat = new Fighter("Bat", false, 50, 20, 8, 50);
    private final Inventory inventory = new Inventory();
    private ViewItemsOutputData output;

    @Test
    void presentsStockAndEligibleTargetsOnTheCorrectSide() {
        HealingItem potion = new HealingItem("Potion", 30);
        inventory.add(new ReviveItem("Revive"), 1);
        inventory.add(potion, 3);
        inventory.add(new WeakenItem("Hex Orb", Stat.ATTACK, 25), 2);
        mage.takeDamage(10);
        bowman.takeDamage(bowman.getMaxHp());
        bat.takeDamage(bat.getMaxHp());

        viewItems();

        assertEquals(3, output.getEntries().size());
        assertEntry(output.getEntries().get(0), "Revive", 1, false, Set.of(2));
        assertEntry(output.getEntries().get(1), "Potion", 3, false, Set.of(1));
        assertEntry(output.getEntries().get(2), "Hex Orb", 2, true, Set.of(0));
        assertEquals("Restores 30 HP", output.getEntries().get(1).getDescription());
        assertEquals(3, inventory.count(potion));
        assertEquals(70, mage.getHp());
        assertEquals(15, slime.getAttack());
    }

    @Test
    void omitsExhaustedItemsAndKeepsStockedItemsWithoutEligibleTargets() {
        HealingItem potion = new HealingItem("Potion", 30);
        inventory.add(potion, 1);
        inventory.consume(potion);
        inventory.add(new ReviveItem("Revive"), 1);

        viewItems();

        assertEquals(1, output.getEntries().size());
        assertEntry(output.getEntries().get(0), "Revive", 1, false, Set.of());
    }

    private void viewItems() {
        new ViewItemsInteractor(new FakeDataAccess(), result -> output = result).execute();
    }

    private void assertEntry(ViewItemsOutputData.Entry entry, String name, int count,
                             boolean enemyTarget, Set<Integer> usableTargets) {
        assertEquals(name, entry.getName());
        assertEquals(count, entry.getCount());
        assertEquals(enemyTarget, entry.isEnemyTarget());
        assertEquals(usableTargets, entry.getUsableTargets());
    }

    private class FakeDataAccess implements ItemDataAccessInterface {
        @Override
        public Inventory getInventory() {
            return inventory;
        }

        @Override
        public List<? extends ItemTarget> getHeroes() {
            return List.of(warrior, mage, bowman);
        }

        @Override
        public List<? extends ItemTarget> getEnemies() {
            return List.of(slime, bat);
        }

        @Override
        public String getCurrentFighterName() {
            return warrior.getName();
        }

        @Override
        public void recordItemUse(String message) {
            fail("Viewing items should not use or log an item");
        }

        @Override
        public boolean isHeroTurn() {
            return true;
        }
    }
}
