package interface_adapter.run;

import org.junit.jupiter.api.Test;
import use_case.run.RunOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the run messages for escaping, failing and being refused. */
class RunPresenterTest {

    private final RunViewModel viewModel = new RunViewModel();
    private final List<String> events = new ArrayList<>();
    private final List<Object> values = new ArrayList<>();

    RunPresenterTest() {
        viewModel.addPropertyChangeListener(e -> {
            events.add(e.getPropertyName());
            values.add(e.getNewValue());
        });
    }

    @Test
    void successfulEscape() {
        new RunPresenter(viewModel).prepareSuccessView(new RunOutputData("Bowman", true, 60));

        assertEquals("Bowman led the party away. You escaped!", viewModel.getMessage());
        assertEquals(List.of(RunViewModel.RUN_ATTEMPTED), events);
        assertEquals(List.of(true), values);
    }

    @Test
    void failedEscapeShowsChance() {
        new RunPresenter(viewModel).prepareSuccessView(new RunOutputData("Mage", false, 45));

        assertEquals("Mage tried to run (45% chance) but couldn't get away!", viewModel.getMessage());
        assertEquals(List.of(RunViewModel.RUN_ATTEMPTED), events);
        assertEquals(List.of(false), values);
    }

    @Test
    void refusedRun() {
        new RunPresenter(viewModel).prepareFailView("You can't run from a boss!");

        assertEquals("You can't run from a boss!", viewModel.getMessage());
        assertEquals(List.of(RunViewModel.RUN_REFUSED), events);
    }

    @Test
    void controllerCallsUseCase() {
        int[] calls = {0};
        new RunController(() -> calls[0]++).execute();

        assertEquals(1, calls[0]);
    }
}
