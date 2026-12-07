package view;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** A panel that paints the game's artwork behind menu screens. */
class BackdropPanel extends JPanel {
    private static final BufferedImage ARTWORK = loadArtwork();
    private final Color shade;

    BackdropPanel(LayoutManager layout, int dimming) {
        super(layout);
        setBackground(GameWindowStyle.BACKGROUND);
        shade = new Color(0, 0, 0, dimming);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (ARTWORK == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        double scale = Math.max((double) getWidth() / ARTWORK.getWidth(),
                (double) getHeight() / ARTWORK.getHeight());
        int width = (int) Math.ceil(ARTWORK.getWidth() * scale);
        int height = (int) Math.ceil(ARTWORK.getHeight() * scale);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(ARTWORK, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
        g.setColor(shade);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }

    private static BufferedImage loadArtwork() {
        try (InputStream stream = BackdropPanel.class.getResourceAsStream("/superpowers/menu-background.png")) {
            return stream == null ? null : ImageIO.read(stream);
        } catch (IOException exception) {
            return null;
        }
    }
}
