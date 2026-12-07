package interface_adapter.enemy_turn;

import use_case.enemy_turn.EnemyTurnOutputBoundary;
import use_case.enemy_turn.EnemyTurnOutputData;

/** Passes the hero the enemy chose to attack to the view model. */
public class EnemyTurnPresenter implements EnemyTurnOutputBoundary {
    private final EnemyTurnViewModel viewModel;

    public EnemyTurnPresenter(EnemyTurnViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EnemyTurnOutputData outputData) {
        viewModel.setTargetIndex(outputData.getTargetIndex());
    }
}
