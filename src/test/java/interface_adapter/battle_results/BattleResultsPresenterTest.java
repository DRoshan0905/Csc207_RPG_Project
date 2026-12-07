package interface_adapter.battle_results;

import org.junit.jupiter.api.Test;
import use_case.battle_results.BattleResultsOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the results screen text for victory, defeat and escape. */
class BattleResultsPresenterTest {

    private final BattleResultsViewModel viewModel = new BattleResultsViewModel();

    @Test
    void formatsVictory() {
        int[] events = {0};
        viewModel.addPropertyChangeListener(e -> events[0]++);

        new BattleResultsPresenter(viewModel).prepareSuccessView(
                new BattleResultsOutputData(true, 2, 14, 1, 4, 5, 3, 3));

        assertEquals("VICTORY!", viewModel.getTitle());
        assertEquals("Wave 2 cleared", viewModel.getSubtitle());
        assertEquals(List.of(
                "Turns taken: 14",
                "Items used: 1",
                "Heroes standing: 4 / 5",
                "Enemies defeated: 3 / 3"), viewModel.getStats());
        assertTrue(viewModel.isVictory());
        assertEquals(1, events[0]);
    }

    @Test
    void formatsDefeat() {
        new BattleResultsPresenter(viewModel).prepareSuccessView(
                new BattleResultsOutputData(false, 4, 30, 0, 0, 5, 1, 3));

        assertEquals("DEFEAT", viewModel.getTitle());
        assertEquals("Your party fell on wave 4", viewModel.getSubtitle());
        assertFalse(viewModel.isVictory());
    }

    @Test
    void formatsEscape() {
        new BattleResultsPresenter(viewModel).prepareSuccessView(
                new BattleResultsOutputData(false, true, 3, 9, 0, 5, 5, 1, 3));

        assertEquals("ESCAPED", viewModel.getTitle());
        assertEquals("You got away on wave 3", viewModel.getSubtitle());
        assertFalse(viewModel.isVictory());
    }

    @Test
    void failKeepsErrorWithoutFiringResults() {
        int[] events = {0};
        viewModel.addPropertyChangeListener(e -> events[0]++);

        new BattleResultsPresenter(viewModel).prepareFailView("The battle isn't over yet.");

        assertEquals("The battle isn't over yet.", viewModel.getError());
        assertEquals(0, events[0]);
    }

    @Test
    void controllerCallsUseCase() {
        int[] calls = {0};
        new BattleResultsController(() -> calls[0]++).showResults();

        assertEquals(1, calls[0]);
    }
}
