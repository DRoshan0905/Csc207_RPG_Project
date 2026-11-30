package use_case.enemy_drops;

import java.util.List;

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
}
