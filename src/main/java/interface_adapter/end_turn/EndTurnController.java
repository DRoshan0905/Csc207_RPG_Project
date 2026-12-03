package interface_adapter.end_turn;

import use_case.end_turn.EndTurnInputBoundary;

public class EndTurnController {
    private final EndTurnInputBoundary interactor;

    public EndTurnController(EndTurnInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
