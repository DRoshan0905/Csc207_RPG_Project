package interface_adapter;

import entity.Battle;
import entity.Inventory;
import use_case.save_load.GameState;
import use_case.save_load.SaveGameInteractor;

import java.io.IOException;

public final class SaveGameController {
    private final SaveGameInteractor interactor;

    public SaveGameController(SaveGameInteractor interactor) {
        this.interactor = interactor;
    }

    public boolean hasSave() {
        return interactor.hasSave();
    }

    public GameState capture(Battle battle, int backgroundId, Inventory inventory, int itemsUsedAtStart) {
        return interactor.capture(battle, backgroundId, inventory, itemsUsedAtStart);
    }

    public void save(GameState state) throws IOException {
        interactor.execute(state);
    }
}
