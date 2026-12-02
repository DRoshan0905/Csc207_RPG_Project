package use_case.encounter;

import entity.Battle;
import entity.HeroDefinition;
import java.util.List;

public interface EncounterInputBoundary {
    Encounter start(List<HeroDefinition> party);
    Encounter prepareNextWave(Battle completed);
}
