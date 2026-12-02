package use_case.encounter;

import entity.*;
import org.junit.jupiter.api.Test;
import use_case.WaveProgression;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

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
                HeroDefinition.WARRIOR, HeroDefinition.WARRIOR, HeroDefinition.WIZARD));
        var battle = encounter.battle;
        assertEquals(24, encounter.backgroundId);
        assertNotSame(battle.players.get(0), battle.players.get(1));
        assertEquals("Wizard", battle.players.get(2).name);
        assertEquals("Bat", battle.enemies.get(0).name);
        assertEquals("bat", battle.enemies.get(1).assetId);
        assertEquals("Mushroom", battle.enemies.get(2).name);
        battle.enemies.get(1).takeDamage(10);
        assertEquals(120, battle.enemies.get(0).hp);
        assertEquals(110, battle.enemies.get(1).hp);
    }

    @Test void retryingPreparationDoesNotAdvanceHeroesAndBossUsesDrawnSpecies() {
        var initial = draws(0, 0, 0, 0).start(List.of(HeroDefinition.WARRIOR));
        assertEquals(1, initial.backgroundId);
        var battle = initial.battle;
        assertThrows(IllegalArgumentException.class, () -> draws().prepareNextWave(battle));
        for (Fighter enemy : battle.enemies) {
            enemy.hp = 1;
            battle.attack(enemy);
        }
        Fighter hero = battle.players.get(0);
        hero.takeDamage(15);
        int hp = hero.hp;
        draws(1, 3).prepareNextWave(battle);
        var prepared = draws(2, 5).prepareNextWave(battle);
        assertEquals(hp, hero.hp);
        assertEquals(1, prepared.battle.enemies.size());
        var next = new WaveProgression().nextWave(battle, prepared.battle.enemies);
        assertTrue(next.enemies.get(0).isBoss());
        assertEquals("mushroom", next.enemies.get(0).assetId);
        assertSame(hero, next.players.get(0));
        assertEquals(hp + 5, hero.hp);
        next.enemies.get(0).hp = 1;
        next.attack(next.enemies.get(0));
        var third = draws(2, 0, 1, 0).prepareNextWave(next);
        assertEquals(3, third.battle.getWave());
        assertEquals(3, third.battle.enemies.size());
        assertFalse(third.battle.enemies.get(0).isBoss());
    }
}
