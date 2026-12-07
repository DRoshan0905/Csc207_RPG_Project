package interface_adapter.party;

import use_case.party_management.PartyInputBoundary;
import java.util.List;
import java.util.Map;

/** Passes the team builder's roster, buff and confirm requests to the party use case. */
public final class PartyController {
    private final PartyInputBoundary input;

    public PartyController(PartyInputBoundary input) {
        this.input = input;
    }

    public void viewRoster() {
        input.viewRoster();
    }

    public Map<String, String> activeBuffs(List<String> ids) {
        return input.activeBuffs(ids);
    }

    public void confirm(List<String> ids) {
        input.confirm(ids);
    }
}
