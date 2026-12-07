package interface_adapter.next_turn;

import org.junit.jupiter.api.Test;
import use_case.next_turn.NextTurnOutputData;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the next turn controller and presenter. */
class NextTurnAdapterTest {

    @Test
    void presenterCopiesOutputIntoViewModel() {
        NextTurnViewModel viewModel = new NextTurnViewModel();

        new NextTurnPresenter(viewModel).prepareSuccessView(new NextTurnOutputData(true, ""));

        assertTrue(viewModel.isBattleEnded());
        assertEquals("", viewModel.getCurrentFighterName());
    }

    @Test
    void controllerCallsTheInputBoundary() {
        int[] calls = {0};

        new NextTurnController(() -> calls[0]++).execute();

        assertEquals(1, calls[0]);
    }
}
