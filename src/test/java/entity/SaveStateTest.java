package entity;

import data_access.BattleItemDataAccess;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.items.UseItemPresenter;
import org.junit.jupiter.api.Test;
import use_case.WaveProgression;
import use_case.use_item.UseItemInputData;
import use_case.use_item.UseItemInteractor;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Tests snapshots restore buffs, guarding, turn order and the log correctly. */
class SaveStateTest {
    private final Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90, false, "warrior");
    private final Fighter ally = new Fighter("Mage", true, 60, 20, 10, 70, false, "mage");

    @Test
    void restoringABossWaveKeepsBuffsGuardingTurnOrderAndEarlierEvents() {
        Fighter first = slime();
        Fighter second = slime();
        Battle earlier = new Battle(List.of(hero, ally), List.of(first, second), 1, new Random(1));
        earlier.attack(first);
        earlier.attack(second);
        assertEquals(2, hero.getFinishingBlows());

        Battle bossWave = new WaveProgression().nextWave(earlier, List.of(slime()));
        ally.takeDamage(ally.getHp());
        bossWave.defend();
        bossWave.next();
        BattleSnapshot checkpoint = bossWave.snapshot();
        Battle loaded = Battle.restore(checkpoint);

        assertEquals(2, loaded.getWave());
        assertTrue(loaded.getEnemies().get(0).isBoss());
        assertEquals("slime", loaded.getEnemies().get(0).assetId);
        assertEquals("Slime Boss", loaded.current().name);
        assertArrayEquals(bossWave.preview(4).stream().map(f -> f.name).toArray(),
                loaded.preview(4).stream().map(f -> f.name).toArray(), "Turn preview");
        Fighter restoredHero = loaded.getPlayers().get(0);
        assertTrue(restoredHero.guarding);
        assertFalse(loaded.getPlayers().get(1).alive());
        assertEquals(hero.getMaxHp(), restoredHero.getMaxHp());
        assertEquals(hero.getAttack(), restoredHero.getAttack());
        assertEquals(hero.getDefense(), restoredHero.getDefense());
        assertEquals(2, restoredHero.getFinishingBlows());
        assertEquals(bossWave.getLog(), loaded.getLog());
        assertTrue(loaded.getLog().stream().anyMatch(line -> line.contains("gained")));
        assertTrue(loaded.getLog().stream().anyMatch(line -> line.startsWith("Wave 2, turn 1:")));
    }

    @Test
    void itemUseIsLoggedOnceAndSnapshotsDoNotChangeAfterMoreActions() {
        Battle battle = new Battle(List.of(hero, ally), List.of(slime()));
        Inventory inventory = new Inventory();
        Item potion = new HealingItem("Potion", 30);
        inventory.add(potion, 2);
        hero.takeDamage(40);
        UseItemInteractor useItem = new UseItemInteractor(new BattleItemDataAccess(battle, inventory),
                new UseItemPresenter(new ItemsViewModel()));
        useItem.execute(new UseItemInputData("Potion", 0));
        battle.next();
        BattleSnapshot checkpoint = battle.snapshot();
        Map<String, Integer> quantities = inventory.snapshot();

        inventory.consume(potion);
        battle.defend();
        assertEquals(1, quantities.get("Potion"));
        assertEquals(2, checkpoint.log.size());
        assertTrue(checkpoint.log.get(1).contains("Warrior uses Potion"));
        assertEquals(90, checkpoint.players.get(0).hp);
        assertEquals("Mage", Battle.restore(checkpoint).current().name);
    }

    @Test
    void restoredVictoryCanStartTheNextWaveWithoutDuplicatingTheOutcome() {
        Fighter slime = slime();
        Battle battle = new Battle(List.of(hero), List.of(slime));
        battle.attack(slime);
        Battle restored = Battle.restore(battle.snapshot());
        restored.next();
        assertTrue(restored.isVictory());
        assertEquals(1, restored.getLog().stream().filter(line -> line.endsWith("Enemy party defeated!")).count());
        assertEquals(2, new WaveProgression().nextWave(restored, List.of(slime())).getWave());
    }

    private Fighter slime() {
        return new Fighter("Slime", false, 1, 10, 5, 30, false, "slime");
    }
}
