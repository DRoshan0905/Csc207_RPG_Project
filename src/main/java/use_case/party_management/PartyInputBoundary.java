package use_case.party_management;

import java.util.List;

public interface PartyInputBoundary {
    void viewRoster();
    void preview(List<String> ids);
    void confirm(List<String> ids);
}
