package use_case.encounter;

import entity.Battle;
import java.util.List;

/** Input boundary for starting a run or drawing the next wave's enemies. */
public interface EncounterInputBoundary {
    Encounter start(List<String> heroIds);
    Encounter prepareNextWave(Battle completed);
}
