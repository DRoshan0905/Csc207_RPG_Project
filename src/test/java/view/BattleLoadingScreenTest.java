package view;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the loading screen artwork and stopping its progress animation. */
class BattleLoadingScreenTest {
    @Test
    void loadingShowsTheBundledArtworkAndStopsProgressWhenClosed() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BattleLoadingScreen screen = new BattleLoadingScreen();
            screen.setSize(640, 480);
            screen.showMessage("Loading saved battle...");

            JPanel card = (JPanel) screen.getComponent(0);
            BorderLayout layout = (BorderLayout) card.getLayout();
            JLabel message = (JLabel) layout.getLayoutComponent(BorderLayout.NORTH);
            JProgressBar progress = (JProgressBar) layout.getLayoutComponent(BorderLayout.CENTER);
            assertEquals("Loading saved battle...", message.getText());
            assertTrue(screen.isVisible());
            assertTrue(progress.isIndeterminate());

            BufferedImage image = new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            screen.paint(graphics);
            graphics.dispose();
            assertNotEquals(image.getRGB(20, 20), image.getRGB(20, 460));

            screen.hideScreen();
            assertFalse(screen.isVisible());
            assertFalse(progress.isIndeterminate());
        });
    }
}
