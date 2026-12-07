package use_case.use_item;

import entity.BuffItem;
import entity.Fighter;
import entity.Inventory;
import entity.ItemTarget;
import entity.Stat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.ItemDataAccessInterface;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests using buff items on heroes and the cases where it is refused. */
class UseItemInteractorBuffTest {

    private Fighter warrior;
    private Fighter mage;
    private Fighter slime;
    private BuffItem powerTonic;
    private Inventory inventory;
    private String logEntry;
    private RecordingPresenter presenter;
    private UseItemInteractor interactor;

    @BeforeEach
    void setUp() {
        warrior = new Fighter("Warrior", true, 160, 34, 24, 75);
        mage = new Fighter("Mage", true, 125, 40, 18, 70);
        slime = new Fighter("Slime", false, 80, 20, 10, 40);

        powerTonic = new BuffItem("Power Tonic", Stat.ATTACK, 25);
        inventory = new Inventory();
        inventory.add(powerTonic, 2);

        presenter = new RecordingPresenter();
        interactor = new UseItemInteractor(new FakeDataAccess(), presenter);
    }

    @Test
    void buffsTheChosenHero() {
        interactor.execute(new UseItemInputData("Power Tonic", 1));

        assertNull(presenter.error);
        UseItemOutputData out = presenter.success;
        assertEquals("Mage", out.getTargetName());
        assertEquals("ATK 40 → 50", out.getEffect());
        assertFalse(out.isEnemyTarget());
        assertEquals(1, out.getTargetIndex());
        assertEquals(out.getMessage(), logEntry);

        assertEquals(50, mage.getAttack());
        assertEquals(34, warrior.getAttack());
        assertEquals(20, slime.getAttack());
        assertEquals(1, inventory.count(powerTonic));
    }

    @Test
    void rejectsHeroAtCapWithoutUsingItem() {
        powerTonic.use(warrior); // 34 -> 42
        powerTonic.use(warrior); // 42 -> 50
        powerTonic.use(warrior); // 50 -> 51, the cap (+17)

        interactor.execute(new UseItemInputData("Power Tonic", 0));

        assertNotNull(presenter.error);
        assertEquals(51, warrior.getAttack());
        assertEquals(2, inventory.count(powerTonic));
    }

    @Test
    void rejectsDefeatedHero() {
        mage.takeDamage(mage.maxHp);

        interactor.execute(new UseItemInputData("Power Tonic", 1));

        assertNotNull(presenter.error);
        assertEquals(2, inventory.count(powerTonic));
    }

    @Test
    void rejectsIndexOutsideHeroList() {
        interactor.execute(new UseItemInputData("Power Tonic", 2));

        assertNotNull(presenter.error);
        assertEquals(2, inventory.count(powerTonic));
    }

    private class FakeDataAccess implements ItemDataAccessInterface {
        @Override
        public Inventory getInventory() {
            return inventory;
        }

        @Override
        public List<? extends ItemTarget> getHeroes() {
            return List.of(warrior, mage);
        }

        @Override
        public List<? extends ItemTarget> getEnemies() {
            return List.of(slime);
        }

        @Override
        public String getCurrentFighterName() {
            return warrior.name;
        }

        @Override
        public void recordItemUse(String message) {
            logEntry = message;
        }

        @Override
        public boolean isHeroTurn() {
            return true;
        }
    }

    private static class RecordingPresenter implements UseItemOutputBoundary {
        UseItemOutputData success;
        String error;

        @Override
        public void prepareSuccessView(UseItemOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }
}
