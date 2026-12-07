package interface_adapter.end_turn;

import use_case.end_turn.EndTurnOutputBoundary;
import use_case.end_turn.EndTurnOutputData;

/** Puts each end-of-turn event on its own line of the battle message. */
public class EndTurnPresenter implements EndTurnOutputBoundary {
    private final EndTurnViewModel viewModel;

    public EndTurnPresenter(EndTurnViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EndTurnOutputData outputData) {
        viewModel.setMessage(String.join("\n", outputData.getMessages()));
    }
}
