package use_case.battle_results;

/** Output boundary for the battle summary or the reason there is none yet. */
public interface BattleResultsOutputBoundary {
    void prepareSuccessView(BattleResultsOutputData outputData);

    void prepareFailView(String error);
}
