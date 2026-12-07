package interface_adapter.enemy_drops;

import org.junit.jupiter.api.Test;
import use_case.enemy_drops.EnemyDropsOutputData;
import use_case.enemy_drops.EnemyDropsOutputData.Drop;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the item-drop messages and the drops controller. */
class EnemyDropsPresenterTest {

    private final EnemyDropsViewModel viewModel = new EnemyDropsViewModel();
    private final EnemyDropsPresenter presenter = new EnemyDropsPresenter(viewModel);

    @Test
    void oneLinePerDrop() {
        presenter.prepareSuccessView(new EnemyDropsOutputData(List.of(
                new Drop("Slime", "Potion"),
                new Drop("Bat Boss", "Super Potion"))));

        assertEquals("Slime dropped a Potion!\nBat Boss dropped a Super Potion!",
                viewModel.getMessage());
    }

    @Test
    void usesAnBeforeVowels() {
        presenter.prepareSuccessView(new EnemyDropsOutputData(List.of(
                new Drop("Mushroom", "Elixir"))));

        assertEquals("Mushroom dropped an Elixir!", viewModel.getMessage());
    }

    @Test
    void noDropsClearsMessage() {
        viewModel.setMessage("old");

        presenter.prepareSuccessView(new EnemyDropsOutputData(List.of()));

        assertEquals("", viewModel.getMessage());
    }

    @Test
    void controllerCallsUseCase() {
        int[] calls = {0};
        new EnemyDropsController(() -> calls[0]++).collectDrops();

        assertEquals(1, calls[0]);
    }
}
