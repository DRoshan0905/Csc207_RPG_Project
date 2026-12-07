package view;

import org.junit.jupiter.api.Test;

import java.awt.Rectangle;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that action button icons scale, stay centered and fit the button. */
class ActionIconTest {
    private static final Rectangle BUTTON = new Rectangle(100, 50, 160, 36);

    @Test
    void smallPixelArtIsScaledUpToTheIconSize() {
        Rectangle icon = BattleView.iconBox(BUTTON, 11, 11);

        assertEquals(BattleView.ACTION_ICON_SIZE, icon.width);
        assertEquals(BattleView.ACTION_ICON_SIZE, icon.height);
    }

    @Test
    void wideIconsKeepTheirShapeAndAreCentred() {
        // A wide icon, 9 x 5.
        Rectangle icon = BattleView.iconBox(BUTTON, 9, 5);

        assertEquals(BattleView.ACTION_ICON_SIZE, icon.width);
        assertEquals(13, icon.height);
        assertEquals(BUTTON.y + (BUTTON.height - icon.height) / 2, icon.y);
        assertEquals(BUTTON.x + 8, icon.x);
    }

    @Test
    void iconStaysInsideTheButton() {
        Rectangle icon = BattleView.iconBox(BUTTON, 200, 50);

        assertTrue(BUTTON.contains(icon));
    }
}
