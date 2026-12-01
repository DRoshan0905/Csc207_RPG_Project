package view;

import interface_adapter.items.ItemRow;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.items.UseItemController;
import interface_adapter.items.ViewItemsController;
import org.junit.jupiter.api.Test;
import use_case.use_item.UseItemInputData;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ItemMenuViewTest {
    private static final Rectangle BOX = new Rectangle(20, 400, 460, 126);

    private final ItemsViewModel viewModel = new ItemsViewModel();
    private final List<UseItemInputData> used = new ArrayList<>();
    private List<ItemRow> rows = rows(5);

    private final ItemMenuView menu = new ItemMenuView(viewModel,
            new ViewItemsController(() -> viewModel.setRows(rows)),
            new UseItemController(used::add),
            Map.of());

    private static List<ItemRow> rows(int count) {
        List<ItemRow> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(new ItemRow("Item " + i, "", "x1", i % 2 == 1, Set.of(0)));
        }
        return result;
    }

    // Inside the ▲ and ▼ buttons, which sit at the right edge of the box.
    private static Point upArrow() {
        return new Point(BOX.x + BOX.width - 17, BOX.y + 40);
    }

    private static Point downArrow() {
        return new Point(BOX.x + BOX.width - 17, BOX.y + 108);
    }

    @Test
    void downArrowKeyMovesHighlightAndScrollsToKeepItVisible() {
        menu.open();

        menu.moveHighlight(1);
        menu.moveHighlight(1);
        assertEquals(2, menu.highlightedIndex());
        assertEquals(0, menu.firstVisibleRow());

        menu.moveHighlight(1);
        assertEquals(3, menu.highlightedIndex());
        assertEquals(1, menu.firstVisibleRow());
    }

    @Test
    void upArrowKeyScrollsBackUp() {
        menu.open();
        for (int i = 0; i < 4; i++) {
            menu.moveHighlight(1);
        }
        assertEquals(2, menu.firstVisibleRow());

        menu.moveHighlight(-1);
        menu.moveHighlight(-1);
        menu.moveHighlight(-1);
        assertEquals(1, menu.highlightedIndex());
        assertEquals(1, menu.firstVisibleRow());
    }

    @Test
    void highlightStopsAtBothEnds() {
        menu.open();
        menu.moveHighlight(-1);
        assertEquals(0, menu.highlightedIndex());

        for (int i = 0; i < 10; i++) {
            menu.moveHighlight(1);
        }
        assertEquals(4, menu.highlightedIndex());
        assertEquals(2, menu.firstVisibleRow());
    }

    @Test
    void enterSelectsTheHighlightedItem() {
        menu.open();
        menu.moveHighlight(1);

        assertTrue(menu.selectHighlighted());

        assertEquals("Item 1", menu.selectedName());
        assertTrue(menu.targetsEnemies());
        assertTrue(viewModel.getMessage().contains("Item 1"));
    }

    @Test
    void movingToAnotherItemDropsTheSelection() {
        menu.open();
        menu.selectHighlighted();

        menu.moveHighlight(1);

        assertFalse(menu.hasSelection());
    }

    @Test
    void arrowButtonsScrollTheList() {
        menu.open();

        assertTrue(menu.clickArrow(downArrow(), BOX));
        assertEquals(1, menu.firstVisibleRow());
        assertTrue(menu.clickArrow(downArrow(), BOX));
        assertTrue(menu.clickArrow(downArrow(), BOX));
        assertEquals(2, menu.firstVisibleRow());

        assertTrue(menu.clickArrow(upArrow(), BOX));
        assertEquals(1, menu.firstVisibleRow());
    }

    @Test
    void scrollingKeepsTheHighlightOnAVisibleRow() {
        menu.open();

        menu.clickArrow(downArrow(), BOX);
        menu.clickArrow(downArrow(), BOX);

        assertEquals(2, menu.highlightedIndex());
    }

    @Test
    void noArrowsWhenEverythingFits() {
        rows = rows(3);
        menu.open();

        assertFalse(menu.clickArrow(downArrow(), BOX));
        assertEquals(0, menu.firstVisibleRow());
    }

    @Test
    void usingTheSelectedItemCallsTheUseCase() {
        menu.open();
        menu.selectHighlighted();

        assertTrue(menu.canUseAt(0));
        assertFalse(menu.canUseAt(1));
        menu.useOn(0);

        assertEquals(1, used.size());
        assertEquals("Item 0", used.get(0).getItemName());
        assertEquals(0, used.get(0).getTargetIndex());
    }
}
