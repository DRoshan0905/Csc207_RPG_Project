package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BattleDefendTest {

    private Fighter hero, ally, enemy;
    private Battle battle;

    @BeforeEach
    void setUp() {
        hero = new Fighter("Hero", true, 100, 20, 0, 100);
        ally = new Fighter("Ally", true, 100, 20, 0, 80);
        enemy = new Fighter("Enemy", false, 100, 40, 0, 60);

        battle = new Battle(
                List.of(hero, ally),
                List.of(enemy)
        );
    }

    @Test
    void defendActivatesGuard() {
        assertEquals(
                "Hero is defending!",
                battle.defend()
        );

        assertTrue(hero.isGuarding());
    }

    @Test
    void defendBlocksEightyPercentOfNormalDamage() {
        int normal = DamageCalculator.calculate(enemy, hero);

        hero.defend();

        assertEquals(40, normal);
        assertEquals(
                8,
                DamageCalculator.calculate(enemy, hero)
        );
    }

    @Test
    void guardedDamageRoundsUpAndIsNeverZero() {
        Fighter attacker = new Fighter(
                "Weak", false, 100, 7, 0, 20
        );

        hero.defend();

        assertEquals(
                2,
                DamageCalculator.calculate(attacker, hero)
        );

        assertEquals(
                1,
                DamageCalculator.calculate(
                        new Fighter(
                                "Tiny", false, 100, 1, 0, 20
                        ),
                        hero
                )
        );
    }

    @Test
    void defendingDoesNotChangeStatsOrHp() {
        battle.defend();

        assertEquals(100, hero.getHp());
        assertEquals(20, hero.getAttack());
        assertEquals(0, hero.getDefense());
        assertEquals(100, hero.getMaxHp());
        assertEquals(100, enemy.getHp());
    }

    @Test
    void guardSurvivesTurnAdvanceUntilEnemyAttacks() {
        battle.defend();
        battle.next();

        assertTrue(hero.isGuarding());
    }

    @Test
    void guardedHeroTakesReducedDamageAndGuardClears() {
        battle.defend();

        battle.next(); // Ally
        battle.next(); // Enemy

        battle.attack(hero);

        assertEquals(92, hero.getHp());
        assertFalse(hero.isGuarding());
    }

    @Test
    void enemyAttackOnDifferentHeroClearsAllHeroGuards() {
        hero.defend();
        ally.defend();

        battle.next(); // Ally
        battle.next(); // Enemy

        battle.attack(ally);

        assertEquals(92, ally.getHp());
        assertFalse(ally.isGuarding());
        assertFalse(hero.isGuarding());
    }

    @Test
    void invalidEnemyAttackDoesNotClearGuard() {
        hero.defend();

        battle.next();
        battle.next();

        assertEquals(
                "Not a valid target.",
                battle.attack(enemy)
        );

        assertTrue(hero.isGuarding());
    }

    @Test
    void guardsCanBeIndependentlyActivatedAndCleared() {
        hero.defend();
        ally.defend();

        hero.stopDefending();

        assertFalse(hero.isGuarding());
        assertTrue(ally.isGuarding());

        hero.defend();

        assertTrue(hero.isGuarding());
    }

    @Test
    void enemyCanDefendOnItsTurn() {
        battle.next();
        battle.next();

        assertEquals(
                "Enemy is defending!",
                battle.defend()
        );

        assertTrue(enemy.isGuarding());
    }

    @Test
    void heroAttackConsumesEnemyGuard() {
        enemy.defend();

        battle.attack(enemy);

        assertEquals(96, enemy.getHp());
        assertFalse(enemy.isGuarding());
    }

    @Test
    void guardedDamageCalculationDoesNotMutateTarget() {
        hero.defend();

        DamageCalculator.calculate(enemy, hero);

        assertEquals(100, hero.getHp());
        assertTrue(hero.isGuarding());
    }
}