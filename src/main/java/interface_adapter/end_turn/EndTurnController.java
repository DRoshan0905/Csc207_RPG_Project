package interface_adapter.end_turn;

import use_case.end_turn.EndTurnInputBoundary;

/** Runs the end-of-turn use case after a hero or enemy acts. */
public class EndTurnController {
    private final EndTurnInputBoundary interactor;

    public EndTurnController(EndTurnInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
