package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests weaken items: targets, stat decrease, floor limits and the effect on damage. */
class WeakenItemTest {

    private Fighter monster;
    private WeakenItem hexOrb;
    private WeakenItem rustPowder;

    @BeforeEach
    void setUp() {
        monster = new Fighter("Bat", false, 100, 40, 20, 50);
        hexOrb = new WeakenItem("Hex Orb", Stat.ATTACK, 25);
        rustPowder = new WeakenItem("Rust Powder", Stat.DEFENSE, 30);
    }

    @Test
    void targetsEnemies() {
        assertEquals(TargetSide.ENEMY, hexOrb.getTargetSide());
        assertEquals("Enemy ATK -25%", hexOrb.getDescription());
    }

    @Test
    void lowersStatByPercentOfBase() {
        String effect = hexOrb.use(monster);

        assertEquals(30, monster.getAttack());
        assertEquals(40, monster.getBaseStat(Stat.ATTACK));
        assertEquals("ATK 40 → 30", effect);
        assertTrue(monster.isWeakened(Stat.ATTACK));
        assertFalse(monster.isWeakened(Stat.DEFENSE));
    }

    @Test
    void onlyChangesItsOwnStat() {
        rustPowder.use(monster);

        assertEquals(14, monster.getDefense());
        assertEquals(40, monster.getAttack());
    }

    @Test
    void usesStackButStopAtHalfOfBase() {
        hexOrb.use(monster); // 40 -> 30
        hexOrb.use(monster); // 30 -> 20 (the floor)

        assertEquals(20, monster.getAttack());
        assertFalse(hexOrb.canUse(monster));
    }

    @Test
    void lastUseIsClampedToTheFloor() {
        rustPowder.use(monster); // 20 -> 14
        String effect = rustPowder.use(monster); // would be 8, clamps to 10

        assertEquals(10, monster.getDefense());
        assertEquals("DEF 14 → 10", effect);
    }

    @Test
    void alwaysLowersAtLeastOnePoint() {
        Fighter weak = new Fighter("Slime", false, 50, 3, 2, 10);

        hexOrb.use(weak); // 25% of 3 rounds down to 0, so use 1

        assertEquals(2, weak.getAttack());
    }

    @Test
    void weakensFromTheWaveScaledStat() {
        monster.advanceWave(); // ATK 40 -> 41
        monster.advanceWave(); // ATK 41 -> 42

        String effect = hexOrb.use(monster); // 25% of 42 = 10

        assertEquals(42, monster.getBaseStat(Stat.ATTACK));
        assertEquals(32, monster.getAttack());
        assertEquals("ATK 42 → 32", effect);
    }

    @Test
    void cannotBeUsedOnDefeatedMonster() {
        monster.takeDamage(monster.maxHp);

        assertFalse(hexOrb.canUse(monster));
    }

    @Test
    void weakenedAttackDealsLessDamage() {
        Fighter hero = new Fighter("Warrior", true, 200, 30, 20, 10);
        Fighter bat = new Fighter("Bat", false, 100, 40, 20, 50);
        Battle battle = new Battle(List.of(hero), List.of(bat));

        hexOrb.use(bat);
        battle.attack(hero); // the bat acts first

        // 30 attack - 20 / 2 defence = 20 damage, instead of 30
        assertEquals(180, hero.hp);
    }

    @Test
    void weakenedDefenceTakesMoreDamage() {
        Fighter hero = new Fighter("Warrior", true, 200, 30, 20, 60);
        Fighter bat = new Fighter("Bat", false, 100, 40, 20, 50);
        Battle battle = new Battle(List.of(hero), List.of(bat));

        rustPowder.use(bat); // DEF 20 -> 14
        battle.attack(bat); // the hero acts first

        // 30 attack - 14 / 2 defence = 23 damage, instead of 20
        assertEquals(77, bat.hp);
    }
}
