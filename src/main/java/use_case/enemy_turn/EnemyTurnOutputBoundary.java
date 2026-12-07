package use_case.enemy_turn;

/** Output boundary for the enemy's chosen target. */
public interface EnemyTurnOutputBoundary {
    void prepareSuccessView(EnemyTurnOutputData outputData);
}
