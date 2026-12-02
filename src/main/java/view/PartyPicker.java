package view;

import interface_adapter.party.PartyController;
import interface_adapter.party.PartyViewModel;
import interface_adapter.party.PartyViewModel.Row;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class PartyPicker extends JPanel {
    private static final int CAPACITY = 5;
    private enum SlotAction { SELECT, PLACE, SWAP }
    private SlotAction action = SlotAction.SELECT;
    private final List<Row> team = new ArrayList<>(Collections.nCopies(CAPACITY, null));
    private final List<JButton> slots = new ArrayList<>();
    private final Map<Row, JButton> cards = new HashMap<>();
    private final Map<Row, ImageIcon> portraits = new HashMap<>();
    private final Map<Row, ImageIcon> illustrations = new HashMap<>();
    private final JButton add = GameWindowStyle.button("Add to Team", true);
    private final JButton place = GameWindowStyle.button("Place in Slot", false);
    private final JButton swap = GameWindowStyle.button("Swap Slots", false);
    private final JButton remove = GameWindowStyle.button("Remove from Team", false);
    private final JButton start = GameWindowStyle.button("Start Battle", true);
    private final JButton back = GameWindowStyle.button("Back", false);
    private final PartyController controller;
    private final PartyViewModel model;
    private final JPanel synergies = new JPanel(new GridLayout(0, 1, 0, 2));
    private final JLabel count = label("", 14);
    private final JLabel artwork = new JLabel("", SwingConstants.CENTER);
    private final JLabel name = label("Select a hero", 22);
    private final JLabel[] stats = new JLabel[4];
    private Row selected;
    private int activeSlot = -1;
    private boolean loading;

    public PartyPicker(PartyController controller, PartyViewModel model, Runnable onBack) {
        super(new BorderLayout(12, 14));
        this.controller = controller;
        this.model = model;
        setBackground(GameWindowStyle.BACKGROUND);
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
        footer.add(count);
        footer.add(back);
        footer.add(start);
        JPanel lower = new JPanel(new BorderLayout(12, 0));
        lower.setOpaque(false);
        JPanel formation = new JPanel(new BorderLayout(0, 3));
        formation.setOpaque(false);
        formation.add(label("Active team synergies", 16), BorderLayout.NORTH);
        synergies.setOpaque(false);
        formation.add(synergies, BorderLayout.CENTER);
        lower.add(formation, BorderLayout.CENTER);
        lower.add(footer, BorderLayout.EAST);
        add(lower, BorderLayout.SOUTH);
        back.addActionListener(event -> onBack.run());
        start.addActionListener(event -> {
            controller.confirm(teamIds());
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
            slot.addActionListener(event -> chooseSlot(index));
            slots.add(slot);
            stack.add(slot);
        }
        remove.addActionListener(event -> {
            team.remove(activeSlot);
            team.removeIf(Objects::isNull);
            while (team.size() < CAPACITY) team.add(null);
            activeSlot = -1;
            refresh();
        });
        panel.add(stack, BorderLayout.CENTER);
        swap.addActionListener(event -> toggleAction(SlotAction.SWAP));
        panel.add(actions(remove, swap), BorderLayout.SOUTH);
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
            card.setIcon(scaled(source, 108, 80));
            card.setToolTipText(hero.name);
            card.getAccessibleContext().setAccessibleName(hero.name);
            card.setName("card-" + hero.id);
            card.addActionListener(event -> {
                activeSlot = -1;
                action = SlotAction.SELECT;
                select(hero);
            });
            cards.put(hero, card);
            grid.add(card);
        }
        add.addActionListener(event -> {
            team.set(team.indexOf(null), selected);
            activeSlot = -1;
            refresh();
        });
        panel.add(grid, BorderLayout.CENTER);
        place.addActionListener(event -> toggleAction(SlotAction.PLACE));
        panel.add(actions(add, place), BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel actions(JButton first, JButton second) {
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 4));
        buttons.setOpaque(false);
        buttons.add(first);
        buttons.add(second);
        return buttons;
    }

    private void toggleAction(SlotAction requested) {
        action = action == requested ? SlotAction.SELECT : requested;
        refresh();
    }

    private void chooseSlot(int index) {
        if (action == SlotAction.PLACE) {
            team.set(index, selected);
        } else if (action == SlotAction.SWAP) {
            Collections.swap(team, activeSlot, index);
        }
        action = SlotAction.SELECT;
        activeSlot = index;
        select(team.get(index));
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
        loading = value;
        refresh();
    }

    private List<String> teamIds() {
        return team.stream().filter(Objects::nonNull).map(row -> row.id).collect(Collectors.toList());
    }

    private void refreshSynergies() {
        controller.preview(teamIds());
        synergies.removeAll();
        if (model.synergies().isEmpty()) {
            synergies.add(label("Choose two heroes of the same type to activate a bonus.", 14));
        }
        for (String line : model.synergies()) {
            synergies.add(label(line, 14));
        }
        if (!model.combinedBonus().isEmpty()) {
            JLabel total = label(model.combinedBonus(), 14);
            total.setForeground(GameWindowStyle.ACCENT);
            synergies.add(total);
        }
    }

    private void refresh() {
        refreshSynergies();
        int occupied = CAPACITY - Collections.frequency(team, null);
        boolean choosing = action != SlotAction.SELECT;
        for (int i = 0; i < CAPACITY; i++) {
            JButton slot = slots.get(i);
            boolean filled = team.get(i) != null;
            String position = i == 0 ? "Front" : Integer.toString(i + 1);
            slot.setText(position + "   " + (filled ? team.get(i).name : "Empty"));
            slot.setIcon(filled ? portraits.get(team.get(i)) : null);
            slot.setEnabled(!loading && (filled || action == SlotAction.PLACE));
            slot.setToolTipText(action == SlotAction.PLACE && filled ? "Replace " + team.get(i).name : null);
            slot.setBorder(filled ? outline(i == activeSlot) : BorderFactory.createCompoundBorder(
                    BorderFactory.createDashedBorder(GameWindowStyle.BORDER),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        }
        cards.forEach((hero, card) -> {
            card.setEnabled(!loading);
            card.setBorder(outline(hero == selected));
        });
        add.setVisible(selected != null);
        add.setEnabled(!loading && selected != null && !choosing && occupied < CAPACITY);
        place.setVisible(selected != null && action != SlotAction.SWAP);
        place.setEnabled(!loading);
        place.setText(action == SlotAction.PLACE ? "Cancel placement" : "Place in Slot");
        swap.setVisible(activeSlot >= 0 && occupied >= 2 && action != SlotAction.PLACE);
        swap.setEnabled(!loading);
        swap.setText(action == SlotAction.SWAP ? "Cancel swap" : "Swap Slots");
        remove.setVisible(activeSlot >= 0);
        remove.setEnabled(!loading && !choosing && activeSlot >= 0);
        start.setEnabled(!loading && !choosing && occupied > 0);
        back.setEnabled(!loading);
        String prompt = occupied + " / 5 heroes";
        if (action == SlotAction.PLACE) prompt = "Choose an empty slot or replace a hero.";
        if (action == SlotAction.SWAP) prompt = "Choose the teammate to swap with.";
        count.setText(loading ? "Loading battle..." : prompt);
        revalidate();
        repaint();
    }
}
