package view;

import data_access.GameAssets;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TargetSilhouetteTest {
    @Test void rendersWhiteSpriteShapedRimWithoutDrawingSolidRectangle() {
        BufferedImage frame = new BufferedImage(12, 12, BufferedImage.TYPE_INT_ARGB);
        frame.setRGB(6, 6, 0xFF223344);
        GameAssets.Clip clip = new GameAssets.Clip(new BufferedImage[]{frame},
                new int[]{100}, 6, 6);
        BufferedImage canvas = new BufferedImage(60, 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        new TargetSilhouette().draw(g, clip, new Point(30, 30), 1, false, 0, true);
        g.dispose();
        assertEquals(0xFFFFFFFF, canvas.getRGB(33, 30));
        assertEquals(0, canvas.getRGB(10, 10));
    }
}
