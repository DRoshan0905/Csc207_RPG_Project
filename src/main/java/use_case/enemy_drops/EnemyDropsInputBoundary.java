package use_case.enemy_drops;

public interface EnemyDropsInputBoundary {
    /** Rolls a drop for every enemy defeated since the last call. */
    void execute();
}
