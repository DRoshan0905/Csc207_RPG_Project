package view;

import entity.Fighter;
import entity.Stat;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Paints fighter cards and shared battle HUD elements without changing game state. */
final class BattleCardRenderer {
    private static final Color TEXT = new Color(239, 248, 255);
    private static final Color BUFFED = new Color(120, 230, 140);
    private static final Color ACCENT = new Color(105, 217, 242);
    private static final Color HP = new Color(69, 229, 154);
    private static final Color BOSS_HP = new Color(255, 114, 100);
    private static final Color PANEL = new Color(13, 36, 51, 185);

    private BattleCardRenderer() { }

    static void drawCard(Graphics2D g, Fighter fighter, Rectangle rectangle,
                         BufferedImage portrait, boolean highlighted, boolean magePair) {

        panel(g, rectangle, highlighted ? ACCENT : new Color(79, 111, 130));

        Font nameFont = new Font("Dialog", Font.BOLD, 12);
        int nameWidth = g.getFontMetrics(nameFont).stringWidth(fighter.name);
        int rise = rectangle.height - 148;
        double progress = (double) rise / HeroPortraitCue.HEIGHT_GAIN;
        int restingWidth = Math.max(1, Math.min(84, rectangle.width - nameWidth - 20));
        int raisedWidth = Math.min(120, rectangle.width - 16);
        int portraitWidth = restingWidth + (int) Math.round((raisedWidth - restingWidth) * progress);
        int portraitX = rectangle.x + 8 + (int) Math.round((rectangle.width - 16 - portraitWidth) * progress / 2);
        if (portrait != null) {
            double scale = Math.min((double) portraitWidth / portrait.getWidth(),
                    (60 + 32 * progress) / portrait.getHeight());
            int width = Math.max(1, (int) (portrait.getWidth() * scale));
            int height = Math.max(1, (int) (portrait.getHeight() * scale));
            g.drawImage(portrait, portraitX + (portraitWidth - width) / 2,
                    rectangle.y + 72 + (int) Math.round(28 * progress) - height, width, height, null);
        }

        int restingNameX = restingWidth + 13;
        int centeredNameX = (rectangle.width - nameWidth) / 2;
        text(g, fighter.name, rectangle.x + restingNameX + (int) Math.round((centeredNameX - restingNameX) * progress),
                rectangle.y + 43 + (int) Math.round(73 * progress), 12, TEXT);

        hpBar(
                g,
                rectangle.x + 9,
                rectangle.y + rise + 76,
                rectangle.width - 18,
                7,
                fighter
        );

        drawBuffStat(g, fighter.getHp() + " / " + fighter.getMaxHp() + " HP", fighter.hasFinishingBlowHpBonus() ? 1 : 0,
                rectangle.x + 9, rectangle.y + rise + 103, 12);
        int statX = drawStat(g, fighter, Stat.ATTACK, rectangle.x + 9, rectangle.y + rise + 122);
        drawStat(g, fighter, Stat.DEFENSE, statX + 8, rectangle.y + rise + 122);

        int speedEnd = drawBuffStat(g, "SPD " + fighter.speed, 0, rectangle.x + 9, rectangle.y + rise + 138, 10);
        if (magePair) {
            drawBuffStat(g, "Skill +10%", 1, speedEnd + 8, rectangle.y + rise + 138, 10);
        }
    }

    static void hpBar(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height,
            Fighter fighter) {

        g.setColor(
                new Color(
                        7,
                        19,
                        27
                )
        );

        g.fillRect(
                x,
                y,
                width,
                height
        );

        g.setColor(fighter.isBoss() ? BOSS_HP : HP);

        g.fillRect(
                x,
                y,

                (int) (
                        width
                                * fighter.getHp()
                                / (double)
                                fighter.getMaxHp()
                ),

                height
        );
    }

    static void panel(
            Graphics2D g,
            Rectangle rectangle,
            Color border) {

        g.setColor(PANEL);

        g.fillRect(
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height
        );

        g.setColor(border);

        g.setStroke(
                new BasicStroke(1.5f)
        );

        g.drawRect(
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height
        );
    }

    // Draws "ATK 34" (or "ATK 42↑" in green when buffed) and returns where it ended.
    private static int drawStat(Graphics2D g, Fighter fighter, Stat stat, int x, int y) {
        int arrows = fighter.isBuffed(stat) ? 1 : 0;
        if (fighter.hasFinishingBlowBonus(stat)) arrows++;
        if (stat == Stat.ATTACK && fighter.hasWarriorPair()) arrows++;
        return drawBuffStat(g, stat.label() + " " + fighter.getStat(stat), arrows, x, y, 10);
    }

    private static final Polygon BUFF_CHEVRON = new Polygon(
            new int[]{0, 5, 10, 10, 5, 0}, new int[]{4, 0, 4, 7, 3, 7}, 6);

    private static int drawBuffStat(Graphics2D g, String value, int arrows, int x, int y, int size) {
        text(g, value, x, y, size, arrows > 0 ? BUFFED : TEXT);
        int end = x + g.getFontMetrics().stringWidth(value);
        if (arrows == 0) return end;
        Graphics2D icon = (Graphics2D) g.create();
        icon.setColor(new Color(65, 211, 76));
        icon.translate(end + 3, y - 9 - (arrows - 1) * 3);
        for (int i = 0; i < arrows; i++) {
            icon.fill(BUFF_CHEVRON);
            icon.translate(0, 6);
        }
        icon.dispose();
        return end + 13;
    }
    static void text(
            Graphics2D g,
            String text,
            int x,
            int y,
            int size,
            Color color) {

        g.setFont(
                new Font(
                        "Dialog",
                        Font.BOLD,
                        size
                )
        );

        g.setColor(color);

        g.drawString(
                text,
                x,
                y
        );
    }

}
