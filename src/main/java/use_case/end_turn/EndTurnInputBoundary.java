package use_case.end_turn;

public interface EndTurnInputBoundary {
    /** Finishes the current turn and starts the next one. */
    void execute();
}
