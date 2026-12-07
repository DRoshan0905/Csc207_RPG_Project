package view;

import interface_adapter.party.PartyController;
import interface_adapter.party.PartyPresenter;
import interface_adapter.party.PartyViewModel;
import org.junit.jupiter.api.Test;
import use_case.encounter.EncounterInteractor;
import use_case.encounter.Encounter;
import java.util.concurrent.atomic.AtomicReference;
import use_case.party_management.PartyInteractor;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests building a team by dragging cards and the pair bonus footer. */
class PartyPickerTest {
    @Test void footerTracksBothPairsAndRemovalBeforeBattle() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PartyViewModel model = new PartyViewModel();
            PartyPicker picker = new PartyPicker(new PartyController(new PartyInteractor(
                    new PartyPresenter(model, ids -> fail("Preview started a battle")))), model, () -> {});
            JPanel footer = (JPanel) ((BorderLayout) picker.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
            JLabel preview = (JLabel) footer.getComponent(0);
            assertEquals("Active buffs: None", preview.getText());
            List<AbstractButton> buttons = new ArrayList<>();
            collectButtons(picker, buttons);
            for (String id : List.of("warrior", "warrior2", "mage", "Wizard")) {
                button(buttons, "card-" + id).doClick();
                button(buttons, "Add to Team").doClick();
                assertFalse(button(buttons, "card-" + id).isEnabled());
            }
            assertTrue(preview.getText().contains("Warrior pair: +10% ATK"));
            assertTrue(preview.getText().contains("Mage pair: +10% skill damage"));
            for (int i = 0; i < 4; i++) {
                String label = button(buttons, "slot-" + i).getText();
                assertTrue(label.contains("+10% ATK") && label.contains("+10% skill damage"));
            }
            assertFalse(button(buttons, "slot-4").getText().contains("+10%"));
            button(buttons, "slot-0").doClick();
            button(buttons, "Remove from Team").doClick();
            assertTrue(button(buttons, "card-warrior").isEnabled());
            assertFalse(button(buttons, "card-warrior2").isEnabled());
            assertEquals("Active buffs: Mage pair: +10% skill damage", preview.getText());
            assertTrue(button(buttons, "slot-0").getText().contains("+10% skill damage"));
            assertFalse(button(buttons, "slot-0").getText().contains("+10% ATK"));
            assertFalse(button(buttons, "slot-3").getText().contains("+10%"));
        });
    }

    @Test void draggingCardsBuildsAnOrderedTeamWithoutPressingAdd() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<String> started = new ArrayList<>();
            PartyViewModel model = new PartyViewModel();
            PartyPicker picker = new PartyPicker(new PartyController(new PartyInteractor(
                    new PartyPresenter(model, started::addAll))), model, () -> {});
            picker.setSize(1120, 700);
            layoutChildren(picker);
            List<AbstractButton> buttons = new ArrayList<>();
            collectButtons(picker, buttons);
            AbstractButton warrior = button(buttons, "card-warrior");
            AbstractButton wizard = button(buttons, "card-Wizard");
            AbstractButton front = button(buttons, "slot-0");
            AbstractButton end = button(buttons, "slot-4");
            drag(warrior, end);
            assertFalse(warrior.isEnabled());
            assertEquals("Warrior (on your team)", warrior.getToolTipText());
            assertTrue(wizard.isEnabled());
            drag(wizard, front);
            drag(wizard, button(buttons, "Back"));
            drag(warrior, end);
            for (String id : List.of("warrior2", "paladin", "bowman")) drag(button(buttons, "card-" + id), end);
            drag(wizard, front);
            button(buttons, "Start Battle").doClick();
            assertEquals(List.of("Wizard", "warrior", "warrior2", "paladin", "bowman"), started);
        });
    }

    private static void layoutChildren(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) layoutChildren((Container) child);
        }
    }

    private static void drag(AbstractButton card, AbstractButton destination) {
        Point target = SwingUtilities.convertPoint(destination, destination.getWidth() / 2,
                destination.getHeight() / 2, card);
        long now = System.currentTimeMillis();
        card.dispatchEvent(new MouseEvent(card, MouseEvent.MOUSE_PRESSED, now, MouseEvent.BUTTON1_DOWN_MASK,
                5, 5, 1, false, MouseEvent.BUTTON1));
        card.dispatchEvent(new MouseEvent(card, MouseEvent.MOUSE_DRAGGED, now, MouseEvent.BUTTON1_DOWN_MASK,
                target.x, target.y, 0, false, MouseEvent.NOBUTTON));
        card.dispatchEvent(new MouseEvent(card, MouseEvent.MOUSE_RELEASED, now, 0,
                target.x, target.y, 1, false, MouseEvent.BUTTON1));
    }

    @Test void selectsOnTheEventThreadAndRetainsChoicesAfterLoading() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<Encounter> started = new AtomicReference<>();
            EncounterInteractor encounters = new EncounterInteractor(bound -> 0);
            PartyViewModel model = new PartyViewModel();
            PartyPicker picker = new PartyPicker(new PartyController(new PartyInteractor(
                    new PartyPresenter(model, ids -> started.set(encounters.start(ids))))), model, () -> {});
            List<AbstractButton> buttons = new ArrayList<>();
            collectButtons(picker, buttons);
            AbstractButton start = button(buttons, "Start Battle");
            AbstractButton add = button(buttons, "Add to Team");
            AbstractButton remove = button(buttons, "Remove from Team");
            assertFalse(start.isEnabled());
            assertFalse(add.isVisible());
            assertFalse(remove.isVisible());
            AbstractButton warrior = button(buttons, "card-warrior");
            assertEquals("Warrior", warrior.getToolTipText());
            warrior.doClick();
            assertTrue(add.isVisible());
            add.doClick();
            assertFalse(add.isEnabled());
            for (String id : List.of("warrior2", "mage", "paladin", "bowman")) {
                button(buttons, "card-" + id).doClick();
                add.doClick();
            }
            assertFalse(add.isEnabled());
            assertTrue(start.isEnabled());
            start.doClick();
            var heroes = started.get().battle.getPlayers();
            assertEquals(5, heroes.size());
            assertEquals("warrior2", heroes.get(1).assetId);
            assertEquals(5, heroes.stream().distinct().count());

            button(buttons, "slot-1").doClick();
            assertTrue(remove.isVisible());
            remove.doClick();
            assertFalse(remove.isVisible());
            assertTrue(add.isEnabled());
            button(buttons, "card-Wizard").doClick();
            add.doClick();
            button(buttons, "slot-0").doClick();
            remove.doClick();
            assertTrue(button(buttons, "slot-3").getText().contains("Wizard"));
            assertFalse(button(buttons, "slot-4").isEnabled());
            picker.setLoading(true);
            assertFalse(start.isEnabled());
            assertFalse(add.isEnabled());
            picker.setLoading(false);
            started.set(null);
            start.doClick();
            assertEquals(List.of("mage", "paladin", "bowman", "Wizard"),
                    started.get().battle.getPlayers().stream().map(hero -> hero.assetId)
                            .collect(java.util.stream.Collectors.toList()));
            for (int i = 0; i < 4; i++) {
                button(buttons, "slot-0").doClick();
                remove.doClick();
            }
            assertFalse(start.isEnabled());
        });
    }

    private static AbstractButton button(List<AbstractButton> buttons, String label) {
        return buttons.stream().filter(b -> label.equals(b.getName()) || label.equals(b.getText()))
                .findFirst().orElseThrow();
    }

    private static void collectButtons(Container parent, List<AbstractButton> buttons) {
        for (Component child : parent.getComponents()) {
            if (child instanceof AbstractButton) {
                buttons.add((AbstractButton) child);
            } else if (child instanceof Container) {
                collectButtons((Container) child, buttons);
            }
        }
    }
}
