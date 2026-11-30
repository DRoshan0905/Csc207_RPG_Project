package interface_adapter.run;

import use_case.run.RunOutputBoundary;
import use_case.run.RunOutputData;

public class RunPresenter implements RunOutputBoundary {
    private final RunViewModel viewModel;

    public RunPresenter(RunViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(RunOutputData outputData) {
        if (outputData.isEscaped()) {
            viewModel.setMessage(outputData.getRunnerName()
                    + " led the party away. You escaped!");
        } else {
            viewModel.setMessage(outputData.getRunnerName()
                    + " tried to run (" + outputData.getChancePercent()
                    + "% chance) but couldn't get away!");
        }
        viewModel.fireRunAttempted(outputData.isEscaped());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(error);
        viewModel.fireRunRefused();
    }
}
