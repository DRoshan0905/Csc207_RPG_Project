package use_case.enemy_turn;

/** Input boundary for running an enemy's turn. */
public interface EnemyTurnInputBoundary {
    /** Decides what the enemy whose turn it is will do. */
    void execute();
}
