package use_case.enemy_drops;

/** Input boundary for collecting drops from defeated enemies. */
public interface EnemyDropsInputBoundary {
    /** Rolls a drop for every enemy defeated since the last call. */
    void execute();
}
