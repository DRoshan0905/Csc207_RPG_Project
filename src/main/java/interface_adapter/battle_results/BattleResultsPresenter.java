package interface_adapter.battle_results;

import use_case.battle_results.BattleResultsOutputBoundary;
import use_case.battle_results.BattleResultsOutputData;

import java.util.List;

public class BattleResultsPresenter implements BattleResultsOutputBoundary {
    private final BattleResultsViewModel viewModel;

    public BattleResultsPresenter(BattleResultsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(BattleResultsOutputData data) {
        String title = data.isVictory() ? "VICTORY!" : "DEFEAT";
        String subtitle = data.isVictory()
                ? "Wave " + data.getWave() + " cleared"
                : "Your party fell on wave " + data.getWave();

        viewModel.setResults(title, subtitle, List.of(
                "Turns taken: " + data.getTurnsTaken(),
                "Items used: " + data.getItemsUsed(),
                "Heroes standing: " + data.getHeroesStanding() + " / " + data.getHeroCount(),
                "Enemies defeated: " + data.getEnemiesDefeated() + " / " + data.getEnemyCount()
        ), data.isVictory());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setError(error);
    }
}
