package interface_adapter.battle_results;

import use_case.battle_results.BattleResultsInputBoundary;

public class BattleResultsController {
    private final BattleResultsInputBoundary interactor;

    public BattleResultsController(BattleResultsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void showResults() {
        interactor.execute();
    }
}
