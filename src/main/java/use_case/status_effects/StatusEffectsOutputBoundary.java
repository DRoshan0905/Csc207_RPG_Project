package use_case.status_effects;

/** Output boundary for the status effects that just took effect. */
public interface StatusEffectsOutputBoundary {
    /** Called after each turn start; the list is empty if nothing happened. */
    void prepareSuccessView(StatusEffectsOutputData outputData);
}
