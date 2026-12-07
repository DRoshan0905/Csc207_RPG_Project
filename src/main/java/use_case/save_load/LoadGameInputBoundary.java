package use_case.save_load;

import use_case.battle_log.BattleLogOutputData;

import java.io.IOException;

/** Input boundary for checking, loading and reading the log of a saved game. */
public interface LoadGameInputBoundary {
    boolean hasSave();
    GameState execute() throws IOException;
    BattleLogOutputData loadLog() throws IOException;
}
