package interface_adapter.status_effects;

import use_case.status_effects.StatusEffectsOutputBoundary;
import use_case.status_effects.StatusEffectsOutputData;

/** Joins this turn's status effect messages into lines. */
public class StatusEffectsPresenter implements StatusEffectsOutputBoundary {
    private final StatusEffectsViewModel viewModel;

    public StatusEffectsPresenter(StatusEffectsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(StatusEffectsOutputData outputData) {
        viewModel.setMessage(String.join("\n", outputData.getMessages()));
    }
}
