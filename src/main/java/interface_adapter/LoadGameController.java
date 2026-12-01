package interface_adapter;

import use_case.save_load.GameState;
import use_case.save_load.LoadGameInteractor;

import java.io.IOException;

public final class LoadGameController {
    private final LoadGameInteractor interactor;

    public LoadGameController(LoadGameInteractor interactor) {
        this.interactor = interactor;
    }

    public boolean hasSave() {
        return interactor.hasSave();
    }

    public GameState load() throws IOException {
        return interactor.execute();
    }
}
