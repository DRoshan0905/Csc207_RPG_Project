package interface_adapter.party;

import java.util.List;

public final class PartyViewModel {
    public static final class Row {
        public final String id, name;
        public final int hp, attack, defense, speed;

        Row(String id, String name, int hp, int attack, int defense, int speed) {
            this.id = id;
            this.name = name;
            this.hp = hp;
            this.attack = attack;
            this.defense = defense;
            this.speed = speed;
        }
    }

    List<Row> rows = List.of();
    List<String> synergies = List.of();
    String combinedBonus = "";
    public List<String> synergies() { return synergies; }
    public String combinedBonus() { return combinedBonus; }

    String error = "";

    public List<Row> rows() { return rows; }
    public String error() { return error; }
}
