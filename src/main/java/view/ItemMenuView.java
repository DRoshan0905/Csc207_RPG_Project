package view;

import interface_adapter.items.ItemRow;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.items.UseItemController;
import interface_adapter.items.ViewItemsController;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/**
 * The item list shown in the bottom-left box. Rows can be picked with the mouse
 * or with Up/Down and Enter; the ▲/▼ buttons on the right scroll the list.
 */
public class ItemMenuView {
    static final int MAX_ROWS = 3;
    private static final int ARROW_SIZE = 22;

    private static final Color TEXT = new Color(239, 248, 255);
    private static final Color ACCENT = new Color(105, 217, 242);
    private static final Color MUTED = new Color(150, 180, 195);
    private static final Color DISABLED = new Color(150, 180, 195, 70);
    private static final Color DIMMED = new Color(150, 180, 195, 110);

    private final ItemsViewModel viewModel;
    private final ViewItemsController viewItems;
    private final UseItemController useItem;
    private final Map<String, BufferedImage> icons;

    private boolean open;
    private ItemRow selected;

    // Row picked with the keyboard; Enter selects it.
    private int highlighted;

    // Index of the first visible row when there are more than MAX_ROWS.
    private int scroll;

    public ItemMenuView(ItemsViewModel viewModel,
                        ViewItemsController viewItems,
                        UseItemController useItem,
                        Map<String, BufferedImage> icons) {
        this.viewModel = viewModel;
        this.viewItems = viewItems;
        this.useItem = useItem;
        this.icons = icons;
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
        selected = null;
        highlighted = 0;
        scroll = 0;
        viewItems.execute();
        // Start on something that can be used, not on an item nobody needs.
        List<ItemRow> rows = viewModel.getRows();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).isUsable()) {
                highlighted = i;
                scroll = Math.max(0, Math.min(lastScroll(), i - MAX_ROWS + 1));
                break;
            }
        }
    }

    /** Scrolls the list by whole rows; positive moves down. */
    public void scroll(int rows) {
        scroll = Math.max(0, Math.min(lastScroll(), scroll + rows));
        // Keep the keyboard highlight on a visible row.
        highlighted = Math.max(scroll, Math.min(scroll + MAX_ROWS - 1, highlighted));
    }

    /**
     * Moves the keyboard highlight by one row (negative is up) and scrolls so it
     * stays visible. Picking a different row drops the current selection.
     */
    public void moveHighlight(int direction) {
        int size = viewModel.getRows().size();
        if (!open || size == 0) {
            return;
        }
        int next = Math.max(0, Math.min(size - 1, highlighted + Integer.signum(direction)));
        if (next != highlighted) {
            selected = null;
        }
        highlighted = next;
        if (highlighted < scroll) {
            scroll = highlighted;
        } else if (highlighted >= scroll + MAX_ROWS) {
            scroll = highlighted - MAX_ROWS + 1;
        }
    }

    /**
     * Selects the highlighted row. Returns false if nothing was selected: the
     * list is empty, or the item can't be used on anyone right now.
     */
    public boolean selectHighlighted() {
        List<ItemRow> rows = viewModel.getRows();
        if (!open || rows.isEmpty()) {
            return false;
        }
        return choose(rows.get(Math.min(highlighted, rows.size() - 1)));
    }

    public void close() {
        open = false;
        selected = null;
    }

    /** Drops the chosen item but keeps the list open. */
    public void clearSelection() {
        selected = null;
    }

    public boolean hasSelection() {
        return selected != null;
    }

    /** True if the selected item is used on enemies. */
    public boolean targetsEnemies() {
        return selected != null && selected.targetsEnemies();
    }

    /** Whether the selected item works on this position of its target side. */
    public boolean canUseAt(int targetIndex) {
        return selected != null && selected.canUseOn(targetIndex);
    }

    /** Uses the selected item on this position of its target side. */
    public void useOn(int targetIndex) {
        if (selected != null) {
            useItem.execute(selected.getName(), targetIndex);
        }
    }

    public boolean contains(Point point, Rectangle box) {
        return rowAt(point, box) >= 0 || arrowAt(point, box) != 0;
    }

    /**
     * Handles a click on an item row. Returns false if no row was clicked; use
     * hasSelection() to see whether the item can be targeted.
     */
    public boolean select(Point point, Rectangle box) {
        int index = rowAt(point, box);

        if (index < 0) {
            return false;
        }

        highlighted = index;
        choose(viewModel.getRows().get(index));
        return true;
    }

    /** Scrolls if a ▲/▼ button was clicked. Returns false otherwise. */
    public boolean clickArrow(Point point, Rectangle box) {
        int direction = arrowAt(point, box);
        if (direction == 0) {
            return false;
        }
        scroll(direction);
        return true;
    }

    int highlightedIndex() {
        return highlighted;
    }

    int firstVisibleRow() {
        return scroll;
    }

    String selectedName() {
        return selected == null ? null : selected.getName();
    }

    /** Selects the row if it can be used, otherwise says why not. */
    private boolean choose(ItemRow row) {
        if (!row.isUsable()) {
            selected = null;
            viewModel.setMessage("Nobody needs " + row.getName() + " right now.");
            return false;
        }
        selected = row;
        viewModel.setMessage(
                (row.targetsEnemies() ? "Pick an enemy" : "Pick a hero")
                        + " for " + row.getName() + ": Left/Right, Enter.");
        return true;
    }

    public void draw(Graphics2D graphics, Rectangle box, Point mouse) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.clip(box);

        text(g, viewModel.getMessage(),
                box.x + 12, box.y + 20, 13, ACCENT);

        for (int i = 0; i < visibleRows(); i++) {
            int index = scroll + i;
            drawRow(g, viewModel.getRows().get(index), index,
                    rowBox(box, i), mouse);
        }

        if (scrollable()) {
            drawArrow(g, upArrow(box), true, scroll > 0, mouse);
            drawArrow(g, downArrow(box), false, scroll < lastScroll(), mouse);
        }

        g.dispose();
    }

    private void drawRow(Graphics2D g, ItemRow row, int index,
                         Rectangle r, Point mouse) {
        boolean chosen = row == selected;
        boolean keyboard = index == highlighted;
        if (chosen || keyboard || r.contains(mouse)) {
            g.setColor(new Color(
                    105, 217, 242, chosen ? 75 : keyboard ? 50 : 35));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
        }
        if (keyboard) {
            g.setColor(ACCENT);
            g.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 6, 6);
        }

        BufferedImage icon = icons.get(row.getName());

        if (icon != null) {
            // Double small pixel art, but keep larger icons inside the row.
            double scale = Math.min(2.0, 24.0 / icon.getHeight());
            int w = (int) (icon.getWidth() * scale);
            int h = (int) (icon.getHeight() * scale);

            g.drawImage(icon, r.x + 18 - w / 2,
                    r.y + (r.height - h) / 2, w, h, null);
        }

        // Items nobody can use right now are dimmed.
        boolean usable = row.isUsable();
        text(g, row.getName(), r.x + 40, r.y + 20, 14, usable ? TEXT : DIMMED);
        text(g, row.getDescription(),
                r.x + 150, r.y + 20, 12, usable ? MUTED : DIMMED);
        text(g, row.getCount(),
                r.x + r.width - 32, r.y + 20, 14, usable ? ACCENT : DIMMED);
    }

    private void drawArrow(Graphics2D g, Rectangle r, boolean up,
                           boolean enabled, Point mouse) {
        if (enabled && r.contains(mouse)) {
            g.setColor(new Color(105, 217, 242, 45));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
        }
        g.setColor(enabled ? ACCENT : DISABLED);
        g.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 6, 6);

        int cx = r.x + r.width / 2;
        int top = r.y + 7;
        int bottom = r.y + r.height - 7;
        Polygon triangle = up
                ? new Polygon(new int[]{cx - 6, cx + 6, cx}, new int[]{bottom, bottom, top}, 3)
                : new Polygon(new int[]{cx - 6, cx + 6, cx}, new int[]{top, top, bottom}, 3);
        g.fillPolygon(triangle);
    }

    /** -1 for ▲, 1 for ▼, 0 if the point is on neither (or they are hidden). */
    private int arrowAt(Point point, Rectangle box) {
        if (!scrollable() || point == null) {
            return 0;
        }
        if (upArrow(box).contains(point)) {
            return -1;
        }
        if (downArrow(box).contains(point)) {
            return 1;
        }
        return 0;
    }

    private int rowAt(Point point, Rectangle box) {
        if (point == null) {
            return -1;
        }
        for (int i = 0; i < visibleRows(); i++) {
            if (rowBox(box, i).contains(point)) {
                return scroll + i;
            }
        }
        return -1;
    }

    private boolean scrollable() {
        return viewModel.getRows().size() > MAX_ROWS;
    }

    private int lastScroll() {
        return Math.max(0, viewModel.getRows().size() - MAX_ROWS);
    }

    private int visibleRows() {
        return Math.min(MAX_ROWS, viewModel.getRows().size() - scroll);
    }

    private Rectangle rowBox(Rectangle box, int i) {
        int arrows = scrollable() ? ARROW_SIZE + 6 : 0;
        return new Rectangle(
                box.x + 6, box.y + 28 + i * 32, box.width - 12 - arrows, 30);
    }

    private Rectangle upArrow(Rectangle box) {
        return new Rectangle(box.x + box.width - 6 - ARROW_SIZE,
                box.y + 32, ARROW_SIZE, ARROW_SIZE);
    }

    private Rectangle downArrow(Rectangle box) {
        return new Rectangle(box.x + box.width - 6 - ARROW_SIZE,
                box.y + 28 + MAX_ROWS * 32 - ARROW_SIZE - 6, ARROW_SIZE, ARROW_SIZE);
    }

    private void text(Graphics2D g, String text,
                      int x, int y, int size, Color color) {
        g.setFont(new Font("Dialog", Font.BOLD, size));
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
