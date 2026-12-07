package use_case.party_management;

import java.util.List;

/** Output boundary for the roster and for accepting or refusing a team. */
public interface PartyOutputBoundary {
    void showRoster(List<HeroRosterData> heroes);
    void accepted(List<String> heroIds);
    void rejected(String message);
}
