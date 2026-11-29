package entity;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class GameState {
    public static final int FORMAT_VERSION = 3;

    public final int formatVersion;
    public final String savedAt;
    public final int backgroundId;
    public final int wave;
    public final List<FighterState> players;
    public final List<FighterState> enemies;
    public final List<String> turnOrder;
    public final int cursor;
    public final boolean ended;
    public final int turnNumber;
    public final List<String> log;
    public final Map<String, Integer> inventory;

    public GameState(String savedAt, int backgroundId, int wave, List<FighterState> players,
                     List<FighterState> enemies, List<String> turnOrder, int cursor, boolean ended,
                     int turnNumber, List<String> log, Map<String, Integer> inventory) {
        this.formatVersion = FORMAT_VERSION;
        this.savedAt = savedAt;
        this.backgroundId = backgroundId;
        this.wave = wave;
        this.players = List.copyOf(players);
        this.enemies = List.copyOf(enemies);
        this.turnOrder = List.copyOf(turnOrder);
        this.cursor = cursor;
        this.ended = ended;
        this.turnNumber = turnNumber;
        this.log = List.copyOf(log);
        this.inventory = Map.copyOf(inventory);
        validate();
    }

    public void validate() {
        Instant.parse(savedAt);
        require(formatVersion == FORMAT_VERSION && backgroundId >= 1 && backgroundId <= 24
                && wave >= 1 && turnNumber >= 1, "Invalid save version, background, wave, or turn");
        require(!players.isEmpty() && !enemies.isEmpty(), "A battle needs both teams");
        require(players.stream().allMatch(fighter -> fighter.player && !fighter.boss)
                && enemies.stream().noneMatch(fighter -> fighter.player), "Invalid fighter team");
        require(enemies.stream().noneMatch(fighter -> fighter.boss)
                || (wave % 2 == 0 && enemies.size() == 1), "Invalid boss encounter");

        Map<String, FighterState> roster = new HashMap<>();
        Stream.concat(players.stream(), enemies.stream()).forEach(fighter -> {
            fighter.validate(wave);
            require(roster.put(fighter.id, fighter) == null, "Duplicate fighter ID");
        });
        require(turnOrder.size() == roster.size() && roster.keySet().equals(new HashSet<>(turnOrder))
                && cursor >= 0 && cursor < turnOrder.size(), "Invalid saved turn order");
        boolean finished = players.stream().noneMatch(fighter -> fighter.hp > 0)
                || enemies.stream().noneMatch(fighter -> fighter.hp > 0);
        require(ended == finished && (ended || roster.get(turnOrder.get(cursor)).hp > 0),
                "Invalid saved battle outcome");
        require(log.stream().allMatch(message -> message != null && !message.isBlank()), "Invalid combat log");
        inventory.forEach((item, quantity) ->
                require(!item.isBlank() && quantity != null && quantity >= 0, "Invalid inventory entry"));
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    public static final class FighterState {
        public final String id;
        public final String assetId;
        public final String name;
        public final boolean player;
        public final int maxHp;
        public final int hp;
        public final int attack;
        public final int defense;
        public final int speed;
        public final boolean guarding;
        public final boolean boss;
        public final int wavesCleared;
        public final int finishingBlows;
        public final int attackBonus;
        public final int defenseBonus;
        public final int hpBonus;

        public FighterState(String id, String assetId, String name, boolean player, int maxHp, int hp,
                     int attack, int defense, int speed, boolean guarding, boolean boss,
                     int wavesCleared, int finishingBlows, int attackBonus, int defenseBonus, int hpBonus) {
            this.id = id;
            this.assetId = assetId;
            this.name = name;
            this.player = player;
            this.maxHp = maxHp;
            this.hp = hp;
            this.attack = attack;
            this.defense = defense;
            this.speed = speed;
            this.guarding = guarding;
            this.boss = boss;
            this.wavesCleared = wavesCleared;
            this.finishingBlows = finishingBlows;
            this.attackBonus = attackBonus;
            this.defenseBonus = defenseBonus;
            this.hpBonus = hpBonus;
        }

        private void validate(int wave) {
            long effectiveHp = maxHp + 5L * wavesCleared + hpBonus;
            require(id != null && !id.isBlank() && name != null && !name.isBlank()
                    && assetId != null && assetId.matches("[A-Za-z][A-Za-z0-9_-]{0,63}")
                    && maxHp > 0 && hp >= 0 && hp <= effectiveHp && effectiveHp <= Integer.MAX_VALUE
                    && attack >= 0 && (long) attack + wavesCleared + attackBonus <= Integer.MAX_VALUE
                    && defense >= 0 && (long) defense + wavesCleared + defenseBonus <= Integer.MAX_VALUE
                    && speed >= 0 && (!guarding || hp > 0), "Invalid fighter data");
            require(wavesCleared >= 0 && wavesCleared < wave && finishingBlows >= 0
                    && attackBonus >= 0 && attackBonus <= 2 && defenseBonus >= 0 && defenseBonus <= 2
                    && hpBonus >= 0 && hpBonus <= 6 && hpBonus % 3 == 0, "Invalid fighter progression");
            require(player || (wavesCleared == 0 && finishingBlows == 0
                    && attackBonus == 0 && defenseBonus == 0 && hpBonus == 0), "Invalid enemy progression");
        }
    }
}
