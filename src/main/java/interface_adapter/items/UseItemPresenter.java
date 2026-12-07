package interface_adapter.items;

import use_case.use_item.UseItemOutputBoundary;
import use_case.use_item.UseItemOutputData;

/** Updates the item menu and battle message after an item is used or refused. */
public class UseItemPresenter implements UseItemOutputBoundary {
    private final ItemsViewModel viewModel;

    public UseItemPresenter(ItemsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(UseItemOutputData outputData) {
        viewModel.setMessage(outputData.getMessage());

        viewModel.setLastUse(outputData.getItemKind(), outputData.isEnemyTarget());
        viewModel.fireItemUsed(outputData.getTargetIndex());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(error);
    }
}
