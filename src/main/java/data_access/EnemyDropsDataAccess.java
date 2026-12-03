package data_access;

import entity.Battle;
import entity.DropTable;
import entity.Fighter;
import entity.Inventory;
import use_case.enemy_drops.EnemyDropsDataAccessInterface;

import java.util.List;

/** Connects the drop use case to the running battle and the party's inventory. */
public class EnemyDropsDataAccess implements EnemyDropsDataAccessInterface {
    private final Battle battle;
    private final Inventory inventory;
    private final DropTableCatalog dropTables;

    public EnemyDropsDataAccess(Battle battle, Inventory inventory, DropTableCatalog dropTables) {
        this.battle = battle;
        this.inventory = inventory;
        this.dropTables = dropTables;
    }

    @Override
    public List<Fighter> getEnemies() {
        return battle.getEnemies();
    }

    @Override
    public DropTable dropTableFor(Fighter enemy) {
        return dropTables.forEnemy(enemy);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public void recordDrops(String message) {
        battle.recordEvent(message);
    }
}
