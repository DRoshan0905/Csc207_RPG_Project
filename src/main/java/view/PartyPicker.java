package view;

import interface_adapter.party.PartyController;
import interface_adapter.party.PartyViewModel;
import interface_adapter.party.PartyViewModel.Row;

import javax.swing.BorderFactory;
import javax.swing.GrayFilter;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.dnd.DragSource;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** The team builder: drag heroes from the roster into team slots and start the battle. */
public final class PartyPicker extends BackdropPanel {
    private static final int CAPACITY = 5;
    private final List<Row> team = new ArrayList<>();
    private final List<JButton> slots = new ArrayList<>();
    private final Map<Row, JButton> cards = new HashMap<>();
    private final Map<Row, ImageIcon> portraits = new HashMap<>();
    private final Map<Row, ImageIcon> illustrations = new HashMap<>();
    private final JButton add = GameWindowStyle.button("Add to Team", true);
    private final JButton remove = GameWindowStyle.button("Remove from Team", false);
    private final JButton start = GameWindowStyle.button("Start Battle", true);
    private final JButton back = GameWindowStyle.button("Back", false);
    private final JLabel count = label("", 14);
    private final JLabel buffs = label("", 14);
    private final PartyController controller;
    private final JLabel artwork = new JLabel("", SwingConstants.CENTER);
    private final JLabel name = label("Select a hero", 22);
    private final JLabel[] stats = new JLabel[4];
    private Row selected;
    private int activeSlot = -1;
    private int dropSlot = -1;
    private Icon draggedSprite;
    private Point dragPoint;
    private boolean loading;

    public PartyPicker(PartyController controller, PartyViewModel model, Runnable onBack) {
        super(new BorderLayout(12, 14), 165);
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        add(label("Build your party", 26), BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        controller.viewRoster();
        JPanel[] panels = {teamPanel(), rosterPanel(model.rows()), detailPanel()};
        double[] widths = {.29, .43, .28};
        for (int i = 0; i < panels.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = i;
            c.weightx = widths[i];
            c.weighty = 1;
            c.fill = GridBagConstraints.BOTH;
            c.insets = new Insets(0, i == 0 ? 0 : 6, 0, i == 2 ? 0 : 6);
            columns.add(panels[i], c);
        }
        add(columns, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.add(buffs);
        footer.add(count);
        footer.add(back);
        footer.add(start);
        add(footer, BorderLayout.SOUTH);
        back.addActionListener(event -> onBack.run());
        start.addActionListener(event -> {
            controller.confirm(team.stream().map(row -> row.id).collect(Collectors.toList()));
            if (!model.error().isEmpty()) count.setText(model.error());
        });
        refresh();
    }

    private JPanel teamPanel() {
        JPanel panel = column("Your team");
        JPanel stack = new JPanel(new GridLayout(CAPACITY, 1, 0, 7));
        stack.setOpaque(false);
        for (int i = 0; i < CAPACITY; i++) {
            final int index = i;
            JButton slot = GameWindowStyle.button("", false);
            slot.setName("slot-" + i);
            slot.setHorizontalAlignment(SwingConstants.LEFT);
            slot.setIconTextGap(12);
            slot.addActionListener(event -> {
                activeSlot = index;
                select(team.get(index));
            });
            slots.add(slot);
            stack.add(slot);
        }
        remove.addActionListener(event -> {
            team.remove(activeSlot);
            activeSlot = -1;
            refresh();
        });
        panel.add(stack, BorderLayout.CENTER);
        panel.add(remove, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel rosterPanel(List<Row> roster) {
        JPanel panel = column("Hero selection");
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setOpaque(false);
        for (Row hero : roster) {
            ImageIcon source = new ImageIcon(Objects.requireNonNull(
                    PartyPicker.class.getResource("/party/" + hero.id + ".png")));
            portraits.put(hero, scaled(source, 48, 40));
            illustrations.put(hero, scaled(source, 184, 150));
            JButton card = GameWindowStyle.button("", false);
            ImageIcon sprite = scaled(source, 108, 80);
            card.setIcon(sprite);
            card.setDisabledIcon(new ImageIcon(GrayFilter.createDisabledImage(sprite.getImage())));
            card.getAccessibleContext().setAccessibleName(hero.name);
            card.setName("card-" + hero.id);
            enableRosterDrag(card, hero);
            card.addActionListener(event -> {
                activeSlot = -1;
                select(hero);
            });
            cards.put(hero, card);
            grid.add(card);
        }
        add.addActionListener(event -> {
            team.add(selected);
            activeSlot = -1;
            refresh();
        });
        panel.add(grid, BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private void enableRosterDrag(JButton card, Row hero) {
        MouseAdapter drag = new MouseAdapter() {
            private Point pressed;
            private boolean dragging;

            @Override
            public void mousePressed(MouseEvent event) {
                pressed = SwingUtilities.isLeftMouseButton(event) ? event.getPoint() : null;
                dragging = false;
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (pressed == null || !canAdd(hero)) return;
                if (!dragging && pressed.distance(event.getPoint()) < DragSource.getDragThreshold()) return;
                dragging = true;
                draggedSprite = card.getIcon();
                dragPoint = SwingUtilities.convertPoint(card, event.getPoint(), PartyPicker.this);
                repaint();
                card.getModel().setArmed(false);
                int target = slotAt(card, event.getPoint());
                if (target != dropSlot) {
                    dropSlot = target;
                    refresh();
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                int target = dragging ? slotAt(card, event.getPoint()) : -1;
                pressed = null;
                dragging = false;
                dropSlot = -1;
                draggedSprite = null;
                if (target >= 0 && canAdd(hero)) {
                    team.add(target, hero);
                    activeSlot = target;
                    select(hero);
                } else {
                    refresh();
                }
            }
        };
        card.addMouseListener(drag);
        card.addMouseMotionListener(drag);
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (draggedSprite != null) {
            Graphics2D preview = (Graphics2D) graphics.create();
            preview.setComposite(AlphaComposite.SrcOver.derive(0.9f));
            draggedSprite.paintIcon(this, preview, dragPoint.x - draggedSprite.getIconWidth() / 2,
                    dragPoint.y - draggedSprite.getIconHeight() / 2);
            preview.dispose();
        }
    }

    private int slotAt(JButton card, Point point) {
        for (int i = 0; i < slots.size(); i++) {
            JButton slot = slots.get(i);
            if (slot.contains(SwingUtilities.convertPoint(card, point, slot))) {
                return Math.min(i, team.size());
            }
        }
        return -1;
    }

    private JPanel detailPanel() {
        JPanel panel = column("Selected hero");
        JPanel details = new JPanel(new GridLayout(0, 1, 0, 4));
        details.setOpaque(false);
        details.add(name);
        String[] labels = {"HP", "Attack", "Defense", "Speed"};
        for (int i = 0; i < labels.length; i++) {
            JPanel line = new JPanel(new BorderLayout());
            line.setOpaque(false);
            line.add(label(labels[i], 15), BorderLayout.WEST);
            stats[i] = label("?", 17);
            line.add(stats[i], BorderLayout.EAST);
            details.add(line);
        }
        panel.add(artwork, BorderLayout.CENTER);
        panel.add(details, BorderLayout.SOUTH);
        return panel;
    }

    private void select(Row hero) {
        selected = hero;
        artwork.setIcon(illustrations.get(hero));
        name.setText(hero.name);
        int[] values = {hero.hp, hero.attack, hero.defense, hero.speed};
        for (int i = 0; i < values.length; i++) stats[i].setText(Integer.toString(values[i]));
        refresh();
    }

    private static ImageIcon scaled(ImageIcon source, int width, int height) {
        double scale = Math.min((double) width / source.getIconWidth(), (double) height / source.getIconHeight());
        return new ImageIcon(source.getImage().getScaledInstance((int) (source.getIconWidth() * scale),
                (int) (source.getIconHeight() * scale), Image.SCALE_REPLICATE));
    }

    private static JPanel column(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(GameWindowStyle.PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(label(title, 19), BorderLayout.NORTH);
        return panel;
    }

    private static JLabel label(String text, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(GameWindowStyle.TEXT);
        label.setFont(label.getFont().deriveFont((float) size));
        return label;
    }

    private static Border outline(boolean selected) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                selected ? GameWindowStyle.ACCENT : GameWindowStyle.BORDER, selected ? 3 : 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    void setLoading(boolean value) {
        if (value) {
            draggedSprite = null;
            dropSlot = -1;
        }
        loading = value;
        refresh();
    }

    private boolean canAdd(Row hero) {
        return !loading && hero != null && !team.contains(hero) && team.size() < CAPACITY;
    }

    private void refresh() {
        List<String> teamIds = team.stream().map(row -> row.id).collect(Collectors.toList());
        Map<String, String> active = controller.activeBuffs(teamIds);
        String bonusLine = String.join(" &nbsp; ", active.values());
        for (int i = 0; i < CAPACITY; i++) {
            JButton slot = slots.get(i);
            boolean filled = i < team.size();
            String position = i == 0 ? "Front" : Integer.toString(i + 1);
            String label = position + "   " + (filled ? team.get(i).name : "Empty");
            if (filled && !active.isEmpty()) {
                label = "<html>" + position + " &nbsp; " + team.get(i).name
                        + "<br><font color='#78E68C'>" + bonusLine + "</font></html>";
            }
            slot.setText(label);
            slot.setIcon(filled ? portraits.get(team.get(i)) : null);
            slot.setEnabled(filled && !loading);
            slot.setBorder(filled ? outline(i == activeSlot) : BorderFactory.createCompoundBorder(
                    BorderFactory.createDashedBorder(GameWindowStyle.BORDER),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            if (i == dropSlot && !loading) slot.setBorder(outline(true));
        }
        cards.forEach((hero, card) -> {
            boolean onTeam = team.contains(hero);
            card.setEnabled(!loading && !onTeam);
            card.setBorder(outline(!onTeam && hero == selected));
            card.setToolTipText(onTeam ? hero.name + " (on your team)" : hero.name);
        });
        add.setVisible(selected != null);
        add.setEnabled(canAdd(selected));
        remove.setVisible(activeSlot >= 0);
        remove.setEnabled(!loading && activeSlot >= 0);
        start.setEnabled(!loading && !team.isEmpty());
        back.setEnabled(!loading);
        count.setText(loading ? "Loading battle..." : team.size() + " / 5 heroes");

        String buffList = active.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining("   •   "));
        buffs.setText(active.isEmpty() ? "Active buffs: None" : "Active buffs: " + buffList);
        buffs.setForeground(active.isEmpty() ? GameWindowStyle.MUTED : new Color(120, 230, 140));
        revalidate();
        repaint();
    }
}
