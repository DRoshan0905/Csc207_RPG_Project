package use_case.battle_results;

import entity.Battle;
import entity.Fighter;
import entity.HealingItem;
import entity.Inventory;
import entity.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests battle summaries for victory, defeat and escape. */
class BattleResultsInteractorTest {

    private Fighter warrior;
    private Fighter mage;
    private Fighter slime;
    private Fighter bat;
    private Battle battle;
    private Inventory inventory;
    private Item potion;
    private final Recorder presenter = new Recorder();

    @BeforeEach
    void setUp() {
        warrior = new Fighter("Warrior", true, 100, 20, 10, 50);
        mage = new Fighter("Mage", true, 80, 25, 5, 40);
        slime = new Fighter("Slime", false, 50, 10, 5, 10);
        bat = new Fighter("Bat", false, 40, 12, 4, 20);
        battle = new Battle(List.of(warrior, mage), List.of(slime, bat), 3);
        inventory = new Inventory();
        potion = new HealingItem("Potion", 30);
        inventory.add(potion, 5);
    }

    @Test
    void refusesWhileBattleIsStillGoing() {
        new BattleResultsInteractor(battle, inventory, presenter).execute();

        assertEquals("The battle isn't over yet.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void summarisesVictory() {
        BattleResultsInteractor interactor = new BattleResultsInteractor(battle, inventory, presenter);
        mage.takeDamage(mage.maxHp);
        battle.next();
        battle.next();
        slime.takeDamage(slime.maxHp);
        bat.takeDamage(bat.maxHp);
        battle.next(); // notices the battle is over

        interactor.execute();

        BattleResultsOutputData out = presenter.output;
        assertTrue(out.isVictory());
        assertEquals(3, out.getWave());
        assertEquals(3, out.getTurnsTaken());
        assertEquals(1, out.getHeroesStanding());
        assertEquals(2, out.getHeroCount());
        assertEquals(2, out.getEnemiesDefeated());
        assertEquals(2, out.getEnemyCount());
    }

    @Test
    void summarisesDefeat() {
        BattleResultsInteractor interactor = new BattleResultsInteractor(battle, inventory, presenter);
        bat.takeDamage(bat.maxHp);
        warrior.takeDamage(warrior.maxHp);
        mage.takeDamage(mage.maxHp);
        battle.next();

        interactor.execute();

        BattleResultsOutputData out = presenter.output;
        assertFalse(out.isVictory());
        assertEquals(0, out.getHeroesStanding());
        assertEquals(1, out.getEnemiesDefeated());
    }

    @Test
    void countsOnlyItemsUsedDuringThisBattle() {
        inventory.consume(potion); // used in an earlier wave
        BattleResultsInteractor interactor = new BattleResultsInteractor(battle, inventory, presenter);
        inventory.consume(potion);
        inventory.consume(potion);
        slime.takeDamage(slime.maxHp);
        bat.takeDamage(bat.maxHp);
        battle.next();

        interactor.execute();

        assertEquals(2, presenter.output.getItemsUsed());
    }

    @Test
    void summarisesEscape() {
        BattleResultsInteractor interactor = new BattleResultsInteractor(battle, inventory, presenter);
        battle.escape();

        interactor.execute();

        assertFalse(presenter.output.isVictory());
        assertTrue(presenter.output.isEscaped());
        assertEquals(2, presenter.output.getHeroesStanding());
    }

    private static final class Recorder implements BattleResultsOutputBoundary {
        BattleResultsOutputData output;
        String error;

        @Override
        public void prepareSuccessView(BattleResultsOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }
}
