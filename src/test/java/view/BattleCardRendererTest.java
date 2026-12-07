package view;

import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BattleCardRendererTest {
    @Test
    void healthBarReflectsHealthAndBossColour() {
        BufferedImage image = new BufferedImage(120, 30, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        Fighter hero = new Fighter("Hero", true, 100, 20, 10, 50);
        hero.takeDamage(50);
        Fighter boss = new Fighter("Boss", false, 100, 20, 10, 50, true);
        try {
            BattleCardRenderer.hpBar(graphics, 0, 0, 100, 7, hero);
            BattleCardRenderer.hpBar(graphics, 0, 10, 100, 7, boss);
            assertEquals(new Color(69, 229, 154).getRGB(), image.getRGB(49, 3));
            assertEquals(new Color(7, 19, 27).getRGB(), image.getRGB(50, 3));
            assertEquals(new Color(255, 114, 100).getRGB(), image.getRGB(99, 13));
            assertEquals(50, hero.getHp());
        } finally {
            graphics.dispose();
        }
    }

    @Test
    void cardHighlightsActiveHeroAndMovesHealthBarWithRaisedPortrait() {
        BufferedImage image = new BufferedImage(450, 220, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        Fighter hero = new Fighter("Hero", true, 100, 20, 10, 50);
        try {
            BattleCardRenderer.drawCard(graphics, hero, new Rectangle(10, 10, 200, 148), null, false, false);
            BattleCardRenderer.drawCard(graphics, hero, new Rectangle(230, 10, 200, 196), null, true, true);
            assertEquals(new Color(79, 111, 130).getRGB(), image.getRGB(10, 30));
            assertEquals(new Color(105, 217, 242).getRGB(), image.getRGB(230, 30));
            assertEquals(new Color(69, 229, 154).getRGB(), image.getRGB(25, 88));
            assertEquals(new Color(69, 229, 154).getRGB(), image.getRGB(245, 136));
            assertEquals(100, hero.getHp());
        } finally {
            graphics.dispose();
        }
    }
}
