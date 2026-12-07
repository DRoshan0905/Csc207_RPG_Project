package use_case.encounter;

import entity.Fighter;
import entity.SkillDamagePolicy;
import org.junit.jupiter.api.Test;
import use_case.WaveProgression;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import static org.junit.jupiter.api.Assertions.*;

/** Tests party creation, pair bonuses, invalid heroes and random encounters. */
class EncounterInteractorTest {
    private EncounterInteractor draws(Integer... values) {
        Queue<Integer> draws = new ArrayDeque<>(List.of(values));
        return new EncounterInteractor(bound -> {
            int value = draws.remove();
            assertTrue(value >= 0 && value < bound);
            return value;
        });
    }

    @Test void chosenPartyAndRepeatedEnemiesAreIndependentAndOrdered() {
        Encounter encounter = draws(1, 1, 2, 23).start(List.of(
                "warrior", "warrior2", "Wizard"));
        var battle = encounter.battle;
        assertEquals(24, encounter.backgroundId);
        assertEquals(37, battle.getPlayers().get(0).getAttack());
        assertEquals(41, battle.getPlayers().get(2).getAttack());
        assertNotSame(battle.getPlayers().get(0), battle.getPlayers().get(1));
        assertEquals("Wizard", battle.getPlayers().get(2).name);
        assertEquals("Bat", battle.getEnemies().get(0).name);
        assertEquals("bat", battle.getEnemies().get(1).assetId);
        assertEquals("Mushroom", battle.getEnemies().get(2).name);
        battle.getEnemies().get(1).takeDamage(10);
        assertEquals(120, battle.getEnemies().get(0).hp);
        assertEquals(110, battle.getEnemies().get(1).hp);
    }

    @Test void bothPairsBenefitBowmanAndOnlyTheMagePairBoostsSkillDamage() {
        List<String> both = List.of("bowman", "warrior", "warrior2", "mage", "Wizard");
        var battle = draws(0, 0, 0, 0).start(both).battle;
        var target = battle.getEnemies().get(0);
        assertEquals("bowman", battle.current().assetId);
        assertEquals(36, battle.current().getAttack());
        int initial = target.hp;
        battle.attackWithPolicy(target, (SkillDamagePolicy) (attacker, defender) -> 20);
        assertEquals(initial - 22, target.hp);
        battle.attackWithPolicy(target, (attacker, defender) -> 20);
        assertEquals(initial - 42, target.hp);

        var noPairs = draws(0, 0, 0, 0).start(List.of("bowman", "paladin", "mage", "warrior")).battle;
        target = noPairs.getEnemies().get(0);
        initial = target.hp;
        assertEquals(33, noPairs.current().getAttack());
        noPairs.attackWithPolicy(target, (SkillDamagePolicy) (attacker, defender) -> 20);
        assertEquals(initial - 20, target.hp);
    }

    @Test void invalidIdsNeverDrawAnEncounter() {
        for (List<String> invalid : Arrays.asList(null, List.<String>of(),
                Arrays.asList("warrior", null), List.of("wizard"), List.of("warrior", "warrior"),
                Collections.nCopies(6, "mage"))) {
            assertThrows(IllegalArgumentException.class, () -> draws().start(invalid));
        }
    }

    @Test void retryingPreparationDoesNotAdvanceHeroesAndBossUsesDrawnSpecies() {
        var initial = draws(0, 0, 0, 0).start(List.of("warrior"));
        assertEquals(1, initial.backgroundId);
        var battle = initial.battle;
        assertThrows(IllegalArgumentException.class, () -> draws().prepareNextWave(battle));
        for (Fighter enemy : battle.getEnemies()) {
            enemy.hp = 1;
            battle.attack(enemy);
        }
        Fighter hero = battle.getPlayers().get(0);
        hero.takeDamage(15);
        int hp = hero.hp;
        draws(1, 3).prepareNextWave(battle);
        var prepared = draws(2, 5).prepareNextWave(battle);
        assertEquals(hp, hero.hp);
        assertEquals(1, prepared.battle.getEnemies().size());
        var next = new WaveProgression().nextWave(battle, prepared.battle.getEnemies());
        assertTrue(next.getEnemies().get(0).isBoss());
        assertEquals("mushroom", next.getEnemies().get(0).assetId);
        assertSame(hero, next.getPlayers().get(0));
        assertEquals(hp + 5, hero.hp);
        next.getEnemies().get(0).hp = 1;
        next.attack(next.getEnemies().get(0));
        var third = draws(2, 0, 1, 0).prepareNextWave(next);
        assertEquals(3, third.battle.getWave());
        assertEquals(3, third.battle.getEnemies().size());
        assertFalse(third.battle.getEnemies().get(0).isBoss());
    }
}
