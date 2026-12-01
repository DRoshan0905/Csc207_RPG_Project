package interface_adapter.run;

import use_case.run.RunInputBoundary;

public class RunController {
    private final RunInputBoundary interactor;

    public RunController(RunInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
