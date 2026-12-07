package use_case.enemy_turn;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests how an enemy picks a living hero and when it does nothing. */
class EnemyTurnInteractorTest {
    private EnemyTurnOutputData output;
    private final EnemyTurnOutputBoundary presenter = data -> output = data;

    private final Fighter warrior = new Fighter("Warrior", true, 100, 20, 10, 10);
    private final Fighter mage = new Fighter("Mage", true, 80, 30, 5, 20);
    private final Fighter bowman = new Fighter("Bowman", true, 90, 25, 8, 30);
    // Fastest, so it acts first.
    private final Fighter bat = new Fighter("Bat", false, 50, 10, 5, 90);

    private Battle battle() {
        return new Battle(List.of(warrior, mage, bowman), List.of(bat));
    }

    @Test
    void enemyAttacksTheHeroTheRandomSourcePicks() {
        new EnemyTurnInteractor(battle(), bound -> 2, presenter).execute();

        assertEquals("Bat", output.getAttackerName());
        assertEquals(2, output.getTargetIndex());
    }

    @Test
    void onlyLivingHeroesCanBeTargeted() {
        mage.takeDamage(mage.maxHp);
        int[] bounds = new int[1];

        new EnemyTurnInteractor(battle(), bound -> { bounds[0] = bound; return 1; }, presenter).execute();

        assertEquals(2, bounds[0]);
        // The second living hero is the Bowman, at party position 2.
        assertEquals(2, output.getTargetIndex());
    }

    @Test
    void doesNothingOnAHeroTurn() {
        Fighter fastHero = new Fighter("Bowman", true, 90, 25, 8, 99);
        Battle battle = new Battle(List.of(fastHero), List.of(bat));

        new EnemyTurnInteractor(battle, bound -> 0, presenter).execute();

        assertEquals(-1, output.getTargetIndex());
        assertEquals("", output.getAttackerName());
    }

    @Test
    void doesNothingOnceTheBattleIsOver() {
        Battle battle = battle();
        battle.escape();

        new EnemyTurnInteractor(battle, bound -> 0, presenter).execute();

        assertEquals(-1, output.getTargetIndex());
    }

    @Test
    void doesNotChangeTheBattle() {
        Battle battle = battle();

        new EnemyTurnInteractor(battle, bound -> 0, presenter).execute();

        assertSame(bat, battle.current());
        assertEquals(100, warrior.hp);
    }
}
