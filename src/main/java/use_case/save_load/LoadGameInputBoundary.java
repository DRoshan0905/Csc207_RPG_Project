package use_case.save_load;

import use_case.battle_log.BattleLogOutputData;

import java.io.IOException;

public interface LoadGameInputBoundary {
    boolean hasSave();
    GameState execute() throws IOException;
    BattleLogOutputData loadLog() throws IOException;
}
