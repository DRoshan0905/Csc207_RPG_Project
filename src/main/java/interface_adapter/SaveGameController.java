package interface_adapter;

import use_case.save_load.GameState;
import use_case.save_load.SaveGameInputBoundary;

import java.io.IOException;

/** Captures a checkpoint during battle and writes it to the save slot. */
public final class SaveGameController {
    private final SaveGameInputBoundary interactor;

    public SaveGameController(SaveGameInputBoundary interactor) {
        this.interactor = interactor;
    }

    public boolean hasSave() {
        return interactor.hasSave();
    }

    public PendingSave capture() {
        GameState state = interactor.capture();
        return () -> interactor.execute(state);
    }

    @FunctionalInterface
    public interface PendingSave {
        void write() throws IOException;
    }
}
