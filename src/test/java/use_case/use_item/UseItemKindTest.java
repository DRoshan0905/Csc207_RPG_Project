package use_case.use_item;

import entity.Fighter;
import entity.HealingItem;
import entity.Inventory;
import entity.ItemTarget;
import entity.Stat;
import entity.WeakenItem;
import org.junit.jupiter.api.Test;
import use_case.ItemDataAccessInterface;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The output tells outer layers what kind of item was used, so they can show its effect. */
class UseItemKindTest {
    private final Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 90);
    private final Fighter slime = new Fighter("Slime", false, 50, 10, 5, 40);
    private final Inventory inventory = new Inventory();
    private UseItemOutputData output;

    private final UseItemInteractor interactor = new UseItemInteractor(
            new ItemDataAccessInterface() {
                @Override public Inventory getInventory() { return inventory; }
                @Override public List<? extends ItemTarget> getHeroes() { return List.of(hero); }
                @Override public List<? extends ItemTarget> getEnemies() { return List.of(slime); }
                @Override public String getCurrentFighterName() { return hero.name; }
                @Override public boolean isHeroTurn() { return true; }
                @Override public void recordItemUse(String message) { }
            },
            new UseItemOutputBoundary() {
                @Override public void prepareSuccessView(UseItemOutputData data) { output = data; }
                @Override public void prepareFailView(String error) { fail(error); }
            });

    @Test
    void reportsHealingKind() {
        inventory.add(new HealingItem("Potion", 30), 1);
        hero.takeDamage(40);

        interactor.execute(new UseItemInputData("Potion", 0));

        assertEquals("HEALING", output.getItemKind());
        assertFalse(output.isEnemyTarget());
    }

    @Test
    void reportsWeakenKindOnAnEnemy() {
        inventory.add(new WeakenItem("Hex Orb", Stat.ATTACK, 25), 1);

        interactor.execute(new UseItemInputData("Hex Orb", 0));

        assertEquals("WEAKEN", output.getItemKind());
        assertTrue(output.isEnemyTarget());
    }
}
