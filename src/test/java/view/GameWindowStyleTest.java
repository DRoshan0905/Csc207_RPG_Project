package view;

import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class GameWindowStyleTest {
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
