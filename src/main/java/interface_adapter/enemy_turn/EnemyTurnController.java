package interface_adapter.enemy_turn;

import use_case.enemy_turn.EnemyTurnInputBoundary;

public class EnemyTurnController {
    private final EnemyTurnInputBoundary interactor;

    public EnemyTurnController(EnemyTurnInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
