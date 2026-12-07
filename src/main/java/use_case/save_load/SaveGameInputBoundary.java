package use_case.save_load;

import java.io.IOException;

/** Input boundary for capturing a checkpoint and writing it to the save slot. */
public interface SaveGameInputBoundary {
    boolean hasSave();
    GameState capture();
    void execute(GameState state) throws IOException;
}
