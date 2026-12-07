package data_access;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.Battle;
import entity.Fighter;
import entity.Inventory;
import entity.PoisonEffect;
import entity.Stat;
import use_case.save_load.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests save files round-trip, older versions load, and invalid saves are rejected. */
class JsonGameSaveRepositoryTest {
    @TempDir Path directory;
    private static final String TIME = "2026-11-29T20:00:00Z";
    private final Gson gson = new Gson();

    @Test
    void localFileRoundTripsProgressAndDoesNotReplenishInventory() throws Exception {
        Path path = directory.resolve("slot/save.json");
        JsonGameSaveRepository repository = new JsonGameSaveRepository(path);
        assertFalse(repository.exists());
        assertThrows(IOException.class, repository::load);
        GameState state = checkpoint();
        repository.save(state);

        GameState loaded = repository.load();
        assertEquals(gson.toJsonTree(state), gson.toJsonTree(loaded));
        Battle battle = Battle.restore(loaded.battle);
        assertEquals("Slime", battle.current().name);
        assertEquals(1, battle.getTurnsTaken());
        assertEquals(35, battle.getPlayers().get(0).getAttack());
        assertEquals(5, battle.current().getDefense());
        assertEquals(2, battle.current().getEffects().get(0).getTurnsLeft());
        assertTrue(battle.current().startTurn().contains("5 poison damage"));
        Inventory restored = new ItemCatalog().getInventory();
        restored.restore(loaded.inventory, loaded.itemsUsed);
        assertEquals(2, restored.getUsedCount());
        assertEquals(2, restored.count(restored.find("Potion")));
        assertNull(restored.find("Revive"));
        assertThrows(UnsupportedOperationException.class, () -> loaded.battle.log.clear());
    }

    @Test
    void versionTwoSuperpowersSaveLoadsWithoutModifyingTheOriginalFile() throws Exception {
        JsonObject json = versionThree();
        json.addProperty("formatVersion", 2);
        json.remove("wave");
        for (String side : List.of("players", "enemies")) {
            json.getAsJsonArray(side).forEach(entry -> {
                JsonObject fighter = entry.getAsJsonObject();
                for (String field : List.of("boss", "wavesCleared", "finishingBlows",
                        "attackBonus", "defenseBonus", "hpBonus")) {
                    fighter.remove(field);
                }
            });
        }
        JsonArray legacyLog = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("turn", 1);
        entry.addProperty("message", "Warrior braces for the next hit.");
        legacyLog.add(entry);
        json.add("log", legacyLog);
        json.add("inventory", gson.fromJson("[{\"type\":\"healing\",\"name\":\"Potion\","
                + "\"amount\":30,\"quantity\":2}]", JsonArray.class));

        Path path = directory.resolve("save.json");
        Files.writeString(path, json.toString());
        GameState loaded = new JsonGameSaveRepository(path).load();
        assertEquals(1, loaded.battle.wave);
        assertEquals(19, loaded.backgroundId);
        assertEquals(2, loaded.inventory.get("Potion"));
        assertEquals(List.of("Wave 1, turn 1: Warrior braces for the next hit."), loaded.battle.log);
        assertTrue(Battle.restore(loaded.battle).getPlayers().get(0).guarding);
        assertEquals(json.toString(), Files.readString(path));
    }

    @Test
    void versionThreeSaveKeepsItsTurnAndInventory() throws Exception {
        JsonObject json = versionThree();
        Path path = directory.resolve("save.json");
        Files.writeString(path, json.toString());
        GameState loaded = new JsonGameSaveRepository(path).load();
        Battle battle = Battle.restore(loaded.battle);
        assertEquals(1, battle.getTurnsTaken());
        assertEquals("Slime", battle.current().name);
        assertTrue(battle.current().getEffects().isEmpty());
        assertEquals(2, loaded.inventory.get("Potion"));
        assertEquals(json.toString(), Files.readString(path));
    }

    @Test
    void escapeRestoresAsACompletedBattleWithBothTeamsAlive() throws Exception {
        Battle battle = Battle.restore(checkpoint().battle);
        battle.escape();
        battle.next();
        JsonGameSaveRepository repository = new JsonGameSaveRepository(directory.resolve("save.json"));
        repository.save(new GameState(TIME, 19, battle.snapshot(), new Inventory().snapshot(), 0));

        Battle restored = Battle.restore(repository.load().battle);
        restored.next();
        assertTrue(restored.isEscaped());
        assertFalse(restored.isVictory());
        assertNull(restored.current());
        assertEquals("The party escaped!", restored.prompt());
        assertEquals(2, restored.getTurnsTaken());
    }

    @ParameterizedTest
    @ValueSource(strings = {"unknown version", "missing boss", "too much HP", "bad turn order", "fractional quantity"})
    void invalidSavesAreRejectedWithoutChangingTheFile(String problem) throws Exception {
        JsonObject json = writtenCheckpoint();
        JsonObject fighter = json.getAsJsonArray("players").get(0).getAsJsonObject();
        switch (problem) {
            case "unknown version": json.addProperty("formatVersion", 99); break;
            case "missing boss": fighter.remove("boss"); break;
            case "too much HP": fighter.addProperty("hp", 9000); break;
            case "bad turn order": json.addProperty("cursor", 100); break;
            case "fractional quantity": json.getAsJsonObject("inventory").addProperty("Potion", 1.5); break;
            default: fail("Unexpected test input");
        }
        Path path = directory.resolve("save.json");
        String contents = json.toString();
        Files.writeString(path, contents);
        assertThrows(IOException.class, new JsonGameSaveRepository(path)::load);
        assertEquals(contents, Files.readString(path));
    }

    @Test
    void olderFfbeFormatAndMalformedJsonAreKept() throws Exception {
        Path path = directory.resolve("save.json");
        JsonGameSaveRepository repository = new JsonGameSaveRepository(path);
        for (String contents : List.of("{\"formatVersion\":1}", "{")) {
            Files.writeString(path, contents);
            assertThrows(IOException.class, repository::load);
            assertEquals(contents, Files.readString(path));
        }
    }

    private GameState checkpoint() {
        Fighter warrior = new Fighter("Warrior", true, 100, 30, 20, 90, false, "warrior");
        Fighter slime = new Fighter("Slime", false, 50, 15, 8, 60, false, "slime");
        Battle battle = new Battle(List.of(warrior), List.of(slime));
        Inventory inventory = new ItemCatalog().getInventory();
        inventory.consume(inventory.find("Potion"));
        inventory.consume(inventory.find("Revive"));
        warrior.raiseStat(Stat.ATTACK, 5);
        slime.lowerStat(Stat.DEFENSE, 3);
        slime.addEffect(new PoisonEffect(10, 2));
        battle.defend();
        battle.next();
        return new GameState(TIME, 19, battle.snapshot(), inventory.snapshot(), inventory.getUsedCount());
    }

    private JsonObject writtenCheckpoint() throws IOException {
        Path fixture = directory.resolve("fixture.json");
        new JsonGameSaveRepository(fixture).save(checkpoint());
        return gson.fromJson(Files.readString(fixture), JsonObject.class);
    }

    private JsonObject versionThree() throws IOException {
        JsonObject json = writtenCheckpoint();
        json.addProperty("formatVersion", 3);
        json.addProperty("turnNumber", 2);
        for (String field : List.of("escaped", "turnsTaken", "lastTurnCounted", "itemsUsed")) {
            json.remove(field);
        }
        for (String side : List.of("players", "enemies")) {
            json.getAsJsonArray(side).forEach(entry -> {
                JsonObject fighter = entry.getAsJsonObject();
                for (String field : List.of("boosts", "reductions", "poison")) {
                    fighter.remove(field);
                }
            });
        }
        return json;
    }
}
