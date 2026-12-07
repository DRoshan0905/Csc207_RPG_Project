package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests the turn and item-use counts shown on the results screen. */
class BattleStatsTest {

    @Test
    void countsEachCompletedTurn() {
        Battle battle = new Battle(
                List.of(new Fighter("Warrior", true, 100, 20, 10, 50)),
                List.of(new Fighter("Slime", false, 50, 10, 5, 10)));

        assertEquals(0, battle.getTurnsTaken());
        battle.next();
        battle.next();
        battle.next();

        assertEquals(3, battle.getTurnsTaken());
    }

    @Test
    void stopsCountingOnceBattleHasEnded() {
        Fighter slime = new Fighter("Slime", false, 1, 10, 5, 10);
        Battle battle = new Battle(
                List.of(new Fighter("Warrior", true, 100, 20, 10, 50)), List.of(slime));

        battle.attack(slime); // ends the battle
        battle.next();        // the winning turn is still counted
        battle.next();        // nothing happens after the end

        assertEquals(1, battle.getTurnsTaken());
    }

    @Test
    void inventoryCountsItemsUsed() {
        Inventory inventory = new Inventory();
        Item potion = new HealingItem("Potion", 30);
        inventory.add(potion, 3);

        inventory.consume(potion);
        inventory.consume(potion);

        assertEquals(2, inventory.getUsedCount());
        assertEquals(1, inventory.count(potion));
    }

    @Test
    void failedConsumeIsNotCounted() {
        Inventory inventory = new Inventory();
        Item potion = new HealingItem("Potion", 30);

        assertThrows(IllegalStateException.class, () -> inventory.consume(potion));
        assertEquals(0, inventory.getUsedCount());
    }
}
