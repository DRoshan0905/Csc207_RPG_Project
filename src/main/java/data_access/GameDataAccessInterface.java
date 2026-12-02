package data_access;

import use_case.save_load.GameState;
import use_case.encounter.Encounter;

public interface GameDataAccessInterface {

    GameAssets load(Encounter encounter) throws Exception;

    GameAssets load(GameState state) throws Exception;
}
