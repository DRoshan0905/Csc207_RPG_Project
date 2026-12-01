package use_case.save_load;

import java.io.IOException;

public interface SaveGameInputBoundary {
    boolean hasSave();
    GameState capture();
    void execute(GameState state) throws IOException;
}
