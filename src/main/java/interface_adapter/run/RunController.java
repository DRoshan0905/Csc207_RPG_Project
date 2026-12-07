package interface_adapter.run;

import use_case.run.RunInputBoundary;

/** Tries to run from the current battle. */
public class RunController {
    private final RunInputBoundary interactor;

    public RunController(RunInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
