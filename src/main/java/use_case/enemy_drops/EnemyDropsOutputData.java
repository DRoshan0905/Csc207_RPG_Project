package use_case.enemy_drops;

import java.util.List;
import java.util.StringJoiner;

/** Each item dropped this turn and the enemy that dropped it. */
public class EnemyDropsOutputData {

    /** One enemy's drop. */
    public static final class Drop {
        private final String enemyName;
        private final String itemName;

        public Drop(String enemyName, String itemName) {
            this.enemyName = enemyName;
            this.itemName = itemName;
        }

        public String getEnemyName() {
            return enemyName;
        }

        public String getItemName() {
            return itemName;
        }
    }

    private final List<Drop> drops;

    public EnemyDropsOutputData(List<Drop> drops) {
        this.drops = List.copyOf(drops);
    }

    public List<Drop> getDrops() {
        return drops;
    }

    public String getMessage() {
        StringJoiner lines = new StringJoiner("\n");
        for (Drop drop : drops) {
            String item = drop.getItemName();
            String article = "AEIOUaeiou".indexOf(item.charAt(0)) >= 0 ? "an" : "a";
            lines.add(drop.getEnemyName() + " dropped " + article + " " + item + "!");
        }
        return lines.toString();
    }
}
