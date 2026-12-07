package use_case.party_management;

import java.util.List;
import java.util.Map;

/** Input boundary for the team builder: roster, active buffs and confirming a team. */
public interface PartyInputBoundary {
    void viewRoster();
    Map<String, String> activeBuffs(List<String> ids);
    void confirm(List<String> ids);
}
