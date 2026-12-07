package use_case.save_load;

import use_case.battle_log.BattleLogOutputData;

import java.io.IOException;

/** Loads a saved game or its battle log through the save repository. */
public final class LoadGameInteractor implements LoadGameInputBoundary {
    private final GameSaveRepository repository;

    public LoadGameInteractor(GameSaveRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean hasSave() {
        return repository.exists();
    }

    @Override
    public GameState execute() throws IOException {
        return repository.load();
    }

    @Override
    public BattleLogOutputData loadLog() throws IOException {
        GameState state = execute();
        return new BattleLogOutputData(state.battle.log, state.battle.ended, state.savedAt);
    }
}
