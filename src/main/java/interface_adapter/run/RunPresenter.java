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
        viewModel.setMessage(outputData.getMessage());
        viewModel.fireRunAttempted(outputData.isEscaped());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(error);
        viewModel.fireRunRefused();
    }
}
