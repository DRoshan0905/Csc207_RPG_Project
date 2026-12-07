package use_case.end_turn;

/** Input boundary for finishing a turn. */
public interface EndTurnInputBoundary {
    /** Finishes the current turn and starts the next one. */
    void execute();
}
