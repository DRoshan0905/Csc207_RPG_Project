package interface_adapter.next_turn;

import use_case.next_turn.NextTurnInputBoundary;

public class NextTurnController {
    private final NextTurnInputBoundary interactor;

    public NextTurnController(NextTurnInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
