package use_case.party_management;

import java.util.List;

public interface PartyOutputBoundary {
    void showRoster(List<HeroRosterData> heroes);
    void accepted(List<String> heroIds);
    void rejected(String message);
}
