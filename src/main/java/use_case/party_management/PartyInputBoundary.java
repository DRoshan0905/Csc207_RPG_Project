package use_case.party_management;

import java.util.List;
import java.util.Map;

public interface PartyInputBoundary {
    void viewRoster();
    Map<String, String> activeBuffs(List<String> ids);
    void confirm(List<String> ids);
}
