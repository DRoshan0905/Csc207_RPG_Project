package use_case.enemy_drops;

public interface EnemyDropsOutputBoundary {
    /** Called after each check; the list of drops may be empty. */
    void prepareSuccessView(EnemyDropsOutputData outputData);
}
