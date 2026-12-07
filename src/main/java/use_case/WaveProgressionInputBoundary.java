package use_case;

import entity.Battle;
import entity.Fighter;

import java.util.List;

/** Input boundary for advancing to the next wave. */
public interface WaveProgressionInputBoundary {
    Battle nextWave(Battle completed, List<Fighter> encounterEnemies);
}
