package use_case.next_turn;

/** Input boundary for moving to the next turn. */
public interface NextTurnInputBoundary {
    /** Ends the current fighter's turn and moves to the next living fighter. */
    void execute();
}
