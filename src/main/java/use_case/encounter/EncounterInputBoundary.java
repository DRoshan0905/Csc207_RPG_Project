package use_case.encounter;

import entity.Battle;
import java.util.List;

public interface EncounterInputBoundary {
    Encounter start(List<String> heroIds);
    Encounter prepareNextWave(Battle completed);
}
