package use_case.party_management;

import entity.HeroDefinition;
import interface_adapter.party.PartyController;
import interface_adapter.party.PartyPresenter;
import interface_adapter.party.PartyViewModel;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the team builder's roster, valid and invalid teams, and read-only results. */
class PartySelectionTest {
    private List<String> party;
    private final PartyViewModel model = new PartyViewModel();
    private final PartyController controller = new PartyController(new PartyInteractor(
            new PartyPresenter(model, result -> party = result)));

    @Test void rosterShowsTheStatsUsedInBattle() {
        controller.viewRoster();
        assertEquals(6, model.rows().size());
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
        for (List<String> invalid : Arrays.asList(null, List.<String>of(), List.of("warrior", "unknown"),
                Arrays.asList("mage", null), List.of("wizard"), Collections.nCopies(6, "mage"))) {
            controller.confirm(invalid);
            assertFalse(model.error().isEmpty());
            assertNull(party);
        }
    }

    @Test void acceptsSoloSubsetAndFullPartyInPlayerOrder() {
        controller.confirm(List.of("Wizard"));
        assertEquals(List.of("Wizard"), party);
        controller.confirm(List.of("Wizard", "paladin"));
        assertEquals(List.of("Wizard", "paladin"), party);
        controller.confirm(List.of("Wizard", "bowman", "mage", "paladin", "warrior"));
        assertEquals(List.of("Wizard", "bowman", "mage", "paladin", "warrior"), party);
        controller.confirm(Collections.nCopies(5, "warrior"));
        assertEquals("Choose each hero only once.", model.error());
    }

    @Test void selectionCallbackReceivesAnImmutableSnapshotAndClearsPreviousError() {
        controller.confirm(List.of());
        List<String> ids = new ArrayList<>(List.of("Wizard", "mage"));
        controller.confirm(ids);
        ids.clear();
        assertEquals(List.of("Wizard", "mage"), party);
        assertThrows(UnsupportedOperationException.class, () -> party.clear());
        assertEquals("", model.error());
    }

    @Test void rosterCollectionsAreReadOnlyBeforeAndAfterPresentation() {
        PartyOutputBoundary output = new PartyPresenter(model, ignored -> fail("Unexpected start"));
        new PartyInteractor(new PartyOutputBoundary() {
            public void showRoster(List<HeroRosterData> heroes) {
                assertThrows(UnsupportedOperationException.class, () -> heroes.clear());
                output.showRoster(heroes);
            }
            public void accepted(List<String> ids) { fail("Unexpected selection"); }
            public void rejected(String message) { fail(message); }
        }).viewRoster();
        assertThrows(UnsupportedOperationException.class, () -> model.rows().clear());
    }
}
