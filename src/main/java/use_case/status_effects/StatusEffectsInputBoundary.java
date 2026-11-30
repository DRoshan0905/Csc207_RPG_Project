package use_case.status_effects;

public interface StatusEffectsInputBoundary {
    /** Call when a new turn starts: applies the current fighter's status effects. */
    void execute();
}
