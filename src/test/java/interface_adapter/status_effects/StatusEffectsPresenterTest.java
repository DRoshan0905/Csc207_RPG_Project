package interface_adapter.status_effects;

import org.junit.jupiter.api.Test;
import use_case.status_effects.StatusEffectsOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the status effect messages and controller. */
class StatusEffectsPresenterTest {

    private final StatusEffectsViewModel viewModel = new StatusEffectsViewModel();

    @Test
    void joinsMessagesIntoLines() {
        new StatusEffectsPresenter(viewModel).prepareSuccessView(new StatusEffectsOutputData(List.of(
                "Bat takes 4 poison damage.\nBat was defeated!",
                "Slime takes 8 poison damage.")));

        assertEquals("Bat takes 4 poison damage.\nBat was defeated!\nSlime takes 8 poison damage.",
                viewModel.getMessage());
    }

    @Test
    void noEffectsClearsMessage() {
        viewModel.setMessage("old");

        new StatusEffectsPresenter(viewModel).prepareSuccessView(new StatusEffectsOutputData(List.of()));

        assertEquals("", viewModel.getMessage());
    }

    @Test
    void controllerCallsUseCase() {
        int[] calls = {0};
        new StatusEffectsController(() -> calls[0]++).startTurn();

        assertEquals(1, calls[0]);
    }
}
