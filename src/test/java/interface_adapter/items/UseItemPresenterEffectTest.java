package interface_adapter.items;

import org.junit.jupiter.api.Test;
import use_case.use_item.UseItemOutputData;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that the view model knows which item was used before listeners run. */
class UseItemPresenterEffectTest {
    @Test
    void viewModelKnowsTheItemKindAndSideBeforeListenersRun() {
        ItemsViewModel viewModel = new ItemsViewModel();
        String[] seenKind = new String[1];
        boolean[] seenEnemy = new boolean[1];
        viewModel.addPropertyChangeListener(e -> {
            seenKind[0] = viewModel.getLastItemKind();
            seenEnemy[0] = viewModel.isLastTargetEnemy();
        });

        new UseItemPresenter(viewModel).prepareSuccessView(new UseItemOutputData(
                "Bowman", "Poison Vial", "Slime", "poisoned", true, 1, "STATUS_EFFECT"));

        assertEquals("STATUS_EFFECT", seenKind[0]);
        assertTrue(seenEnemy[0]);
    }

    @Test
    void startsWithNoItemUsed() {
        ItemsViewModel viewModel = new ItemsViewModel();

        assertEquals("", viewModel.getLastItemKind());
        assertFalse(viewModel.isLastTargetEnemy());
    }
}
