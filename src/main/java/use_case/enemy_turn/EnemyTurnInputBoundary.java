package use_case.enemy_turn;

public interface EnemyTurnInputBoundary {
    /** Decides what the enemy whose turn it is will do. */
    void execute();
}
