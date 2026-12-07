package use_case.enemy_drops;

import entity.DropTable;
import entity.Fighter;
import entity.HealingItem;
import entity.Inventory;
import entity.Item;
import entity.ItemDrop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleSupplier;

import static org.junit.jupiter.api.Assertions.*;

/** Tests when defeated enemies drop items and that each rolls only once. */
class EnemyDropsInteractorTest {

    private Fighter slime;
    private Fighter bat;
    private Inventory inventory;
    private Item potion;
    private DropTable halfPotion;
    private Recorder presenter;
    private final List<String> recordedDrops = new ArrayList<>();

    @BeforeEach
    void setUp() {
        slime = new Fighter("Slime", false, 50, 10, 5, 10);
        bat = new Fighter("Bat", false, 40, 12, 4, 20);
        inventory = new Inventory();
        potion = new HealingItem("Potion", 30);
        inventory.add(potion, 1);
        halfPotion = new DropTable(List.of(new ItemDrop(potion, 0.5)));
        presenter = new Recorder();
    }

    private EnemyDropsInteractor interactor(DoubleSupplier rolls) {
        return new EnemyDropsInteractor(new FakeDataAccess(), presenter, rolls);
    }

    private static DoubleSupplier rolls(double... values) {
        Deque<Double> queue = new ArrayDeque<>();
        for (double v : values) {
            queue.add(v);
        }
        return queue::removeFirst;
    }

    @Test
    void defeatedEnemyDropsIntoInventory() {
        slime.takeDamage(slime.maxHp);

        interactor(rolls(0.1)).execute();

        assertEquals(2, inventory.count(potion));
        assertEquals(1, presenter.output.getDrops().size());
        assertEquals("Slime", presenter.output.getDrops().get(0).getEnemyName());
        assertEquals("Potion", presenter.output.getDrops().get(0).getItemName());
        assertEquals(List.of("Slime dropped a Potion!"), recordedDrops);
    }

    @Test
    void unluckyRollDropsNothing() {
        slime.takeDamage(slime.maxHp);

        interactor(rolls(0.9)).execute();

        assertEquals(1, inventory.count(potion));
        assertTrue(presenter.output.getDrops().isEmpty());
    }

    @Test
    void livingEnemiesAreNotRolled() {
        // would throw if a roll were taken
        interactor(rolls()).execute();

        assertTrue(presenter.output.getDrops().isEmpty());
    }

    @Test
    void eachEnemyRollsOnlyOnce() {
        EnemyDropsInteractor interactor = interactor(rolls(0.1));
        slime.takeDamage(slime.maxHp);

        interactor.execute();
        interactor.execute(); // no second roll for the same slime

        assertEquals(2, inventory.count(potion));
        assertTrue(presenter.output.getDrops().isEmpty());
        assertEquals(List.of("Slime dropped a Potion!"), recordedDrops);
    }

    @Test
    void continuingSkipsEarlierDeathsButCollectsNewDrops() {
        slime.takeDamage(slime.maxHp);
        EnemyDropsInteractor restored = new EnemyDropsInteractor(new FakeDataAccess(), presenter, rolls(0.1), true);
        bat.takeDamage(bat.maxHp);

        restored.execute();

        assertEquals(2, inventory.count(potion));
        assertEquals(1, presenter.output.getDrops().size());
        assertEquals("Bat", presenter.output.getDrops().get(0).getEnemyName());
    }

    @Test
    void enemiesDefeatedTogetherEachRoll() {
        slime.takeDamage(slime.maxHp);
        bat.takeDamage(bat.maxHp);

        interactor(rolls(0.1, 0.2)).execute();

        assertEquals(3, inventory.count(potion));
        assertEquals(2, presenter.output.getDrops().size());
    }

    @Test
    void fixedSeedGivesRepeatableDrops() {
        slime.takeDamage(slime.maxHp);
        bat.takeDamage(bat.maxHp);
        Random seeded = new Random(207);
        Random sameSeed = new Random(207);
        double first = sameSeed.nextDouble();
        double second = sameSeed.nextDouble();
        int expected = 1 + (first < 0.5 ? 1 : 0) + (second < 0.5 ? 1 : 0);

        interactor(seeded::nextDouble).execute();

        assertEquals(expected, inventory.count(potion));
    }

    private class FakeDataAccess implements EnemyDropsDataAccessInterface {
        @Override
        public List<Fighter> getEnemies() {
            return List.of(slime, bat);
        }

        @Override
        public DropTable dropTableFor(Fighter enemy) {
            return halfPotion;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        @Override
        public void recordDrops(String message) {
            recordedDrops.add(message);
        }
    }

    private static final class Recorder implements EnemyDropsOutputBoundary {
        EnemyDropsOutputData output;

        @Override
        public void prepareSuccessView(EnemyDropsOutputData outputData) {
            output = outputData;
        }
    }
}
