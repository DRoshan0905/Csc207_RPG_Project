package interface_adapter.party;

import java.util.List;

/** Roster rows and the current error message for the team builder. */
public final class PartyViewModel {
    public static final class Row {
        public final String id;
        public final String name;
        public final int hp;
        public final int attack;
        public final int defense;
        public final int speed;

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
    String error = "";

    public List<Row> rows() {
        return rows;
    }

    public String error() {
        return error;
    }
}
