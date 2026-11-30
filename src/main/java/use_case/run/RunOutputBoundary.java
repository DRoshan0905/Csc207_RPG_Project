package use_case.run;

public interface RunOutputBoundary {
    /** The hero tried to run; the output says whether it worked. */
    void prepareSuccessView(RunOutputData outputData);

    /** Running was not allowed, so no turn was used. */
    void prepareFailView(String error);
}
