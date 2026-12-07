package use_case.use_item;

import entity.Fighter;
import entity.Inventory;
import entity.ItemTarget;
import entity.Stat;
import entity.WeakenItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.ItemDataAccessInterface;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests using weaken items on enemies and the cases where it is refused. */
class UseItemInteractorWeakenTest {

    private Fighter hero;
    private Fighter bat;
    private Fighter slime;
    private WeakenItem hexOrb;
    private Inventory inventory;
    private FakeDataAccess dataAccess;
    private RecordingPresenter presenter;
    private UseItemInteractor interactor;

    @BeforeEach
    void setUp() {
        hero = new Fighter("Bowman", true, 135, 33, 20, 90);
        bat = new Fighter("Bat", false, 100, 30, 20, 82);
        slime = new Fighter("Slime", false, 80, 20, 10, 40);

        hexOrb = new WeakenItem("Hex Orb", Stat.ATTACK, 25);
        inventory = new Inventory();
        inventory.add(hexOrb, 2);

        dataAccess = new FakeDataAccess();
        presenter = new RecordingPresenter();
        interactor = new UseItemInteractor(dataAccess, presenter);
    }

    @Test
    void weakensTheChosenEnemy() {
        interactor.execute(new UseItemInputData("Hex Orb", 0));

        assertNull(presenter.error);
        UseItemOutputData out = presenter.success;
        assertEquals("Bowman", out.getUserName());
        assertEquals("Hex Orb", out.getItemName());
        assertEquals("Bat", out.getTargetName());
        assertEquals("ATK 30 → 23", out.getEffect());
        assertTrue(out.isEnemyTarget());
        assertEquals(0, out.getTargetIndex());
        assertEquals("Bowman uses Hex Orb on Bat (ATK 30 → 23).", dataAccess.logEntry);

        assertEquals(23, bat.getAttack());
        assertEquals(20, slime.getAttack());
        assertEquals(33, hero.getAttack());
    }

    @Test
    void usesUpOneItem() {
        interactor.execute(new UseItemInputData("Hex Orb", 1));

        assertEquals(1, inventory.count(hexOrb));
    }

    @Test
    void rejectsTargetOutsideEnemyList() {
        interactor.execute(new UseItemInputData("Hex Orb", 5));

        assertNotNull(presenter.error);
        assertNull(presenter.success);
        assertEquals(2, inventory.count(hexOrb));
    }

    @Test
    void rejectsDefeatedEnemyWithoutUsingItem() {
        bat.takeDamage(bat.maxHp);

        interactor.execute(new UseItemInputData("Hex Orb", 0));

        assertNotNull(presenter.error);
        assertEquals(2, inventory.count(hexOrb));
    }

    @Test
    void rejectsEnemyAlreadyAtFloor() {
        hexOrb.use(bat); // 30 -> 23
        hexOrb.use(bat); // 23 -> 16
        hexOrb.use(bat); // 16 -> 9, clamped to the floor of 15

        interactor.execute(new UseItemInputData("Hex Orb", 0));

        assertNotNull(presenter.error);
        assertEquals(15, bat.getAttack());
        assertEquals(2, inventory.count(hexOrb));
    }

    @Test
    void rejectsUseOutsideHeroTurn() {
        dataAccess.heroTurn = false;

        interactor.execute(new UseItemInputData("Hex Orb", 0));

        assertNotNull(presenter.error);
        assertEquals(30, bat.getAttack());
    }

    @Test
    void rejectsItemNotInInventory() {
        interactor.execute(new UseItemInputData("Rust Powder", 0));

        assertNotNull(presenter.error);
        assertEquals(20, bat.getDefense());
    }

    private class FakeDataAccess implements ItemDataAccessInterface {
        boolean heroTurn = true;
        String logEntry;

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        @Override
        public List<? extends ItemTarget> getHeroes() {
            return List.of(hero);
        }

        @Override
        public List<? extends ItemTarget> getEnemies() {
            return List.of(bat, slime);
        }

        @Override
        public String getCurrentFighterName() {
            return hero.name;
        }

        @Override
        public void recordItemUse(String message) {
            logEntry = message;
        }

        @Override
        public boolean isHeroTurn() {
            return heroTurn;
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
