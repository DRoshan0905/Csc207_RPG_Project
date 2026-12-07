package interface_adapter.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests that combat success and failure messages reach the view model. */
class CombatPresenterTest {

    @Test
    void successMessageGoesToViewModel() {
        BattleViewModel viewModel = new BattleViewModel();

        new CombatPresenter(viewModel).success("Warrior dealt 12 damage to Slime.");

        assertEquals("Warrior dealt 12 damage to Slime.", viewModel.getMessage());
    }

    @Test
    void failMessageGoesToViewModel() {
        BattleViewModel viewModel = new BattleViewModel();

        new CombatPresenter(viewModel).fail("Choose a living enemy target.");

        assertEquals("Choose a living enemy target.", viewModel.getMessage());
    }

    @Test
    void viewModelStartsWithLoadingMessage() {
        assertEquals("Loading characters and animations...",
                new BattleViewModel().getMessage());
    }
}
