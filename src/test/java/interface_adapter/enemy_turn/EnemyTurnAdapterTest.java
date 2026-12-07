package interface_adapter.enemy_turn;

import org.junit.jupiter.api.Test;
import use_case.enemy_turn.EnemyTurnOutputData;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the enemy turn controller and presenter. */
class EnemyTurnAdapterTest {
    @Test
    void presenterStoresTheTarget() {
        EnemyTurnViewModel viewModel = new EnemyTurnViewModel();

        new EnemyTurnPresenter(viewModel).prepareSuccessView(new EnemyTurnOutputData("Bat", 1));

        assertEquals(1, viewModel.getTargetIndex());
    }

    @Test
    void controllerCallsTheInputBoundary() {
        int[] calls = {0};

        new EnemyTurnController(() -> calls[0]++).execute();

        assertEquals(1, calls[0]);
    }
}
