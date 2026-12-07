
package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests attack damage, guarding, invalid targets and winning a battle. */
class BattleCombatTest {

    private Fighter hero() {
        return new Fighter("Warrior", true, 100, 30, 10, 90);
    }

    private Fighter enemy() {
        return new Fighter("Slime", false, 100, 20, 10, 50);
    }

    @Test
    void attackUsesAttackAndDefenseStats() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        battle.attack(enemy);

        assertEquals(75, enemy.getHp());
    }

    @Test
    void defendReducesNextHitByEightyPercent() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        battle.defend();
        assertTrue(hero.guarding);

        battle.next();
        battle.attack(hero);

        assertEquals(97, hero.getHp());
        assertFalse(hero.guarding);
    }

    @Test
    void guardPersistsUntilHit() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        battle.defend();
        battle.next();

        assertTrue(hero.guarding);
    }

    @Test
    void friendlyFireIsRejected() {
        Fighter hero = hero();
        Fighter ally = new Fighter("Mage", true, 80, 20, 5, 70);
        Fighter enemy = enemy();

        Battle battle = new Battle(
                List.of(hero, ally),
                List.of(enemy)
        );

        assertFalse(battle.isValidTarget(hero, ally));
        assertEquals("Invalid target.", battle.attack(ally));
        assertEquals(80, ally.getHp());
    }

    @Test
    void outsidersCannotBeTargeted() {
        Fighter hero = hero();
        Fighter enemy = enemy();
        Fighter outsider = enemy();

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        assertFalse(battle.isValidTarget(hero, outsider));
        assertEquals("Invalid target.", battle.attack(outsider));
        assertEquals(100, outsider.getHp());
    }

    @Test
    void deadTargetsCannotBeAttacked() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        enemy.takeDamage(100);

        assertEquals("Invalid target.", battle.attack(enemy));
    }

    @Test
    void strategyCanBeInjected() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        DamagePolicy fixedDamage = (attacker, target) -> 7;

        Battle battle = new Battle(
                List.of(hero),
                List.of(enemy),
                1,
                new java.util.Random(1),
                fixedDamage
        );

        battle.attack(enemy);

        assertEquals(93, enemy.getHp());
    }

    @Test
    void attackEndsBattleOnFinalEnemyDefeat() {
        Fighter hero = hero();
        Fighter enemy = new Fighter(
                "Slime", false, 1, 10, 5, 50
        );

        Battle battle = new Battle(List.of(hero), List.of(enemy));

        battle.attack(enemy);

        assertTrue(battle.isEnded());
        assertTrue(battle.isVictory());
    }

    @Test
    void waveBonusesAffectDamage() {
        Fighter hero = hero();
        Fighter enemy = enemy();

        hero.advanceWave();

        Battle battle = new Battle(
                List.of(hero),
                List.of(enemy),
                2
        );

        battle.attack(enemy);

        assertEquals(74, enemy.getHp());
    }
}
