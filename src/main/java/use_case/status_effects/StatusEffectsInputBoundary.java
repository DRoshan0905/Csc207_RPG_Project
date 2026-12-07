package use_case.status_effects;

/** Input boundary for applying status effects at the start of a turn. */
public interface StatusEffectsInputBoundary {
    /** Call when a new turn starts: applies the current fighter's status effects. */
    void execute();
}
