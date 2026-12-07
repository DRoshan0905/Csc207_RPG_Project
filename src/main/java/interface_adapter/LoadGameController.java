package interface_adapter;

import use_case.save_load.GameState;
import use_case.save_load.LoadGameInputBoundary;

import java.io.IOException;

/** Checks for a save and loads the saved game or its battle log for the title screen. */
public final class LoadGameController {
    private final LoadGameInputBoundary interactor;

    public LoadGameController(LoadGameInputBoundary interactor) {
        this.interactor = interactor;
    }

    public boolean hasSave() {
        return interactor.hasSave();
    }

    public GameState load() throws IOException {
        return interactor.execute();
    }

    public BattleLogViewData loadLog() throws IOException {
        return new BattleLogViewData(interactor.loadLog());
    }
}
