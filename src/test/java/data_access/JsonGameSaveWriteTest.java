package data_access;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Battle;
import entity.Fighter;
import entity.Inventory;
import entity.PoisonEffect;
import entity.Stat;
import use_case.save_load.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that a checkpoint is written with the current fighters and battle log. */
class JsonGameSaveWriteTest {
    @TempDir Path directory;

    @Test
    void writesDetachedCheckpointWithCurrentFightersAndLog() throws Exception {
        Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90, false, "warrior");
        Fighter enemy = new Fighter("Slime", false, 50, 15, 8, 60, false, "slime");
        Battle battle = new Battle(List.of(hero), List.of(enemy));
        Inventory inventory = new ItemCatalog().getInventory();
        inventory.consume(inventory.find("Potion"));
        hero.raiseStat(Stat.ATTACK, 5);
        enemy.addEffect(new PoisonEffect(10, 2));
        battle.defend();
        battle.next();
        GameState checkpoint = new GameState("2026-12-01T17:00:00Z", 19, battle.snapshot(),
                inventory.snapshot(), inventory.getUsedCount());

        inventory.consume(inventory.find("Potion"));
        hero.takeDamage(15);
        Path file = directory.resolve("slot/save.json");
        JsonGameSaveRepository repository = new JsonGameSaveRepository(file);
        assertFalse(repository.exists());
        repository.save(checkpoint);
        assertTrue(repository.exists());

        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals(4, json.get("formatVersion").getAsInt());
        assertEquals(1, json.get("cursor").getAsInt());
        assertEquals(1, json.get("itemsUsed").getAsInt());
        assertEquals(2, json.getAsJsonObject("inventory").get("Potion").getAsInt());
        assertEquals(100, json.getAsJsonArray("players").get(0).getAsJsonObject().get("hp").getAsInt());
        assertTrue(json.getAsJsonArray("log").get(1).getAsString().contains("Warrior is defending"));
        assertEquals(5, checkpoint.battle.players.get(0).boosts.get(Stat.ATTACK));
        assertEquals(2, checkpoint.battle.enemies.get(0).poison.get(0).turnsLeft);
    }
}
