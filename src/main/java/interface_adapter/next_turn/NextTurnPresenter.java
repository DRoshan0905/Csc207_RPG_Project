package interface_adapter.next_turn;

import use_case.next_turn.NextTurnOutputBoundary;
import use_case.next_turn.NextTurnOutputData;

/** Copies whose turn is next, or that the battle ended, into the view model. */
public class NextTurnPresenter implements NextTurnOutputBoundary {
    private final NextTurnViewModel viewModel;

    public NextTurnPresenter(NextTurnViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(NextTurnOutputData outputData) {
        viewModel.setBattleEnded(outputData.isBattleEnded());
        viewModel.setCurrentFighterName(outputData.getNextFighterName());
    }
}
