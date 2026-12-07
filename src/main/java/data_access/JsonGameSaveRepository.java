package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import entity.BattleSnapshot;
import entity.Stat;
import use_case.save_load.GameState;
import use_case.save_load.GameSaveRepository;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One local save slot. JSON and filesystem details stay outside the use cases. */
public final class JsonGameSaveRepository implements GameSaveRepository {
    private static final int FORMAT_VERSION = 4;
    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting()
            .setStrictness(Strictness.STRICT).create();

    public JsonGameSaveRepository(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(file);
    }

    @Override
    public void save(GameState state) throws IOException {
        JsonObject json = encode(state);
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), ".save-", ".tmp");
        try {
            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE);
                 Writer writer = Channels.newWriter(channel, StandardCharsets.UTF_8)) {
                gson.toJson(json, writer);
                writer.flush();
                channel.force(true);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public GameState load() throws IOException {
        if (!exists()) {
            throw new IOException("No saved game was found.");
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            require(json != null, "Missing save object");
            int version = number(json, "formatVersion");
            if (version == 2) {
                upgradeVersionTwo(json);
                version = 3;
            }
            if (version == 3) {
                upgradeVersionThree(json);
            } else if (version != FORMAT_VERSION) {
                throw new IOException("This save format is unsupported. The existing file has been kept.");
            }
            return decode(json);
        } catch (RuntimeException exception) {
            throw new IOException("The saved game is invalid or uses an unsupported format. "
                    + "You can start a new game; the existing file has been kept.", exception);
        }
    }

    private JsonObject encode(GameState state) {
        JsonObject json = gson.toJsonTree(state.battle).getAsJsonObject();
        json.addProperty("formatVersion", FORMAT_VERSION);
        json.addProperty("savedAt", state.savedAt);
        json.addProperty("backgroundId", state.backgroundId);
        json.add("inventory", gson.toJsonTree(state.inventory));
        json.addProperty("itemsUsed", state.itemsUsed);
        return json;
    }

    private void upgradeVersionTwo(JsonObject json) {
        json.addProperty("wave", 1);
        for (String side : new String[]{"players", "enemies"}) {
            for (JsonElement element : array(json, side)) {
                JsonObject fighter = element.getAsJsonObject();
                fighter.addProperty("boss", false);
                String[] bonusFields = {"wavesCleared", "finishingBlows", "attackBonus", "defenseBonus", "hpBonus"};
                for (String field : bonusFields) {
                    fighter.addProperty(field, 0);
                }
            }
        }
        JsonArray history = new JsonArray();
        for (JsonElement element : array(json, "log")) {
            JsonObject entry = element.getAsJsonObject();
            history.add("Wave 1, turn " + number(entry, "turn") + ": " + string(entry, "message"));
        }
        json.add("log", history);
        JsonObject counts = new JsonObject();
        for (JsonElement element : array(json, "inventory")) {
            JsonObject entry = element.getAsJsonObject();
            String name = string(entry, "name");
            require(!counts.has(name), "Duplicate inventory entry");
            counts.addProperty(name, number(entry, "quantity"));
        }
        json.add("inventory", counts);
    }

    private void upgradeVersionThree(JsonObject json) {
        int turnNumber = number(json, "turnNumber");
        require(turnNumber >= 1, "Invalid saved turn number");
        boolean ended = bool(json, "ended");
        json.addProperty("escaped", false);
        json.addProperty("turnsTaken", ended ? turnNumber : turnNumber - 1);
        json.addProperty("lastTurnCounted", ended);
        json.addProperty("itemsUsed", 0);
        for (String side : new String[]{"players", "enemies"}) {
            for (JsonElement element : array(json, side)) {
                JsonObject fighter = element.getAsJsonObject();
                fighter.add("boosts", new JsonObject());
                fighter.add("reductions", new JsonObject());
                fighter.add("poison", new JsonArray());
            }
        }
    }

    private GameState decode(JsonObject json) {
        JsonObject inventory = json.getAsJsonObject("inventory");
        Map<String, Integer> counts = new LinkedHashMap<>();
        inventory.keySet().forEach(name -> counts.put(name, number(inventory, name)));
        BattleSnapshot battle = new BattleSnapshot(number(json, "wave"),
                fighters(json, "players"), fighters(json, "enemies"), stringList(json, "turnOrder"),
                number(json, "cursor"), bool(json, "ended"), bool(json, "escaped"),
                number(json, "turnsTaken"), bool(json, "lastTurnCounted"), stringList(json, "log"));
        return new GameState(string(json, "savedAt"), number(json, "backgroundId"),
                battle, counts, number(json, "itemsUsed"));
    }

    private List<BattleSnapshot.FighterState> fighters(JsonObject json, String key) {
        List<BattleSnapshot.FighterState> result = new ArrayList<>();
        for (JsonElement element : array(json, key)) {
            JsonObject fighter = element.getAsJsonObject();
            result.add(new BattleSnapshot.FighterState(string(fighter, "id"), string(fighter, "assetId"),
                    string(fighter, "name"), bool(fighter, "player"), number(fighter, "maxHp"),
                    number(fighter, "hp"), number(fighter, "attack"), number(fighter, "defense"),
                    number(fighter, "speed"), bool(fighter, "guarding"), bool(fighter, "boss"),
                    number(fighter, "wavesCleared"), number(fighter, "finishingBlows"),
                    number(fighter, "attackBonus"), number(fighter, "defenseBonus"), number(fighter, "hpBonus"),
                    statChanges(fighter, "boosts"), statChanges(fighter, "reductions"), poison(fighter)));
        }
        return result;
    }

    private Map<Stat, Integer> statChanges(JsonObject fighter, String key) {
        JsonObject changes = fighter.getAsJsonObject(key);
        Map<Stat, Integer> result = new EnumMap<>(Stat.class);
        changes.keySet().forEach(stat -> result.put(Stat.valueOf(stat), number(changes, stat)));
        return result;
    }

    private List<BattleSnapshot.PoisonState> poison(JsonObject fighter) {
        List<BattleSnapshot.PoisonState> result = new ArrayList<>();
        for (JsonElement element : array(fighter, "poison")) {
            JsonObject effect = element.getAsJsonObject();
            result.add(new BattleSnapshot.PoisonState(number(effect, "percentOfMaxHp"), number(effect, "turnsLeft")));
        }
        return result;
    }

    private List<String> stringList(JsonObject json, String key) {
        List<String> result = new ArrayList<>();
        for (JsonElement value : array(json, key)) {
            require(value.isJsonPrimitive() && value.getAsJsonPrimitive().isString(), "Invalid " + key);
            result.add(value.getAsString());
        }
        return result;
    }

    private JsonArray array(JsonObject object, String key) {
        require(object.has(key) && object.get(key).isJsonArray(), "Missing array: " + key);
        return object.getAsJsonArray(key);
    }

    private String string(JsonObject object, String key) {
        require(object.has(key) && object.get(key).isJsonPrimitive()
                && object.getAsJsonPrimitive(key).isString(), "Missing string: " + key);
        return object.getAsJsonPrimitive(key).getAsString();
    }

    private int number(JsonObject object, String key) {
        require(object.has(key) && object.get(key).isJsonPrimitive()
                && object.getAsJsonPrimitive(key).isNumber(), "Missing number: " + key);
        return object.getAsJsonPrimitive(key).getAsBigDecimal().intValueExact();
    }

    private boolean bool(JsonObject object, String key) {
        require(object.has(key) && object.get(key).isJsonPrimitive()
                && object.getAsJsonPrimitive(key).isBoolean(), "Missing boolean: " + key);
        return object.getAsJsonPrimitive(key).getAsBoolean();
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
