package data_access;

import entity.GameState;
import entity.HeroDefinition;
import java.util.List;

public interface GameDataAccessInterface {

    GameAssets load() throws Exception;

    GameAssets loadParty(List<HeroDefinition> party) throws Exception;

    GameAssets load(GameState state) throws Exception;
}
