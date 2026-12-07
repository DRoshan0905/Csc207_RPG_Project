package use_case.enemy_drops;

/** Output boundary for the items enemies dropped. */
public interface EnemyDropsOutputBoundary {
    /** Called after each check; the list of drops may be empty. */
    void prepareSuccessView(EnemyDropsOutputData outputData);
}
