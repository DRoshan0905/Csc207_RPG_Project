package view;

import entity.HeroDefinition;
import interface_adapter.party.PartyController;
import interface_adapter.party.PartyPresenter;
import interface_adapter.party.PartyViewModel;
import org.junit.jupiter.api.Test;
import use_case.party_management.PartyInteractor;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartyPickerTest {
    @Test void selectsOnTheEventThreadAndRetainsChoicesAfterLoading() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<HeroDefinition> started = new ArrayList<>();
            PartyViewModel model = new PartyViewModel();
            PartyPicker picker = new PartyPicker(new PartyController(new PartyInteractor(
                    new PartyPresenter(model, started::addAll))), model, () -> {});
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
            for (int i = 0; i < 5; i++) add.doClick();
            assertFalse(add.isEnabled());
            assertTrue(start.isEnabled());
            start.doClick();
            assertEquals(java.util.Collections.nCopies(5, HeroDefinition.WARRIOR), started);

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
            started.clear();
            start.doClick();
            assertEquals(List.of(HeroDefinition.WARRIOR, HeroDefinition.WARRIOR,
                    HeroDefinition.WARRIOR, HeroDefinition.WIZARD), started);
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
