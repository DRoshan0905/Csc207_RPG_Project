package use_case.next_turn;

/** Output boundary for the next fighter or the end of the battle. */
public interface NextTurnOutputBoundary {
    void prepareSuccessView(NextTurnOutputData outputData);
}
