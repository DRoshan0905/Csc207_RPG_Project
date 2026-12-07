package use_case.end_turn;

/** Output boundary for what happened at the end of a turn. */
public interface EndTurnOutputBoundary {
    void prepareSuccessView(EndTurnOutputData outputData);
}
