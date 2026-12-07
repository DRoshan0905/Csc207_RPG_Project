package interface_adapter.enemy_turn;

import use_case.enemy_turn.EnemyTurnInputBoundary;

/** Runs the enemy's turn when it is a monster's move. */
public class EnemyTurnController {
    private final EnemyTurnInputBoundary interactor;

    public EnemyTurnController(EnemyTurnInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
