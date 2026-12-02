package entity;

import org.junit.jupiter.api.Test;
import use_case.WaveProgression;
import use_case.run.RunInteractor;

import java.util.Collections;
import java.util.List;

import static entity.HeroDefinition.*;
import static org.junit.jupiter.api.Assertions.*;

class FormationBonusesTest {
    @Test void countsNonOverlappingPairsForAllPartySizes() {
        for (int copies = 0; copies <= 5; copies++) {
            FormationBonuses bonus = FormationBonuses.forParty(Collections.nCopies(copies, WARRIOR));
            assertEquals(copies / 2, bonus.pairsOf(WARRIOR));
            assertEquals(10 * (copies / 2), bonus.attackPercent);
        }
    }

    @Test void swappingKeepsBothPairsAndRemovingOneOnlyDropsItsBonus() {
        var first = FormationBonuses.forParty(List.of(WARRIOR, MAGE, WARRIOR, MAGE, PALADIN));
        var swapped = FormationBonuses.forParty(List.of(MAGE, MAGE, PALADIN, WARRIOR, WARRIOR));
        assertEquals(10, first.attackPercent);
        assertEquals(10, first.skillDamagePercent);
        assertEquals(first.attackPercent, swapped.attackPercent);
        assertEquals(first.skillDamagePercent, swapped.skillDamagePercent);
        var removed = FormationBonuses.forParty(List.of(MAGE, MAGE, PALADIN, WARRIOR));
        assertEquals(0, removed.attackPercent);
        assertEquals(10, removed.skillDamagePercent);
    }

    @Test void mixedAttackBonusesRoundOnceAndReachEveryHero() {
        Fighter wizard = WIZARD.createFighter();
        Fighter mage = MAGE.createFighter();
        var heroes = List.of(WARRIOR.createFighter(), wizard, mage, WARRIOR.createFighter(), WIZARD.createFighter());
        Fighter enemy = EnemyDefinition.SLIME.createFighter();
        Battle battle = new Battle(heroes, List.of(enemy));
        assertEquals(15, battle.formation.attackPercent);
        assertEquals(5, battle.formation.skillDamagePercent);
        for (Fighter hero : heroes) assertEquals(hero.attack * 115 / 100, hero.getAttack());
        assertEquals(enemy.attack, enemy.getAttack());
        assertEquals(43, wizard.getAttack());
        new Battle(List.of(wizard, mage), List.of(enemy));
        assertEquals(38, wizard.getAttack());
    }

    @Test void skillBonusChangesSkillHitsOnlyAndSurvivesKnockouts() {
        Fighter mage = MAGE.createFighter();
        Fighter enemy = EnemyDefinition.SLIME.createFighter();
        Battle battle = new Battle(List.of(WARRIOR.createFighter(), mage, MAGE.createFighter()), List.of(enemy));
        mage.takeDamage(mage.hp);
        assertEquals("Warrior", battle.current().name);
        battle.attackWithPolicy(enemy, (a, t) -> 20);
        assertEquals(125, enemy.hp);
        battle.attackWithPolicy(enemy, (SkillDamagePolicy) (a, t) -> 20);
        assertEquals(103, enemy.hp);
    }

    @Test void speedBonusAffectsTurnOrderEscapeAndDisplayStat() {
        Fighter warrior = WARRIOR.createFighter();
        Fighter bat = EnemyDefinition.BAT.createFighter();
        var battle = new Battle(List.of(BOWMAN.createFighter(), warrior, BOWMAN.createFighter()), List.of(bat));
        assertEquals(82, warrior.getSpeed());
        assertEquals(99, battle.current().getSpeed());
        battle.next();
        battle.next();
        assertSame(warrior, battle.current());
        double average = (99 + 82 + 99) / 3.0;
        assertEquals(average / (average + 82), RunInteractor.escapeChance(battle), 1e-10);
    }

    @Test void defenseStacksSeparatelyFromItemsAndRestoresWithoutCompounding() {
        Fighter mage = MAGE.createFighter();
        Fighter enemy = EnemyDefinition.SLIME.createFighter();
        Battle first = new Battle(List.of(PALADIN.createFighter(), mage, PALADIN.createFighter()), List.of(enemy));
        assertEquals(19, mage.getDefense());
        BuffItem item = new BuffItem("Tonic", Stat.DEFENSE, 30);
        item.use(mage);
        assertEquals(5, mage.getBoost(Stat.DEFENSE));
        assertEquals(24, mage.getDefense());
        enemy.hp = 1;
        first.attack(enemy);
        Battle second = new WaveProgression().nextWave(first, List.of(EnemyDefinition.BAT.createFighter()));
        int expected = mage.getBaseStat(Stat.DEFENSE) * 110 / 100 + 5;
        assertEquals(expected, mage.getDefense());
        Battle restored = Battle.restore(Battle.restore(second.snapshot()).snapshot());
        assertEquals(expected, restored.players.get(1).getDefense());
        assertEquals(5, restored.players.get(1).getBoost(Stat.DEFENSE));
        assertEquals(10, restored.formation.defensePercent);
    }
}
