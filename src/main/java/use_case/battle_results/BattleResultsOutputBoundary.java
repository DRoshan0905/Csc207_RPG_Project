package use_case.battle_results;

public interface BattleResultsOutputBoundary {
    void prepareSuccessView(BattleResultsOutputData outputData);

    void prepareFailView(String error);
}
