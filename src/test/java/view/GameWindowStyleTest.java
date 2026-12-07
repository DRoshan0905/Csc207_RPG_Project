package view;

import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/** Tests button focus styling and translucent dialog painting. */
class GameWindowStyleTest {
    @Test
    void focusMarksTheButtonEdgeAndLeavesTheLabelAlone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JButton button = new JButton("New Game") {
                @Override
                public boolean hasFocus() {
                    return true;
                }
            };
            button.setUI(GameWindowStyle.button("New Game", false).getUI());
            button.setSize(144, 36);
            BufferedImage focused = paintButton(button);
            button.setFocusPainted(false);
            BufferedImage plain = paintButton(button);
            for (int y = 0; y < 32; y++) {
                assertArrayEquals(plain.getRGB(0, y, 144, 1, null, 0, 144),
                        focused.getRGB(0, y, 144, 1, null, 0, 144));
            }
            assertEquals(GameWindowStyle.ACCENT.getRGB(), focused.getRGB(72, 32));
            assertNotEquals(plain.getRGB(72, 32), focused.getRGB(72, 32));
        });
    }

    private static BufferedImage paintButton(JButton button) {
        BufferedImage image = new BufferedImage(button.getWidth(), button.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        button.paint(graphics);
        graphics.dispose();
        return image;
    }

    @Test
    void dialogSurfacesLetTheGameShowThroughButKeepConfirmationsStronger() {
        int history = surfaceAlpha(GameWindowStyle.dialogSurface(true, false));
        int confirmation = surfaceAlpha(GameWindowStyle.dialogSurface(true, true));

        assertTrue(history > 0);
        assertTrue(confirmation > history);
        assertTrue(confirmation < 255);
    }

    @Test
    void canPaintAnOpaqueDialogWithoutWindowTranslucency() {
        assertEquals(255, surfaceAlpha(GameWindowStyle.dialogSurface(false, false)));
        assertEquals(255, surfaceAlpha(GameWindowStyle.dialogSurface(false, true)));
    }

    private int surfaceAlpha(JPanel panel) {
        panel.setSize(100, 60);
        BufferedImage image = new BufferedImage(100, 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        return image.getRGB(50, 30) >>> 24;
    }
}
