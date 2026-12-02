package interface_adapter.party;

import use_case.party_management.PartyInputBoundary;
import java.util.List;

public final class PartyController {
    private final PartyInputBoundary input;

    public PartyController(PartyInputBoundary input) {
        this.input = input;
    }

    public void viewRoster() { input.viewRoster(); }

    public void preview(List<String> ids) { input.preview(ids); }

    public void confirm(List<String> ids) { input.confirm(ids); }
}
