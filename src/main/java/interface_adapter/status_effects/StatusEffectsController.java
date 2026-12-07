package interface_adapter.status_effects;

import use_case.status_effects.StatusEffectsInputBoundary;

/** Applies status effects such as poison when a fighter's turn starts. */
public class StatusEffectsController {
    private final StatusEffectsInputBoundary interactor;

    public StatusEffectsController(StatusEffectsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void startTurn() {
        interactor.execute();
    }
}
