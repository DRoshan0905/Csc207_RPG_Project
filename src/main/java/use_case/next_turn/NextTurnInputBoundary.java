package use_case.next_turn;

public interface NextTurnInputBoundary {
    /** Ends the current fighter's turn and moves to the next living fighter. */
    void execute();
}
