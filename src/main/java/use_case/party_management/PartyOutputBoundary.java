package use_case.party_management;

import entity.HeroDefinition;
import java.util.List;

public interface PartyOutputBoundary {
    void showRoster(List<HeroDefinition> heroes);
    void accepted(List<HeroDefinition> party);
    void rejected(String message);
}
