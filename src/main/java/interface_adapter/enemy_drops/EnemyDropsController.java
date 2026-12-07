package interface_adapter.enemy_drops;

import use_case.enemy_drops.EnemyDropsInputBoundary;

/** Collects item drops from enemies defeated this turn. */
public class EnemyDropsController {
    private final EnemyDropsInputBoundary interactor;

    public EnemyDropsController(EnemyDropsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Call after each turn to collect drops from newly defeated enemies. */
    public void collectDrops() {
        interactor.execute();
    }
}
