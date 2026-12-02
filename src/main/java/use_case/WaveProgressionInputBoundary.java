package use_case;

import entity.Battle;
import entity.Fighter;

import java.util.List;

public interface WaveProgressionInputBoundary {
    Battle nextWave(Battle completed, List<Fighter> encounterEnemies);
}
