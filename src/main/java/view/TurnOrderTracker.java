package view;

import rendering.BattleArt;
import entity.Fighter;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

/** Draws the upcoming turns without controlling or calculating their order. */
public final class TurnOrderTracker {
    private static final Color HERO = new Color(105, 217, 242);
    private static final Color ENEMY = new Color(255, 126, 139);
    private static final Color TEXT = new Color(239, 248, 255);
    private static final Color BACKGROUND = new Color(13, 36, 51, 210);
    private static final int LEFT = 24;
    private static final int TOP = 68;
    private static final int GAP = 6;
    private static final int HEIGHT = 75;

    /** Pure layout calculation, also used by the unit tests. */
    public static Rectangle bounds(int index, int count, int availableWidth) {
        if (count < 1 || index < 0 || index >= count) {
            throw new IllegalArgumentException("Invalid turn-card index or count");
        }
        int width = Math.max(1, Math.min(145,
                (availableWidth - LEFT * 2 - GAP * (count - 1)) / count));
        return new Rectangle(LEFT + index * (width + GAP), TOP, width, HEIGHT);
    }

    public void draw(Graphics2D graphics, List<Fighter> upcoming,
                     Map<Fighter, BattleArt.Art> artByFighter,
                     int availableWidth, long elapsedMillis) {
        if (upcoming.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            label(g, "TURN ORDER", LEFT, 58, 12, TEXT);
            for (int i = 0; i < upcoming.size(); i++) {
                Fighter fighter = upcoming.get(i);
                Rectangle box = bounds(i, upcoming.size(), availableWidth);
                Color accent = fighter.player ? HERO : ENEMY;
                g.setColor(BACKGROUND);
                g.fillRoundRect(box.x, box.y, box.width, box.height, 9, 9);
                g.setColor(accent);
                g.setStroke(new BasicStroke(i == 0 ? 3f : 1.5f));
                g.drawRoundRect(box.x, box.y, box.width, box.height, 9, 9);

                BattleArt.Art art = artByFighter.get(fighter);
                if (art != null && art.idle != null && box.width >= 65) {
                    art.idle.draw(g, box.x + 25, box.y + 47,
                            34.0 / art.idle.bodyHeight, art.mirror,
                            elapsedMillis, true);
                }
                int textX = box.width >= 65 ? box.x + 53 : box.x + 6;
                label(g, i == 0 ? "NOW" : "+" + i,
                        textX, box.y + 22, 13, accent);
                if (box.width >= 85) {
                    label(g, "SPD " + fighter.speed,
                            textX, box.y + 41, 11, TEXT);
                }
                String name = fighter.name;
                if (name.length() > Math.max(1, box.width / 8)) {
                    name = name.substring(0, Math.max(1, box.width / 8 - 1)) + "…";
                }
                label(g, name, box.x + 8, box.y + 65, 12, TEXT);
            }
        } finally {
            g.dispose();
        }
    }

    private static void label(Graphics2D g, String text, int x, int y,
                              int size, Color color) {
        g.setFont(new Font("Dialog", Font.BOLD, size));
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
