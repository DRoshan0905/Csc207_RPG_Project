package interface_adapter.enemy_drops;

import use_case.enemy_drops.EnemyDropsOutputBoundary;
import use_case.enemy_drops.EnemyDropsOutputData;

public class EnemyDropsPresenter implements EnemyDropsOutputBoundary {
    private final EnemyDropsViewModel viewModel;

    public EnemyDropsPresenter(EnemyDropsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EnemyDropsOutputData outputData) {
        viewModel.setMessage(outputData.getMessage());
    }
}
