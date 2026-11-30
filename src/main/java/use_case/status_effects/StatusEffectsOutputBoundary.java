package use_case.status_effects;

public interface StatusEffectsOutputBoundary {
    /** Called after each turn start; the list is empty if nothing happened. */
    void prepareSuccessView(StatusEffectsOutputData outputData);
}
