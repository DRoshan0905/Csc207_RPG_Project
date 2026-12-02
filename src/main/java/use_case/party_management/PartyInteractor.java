package use_case.party_management;

import entity.HeroDefinition;
import entity.FormationBonuses;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class PartyInteractor implements PartyInputBoundary {
    private final List<HeroDefinition> roster = List.of(HeroDefinition.values());
    private final Map<String, HeroDefinition> byId = roster.stream()
            .collect(Collectors.toMap(hero -> hero.id, hero -> hero));
    private final PartyOutputBoundary output;

    public PartyInteractor(PartyOutputBoundary output) {
        this.output = output;
    }

    public void viewRoster() {
        output.showRoster(roster);
    }

    public void preview(List<String> ids) {
        List<HeroDefinition> party = resolve(ids);
        if (party != null) {
            output.showFormation(FormationBonuses.forParty(party));
        }
    }

    public void confirm(List<String> ids) {
        if (ids.isEmpty()) {
            output.rejected("Choose one to five heroes.");
            return;
        }
        List<HeroDefinition> party = resolve(ids);
        if (party != null) {
            output.accepted(List.copyOf(party));
        }
    }

    private List<HeroDefinition> resolve(List<String> ids) {
        if (ids.size() > 5) {
            output.rejected("Choose one to five heroes.");
            return null;
        }
        List<HeroDefinition> party = new ArrayList<>();
        for (String id : ids) {
            HeroDefinition hero = byId.get(id);
            if (hero == null) {
                output.rejected("Choose heroes from the roster.");
                return null;
            }
            party.add(hero);
        }
        return party;
    }
}
