package use_case.party_management;

import entity.HeroDefinition;
import interface_adapter.party.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PartySelectionTest {
    private List<HeroDefinition> party;
    private final PartyViewModel model = new PartyViewModel();
    private final PartyController controller = new PartyController(new PartyInteractor(
            new PartyPresenter(model, result -> party = result)));

    @Test void rosterShowsTheStatsUsedInBattle() {
        controller.viewRoster();
        assertEquals(5, model.rows().size());
        for (int i = 0; i < model.rows().size(); i++) {
            var row = model.rows().get(i);
            var fighter = HeroDefinition.values()[i].createFighter();
            assertEquals(fighter.assetId, row.id);
            assertEquals(fighter.name, row.name);
            assertArrayEquals(new int[]{fighter.hp, fighter.attack, fighter.defense, fighter.speed},
                    new int[]{row.hp, row.attack, row.defense, row.speed});
        }
    }

    @Test void rejectsInvalidLineups() {
        for (List<String> invalid : List.of(List.<String>of(), List.of("unknown"), java.util.Collections.nCopies(6, "mage"))) {
            controller.confirm(invalid);
            assertFalse(model.error().isEmpty());
            assertNull(party);
        }
    }

    @Test void acceptsSoloSubsetAndFullPartyInPlayerOrder() {
        controller.confirm(List.of("Wizard"));
        assertEquals(List.of(HeroDefinition.WIZARD), party);
        controller.confirm(List.of("Wizard", "paladin"));
        assertEquals(List.of(HeroDefinition.WIZARD, HeroDefinition.PALADIN), party);
        controller.confirm(List.of("Wizard", "bowman", "mage", "paladin", "warrior"));
        assertEquals(HeroDefinition.WIZARD, party.get(0));
        assertEquals(HeroDefinition.WARRIOR, party.get(4));
        controller.confirm(java.util.Collections.nCopies(5, "warrior"));
        assertEquals(java.util.Collections.nCopies(5, HeroDefinition.WARRIOR), party);
    }
}
