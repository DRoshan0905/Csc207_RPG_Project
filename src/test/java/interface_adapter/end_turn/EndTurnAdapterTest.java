package interface_adapter.end_turn;

import org.junit.jupiter.api.Test;
import use_case.end_turn.EndTurnOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the end-of-turn controller and presenter. */
class EndTurnAdapterTest {
    @Test
    void presenterPutsOneEventPerLine() {
        EndTurnViewModel viewModel = new EndTurnViewModel();

        new EndTurnPresenter(viewModel).prepareSuccessView(
                new EndTurnOutputData(List.of("Slime dropped a Potion!", "Bat takes 4 poison damage.")));

        assertEquals("Slime dropped a Potion!\nBat takes 4 poison damage.", viewModel.getMessage());
    }

    @Test
    void controllerCallsTheInputBoundary() {
        int[] calls = {0};

        new EndTurnController(() -> calls[0]++).execute();

        assertEquals(1, calls[0]);
    }
}
