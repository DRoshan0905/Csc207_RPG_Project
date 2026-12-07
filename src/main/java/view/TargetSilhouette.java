package view;

import rendering.BattleArt;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.IdentityHashMap;
import java.util.Map;

/** Draws a white sprite-shaped rim behind the selected fighter. */
public final class TargetSilhouette {
    private final Map<BufferedImage, BufferedImage> masks = new IdentityHashMap<>();

    public void draw(Graphics2D graphics, BattleArt.Clip clip, Point foot,
                     double scale, boolean mirror, long time, boolean loop) {
        if (clip == null || scale <= 0) return;
        BufferedImage original = clip.frame(time, loop);
        BufferedImage mask = masks.computeIfAbsent(original, TargetSilhouette::mask);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(foot.x, foot.y);
        g.scale(mirror ? -scale : scale, scale);
        int x = (int) -clip.anchorX;
        int y = (int) -clip.anchorY;
        int radius = Math.max(1, (int) Math.ceil(3 / scale));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) g.drawImage(mask, x + dx * radius, y + dy * radius, null);
            }
        }
        g.dispose();
    }

    private static BufferedImage mask(BufferedImage source) {
        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int alpha = source.getRGB(x, y) >>> 24;
                result.setRGB(x, y, (alpha << 24) | 0x00FFFFFF);
            }
        }
        return result;
    }
}
