package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BattleAttackTest {

    private Fighter hero, ally, enemy;
    private Battle battle;

    @BeforeEach
    void setUp() {
        hero = new Fighter("Hero", true, 100, 40, 10, 100);
        ally = new Fighter("Ally", true, 100, 20, 10, 80);
        enemy = new Fighter("Enemy", false, 100, 20, 10, 50);

        battle = new Battle(
                List.of(hero, ally),
                List.of(enemy)
        );

        assertSame(hero, battle.current());
    }

    @Test
    void attackDealsExpectedDamage() {
        assertEquals(35, DamageCalculator.calculate(hero, enemy));

        battle.attack(enemy);

        assertEquals(65, enemy.getHp());
    }

    @Test
    void minimumDamageIsOne() {
        Fighter tank = new Fighter(
                "Tank", false, 100, 5, 1000, 50
        );

        new Battle(List.of(hero), List.of(tank)).attack(tank);

        assertEquals(99, tank.getHp());
    }

    @Test
    void attackCannotDamageAllyOrSelf() {
        assertEquals("Not a valid target.", battle.attack(ally));
        assertEquals("Not a valid target.", battle.attack(hero));

        assertEquals(100, ally.getHp());
        assertEquals(100, hero.getHp());
    }

    @Test
    void nullTargetIsRejectedWithoutDamage() {
        assertEquals("Not a valid target.", battle.attack(null));
        assertEquals(100, enemy.getHp());
    }

    @Test
    void unregisteredEnemyIsRejected() {
        Fighter outsider = new Fighter(
                "Outsider", false, 100, 10, 10, 30
        );

        assertEquals(
                "Not a valid target.",
                battle.attack(outsider)
        );

        assertEquals(100, outsider.getHp());
    }

    @Test
    void deadTargetIsRejected() {
        enemy.takeDamage(100);

        assertEquals(
                "Not a valid target.",
                battle.attack(enemy)
        );

        assertEquals(0, enemy.getHp());
    }

    @Test
    void lethalAttackEndsBattle() {
        Fighter weak = new Fighter(
                "Weak", false, 10, 5, 0, 20
        );

        Battle b = new Battle(
                List.of(hero),
                List.of(weak)
        );

        assertTrue(b.attack(weak).contains("defeated"));
        assertFalse(weak.alive());
        assertTrue(b.ended);

        assertEquals("Enemy party defeated!", b.prompt());
    }

    @Test
    void defeatingOneOfTwoEnemiesDoesNotEndBattle() {
        Fighter weak = new Fighter(
                "Weak", false, 1, 5, 0, 20
        );

        Battle b = new Battle(
                List.of(hero),
                List.of(weak, enemy)
        );

        b.attack(weak);

        assertFalse(b.ended);
        assertTrue(enemy.alive());
    }

    @Test
    void enemyCanAttackHeroOnItsTurn() {
        Battle b = new Battle(
                List.of(hero),
                List.of(enemy)
        );

        b.next();

        assertSame(enemy, b.current());
        assertTrue(b.attack(hero).contains("Hero"));
        assertTrue(hero.getHp() < 100);
    }

    @Test
    void enemyCannotAttackEnemy() {
        Battle b = new Battle(
                List.of(hero),
                List.of(enemy)
        );

        b.next();

        assertEquals(
                "Not a valid target.",
                b.attack(enemy)
        );

        assertEquals(100, enemy.getHp());
    }

    @Test
    void deadFightersAreSkippedInTurnOrder() {
        ally.takeDamage(100);

        battle.next();

        assertSame(enemy, battle.current());
    }

    @Test
    void attackingAfterVictoryDoesNotDealDamage() {
        Fighter weak = new Fighter(
                "Weak", false, 1, 5, 0, 20
        );

        Battle b = new Battle(
                List.of(hero),
                List.of(weak)
        );

        b.attack(weak);

        assertEquals(
                "Nobody can attack.",
                b.attack(weak)
        );
    }
}