package use_case.battle_results;

/** Input boundary for summarizing a finished battle. */
public interface BattleResultsInputBoundary {
    /** Builds the summary for a battle that has ended. */
    void execute();
}
