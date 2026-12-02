package data_access;

import use_case.save_load.GameState;
import entity.HeroDefinition;
import java.util.List;

public interface GameDataAccessInterface {

    GameAssets load() throws Exception;

    GameAssets loadParty(List<HeroDefinition> party) throws Exception;

    GameAssets load(GameState state) throws Exception;
}
