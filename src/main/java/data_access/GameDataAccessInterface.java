package data_access;

import use_case.save_load.GameState;

public interface GameDataAccessInterface {

    GameAssets load() throws Exception;

    GameAssets load(GameState state) throws Exception;
}
