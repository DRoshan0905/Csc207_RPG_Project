package use_case.enemy_drops;

import entity.DropTable;
import entity.Fighter;
import entity.Inventory;

import java.util.List;

/** What the drop use case needs from the running game. */
public interface EnemyDropsDataAccessInterface {
    List<Fighter> getEnemies();

    /** The drop table for this enemy, or DropTable.NONE. */
    DropTable dropTableFor(Fighter enemy);

    Inventory getInventory();

    void recordDrops(String message);
}
