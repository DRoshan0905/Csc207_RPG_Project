package data_access;

import use_case.save_load.GameState;
import use_case.encounter.Encounter;

/** Loads the assets for a new encounter or for a saved game. */
public interface GameDataAccessInterface {

    GameAssets load(Encounter encounter) throws Exception;

    GameAssets load(GameState state) throws Exception;
}
