package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests buff items: targets, stat increase, stacking limits and the effect on damage. */
class BuffItemTest {

    private Fighter hero;
    private BuffItem powerTonic;
    private BuffItem ironSkin;

    @BeforeEach
    void setUp() {
        hero = new Fighter("Warrior", true, 160, 40, 20, 75);
        powerTonic = new BuffItem("Power Tonic", Stat.ATTACK, 25);
        ironSkin = new BuffItem("Iron Skin", Stat.DEFENSE, 30);
    }

    @Test
    void targetsHeroes() {
        assertEquals(TargetSide.ALLY, powerTonic.getTargetSide());
        assertEquals("ATK +25%", powerTonic.getDescription());
    }

    @Test
    void raisesStatByPercentOfBase() {
        String effect = powerTonic.use(hero);

        assertEquals(50, hero.getAttack());
        assertEquals(40, hero.getBaseStat(Stat.ATTACK));
        assertEquals("ATK 40 → 50", effect);
        assertTrue(hero.isBuffed(Stat.ATTACK));
        assertFalse(hero.isBuffed(Stat.DEFENSE));
        assertFalse(hero.isWeakened(Stat.ATTACK));
    }

    @Test
    void onlyChangesItsOwnStat() {
        ironSkin.use(hero); // 30% of 20 = 6

        assertEquals(26, hero.getDefense());
        assertEquals(40, hero.getAttack());
    }

    @Test
    void usesStackUpToHalfOfBase() {
        powerTonic.use(hero); // 40 -> 50
        powerTonic.use(hero); // 50 -> 60, the cap (+20)

        assertEquals(60, hero.getAttack());
        assertFalse(powerTonic.canUse(hero));
    }

    @Test
    void lastUseIsClampedToTheCap() {
        ironSkin.use(hero); // 20 -> 26
        String effect = ironSkin.use(hero); // would be 32, capped at 30

        assertEquals(30, hero.getDefense());
        assertEquals("DEF 26 → 30", effect);
    }

    @Test
    void alwaysRaisesAtLeastOnePoint() {
        Fighter weak = new Fighter("Squire", true, 50, 3, 2, 10);

        powerTonic.use(weak); // 25% of 3 rounds down to 0, so use 1

        assertEquals(4, weak.getAttack());
    }

    @Test
    void cannotBeUsedOnDefeatedHero() {
        hero.takeDamage(hero.maxHp);

        assertFalse(powerTonic.canUse(hero));
    }

    @Test
    void buffsFromTheWaveScaledStat() {
        hero.advanceWave(); // ATK 40 -> 41
        hero.advanceWave(); // ATK 41 -> 42

        powerTonic.use(hero); // 25% of 42 = 10

        assertEquals(52, hero.getAttack());
    }

    @Test
    void buffedAttackDealsMoreDamage() {
        Fighter slime = new Fighter("Slime", false, 100, 10, 20, 10);
        Battle battle = new Battle(List.of(hero), List.of(slime));

        powerTonic.use(hero);
        battle.attack(slime); // the hero acts first

        // 50 attack - 20 / 2 defence = 40 damage, instead of 30
        assertEquals(60, slime.hp);
    }

    @Test
    void buffedDefenceTakesLessDamage() {
        Fighter bat = new Fighter("Bat", false, 100, 40, 10, 90);
        Battle battle = new Battle(List.of(hero), List.of(bat));

        ironSkin.use(hero); // DEF 20 -> 26
        battle.attack(hero); // the bat acts first

        // 40 attack - 26 / 2 defence = 27 damage, instead of 30
        assertEquals(133, hero.hp);
    }
}
