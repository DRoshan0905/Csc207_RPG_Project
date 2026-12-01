package data_access;

import entity.GameState;

public interface GameDataAccessInterface {

    GameAssets load() throws Exception;

    GameAssets load(GameState state) throws Exception;
}
