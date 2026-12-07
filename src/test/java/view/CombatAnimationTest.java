package view;

import rendering.BattleArt;
import data_access.GameAssets;
import entity.Fighter;
import org.junit.jupiter.api.Test;
import use_case.Combat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/** Tests which animation each combat action and fighter uses. */
class CombatAnimationTest {

    private static BattleArt.Clip clip(int color) {
        BufferedImage image = new BufferedImage(12, 12, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(0, 0, 12, 12);
        graphics.dispose();
        return new BattleArt.Clip(new BufferedImage[]{image}, new int[]{100}, 6, 6);
    }

    @Test
    void attackAnimationDependsOnFighterTeam() {
        GameAssets assets = new GameAssets();
        assets.heroAttackEffect = clip(0xFFFF0000);
        assets.enemyAttackEffect = clip(0xFF0000FF);
        AnimationProvider provider = new AssetAnimationProvider(assets.visuals());

        assertSame(assets.heroAttackEffect,
                provider.effect(Combat.AnimationType.ATTACK,
                        new Fighter("Warrior", true, 100, 20, 10, 50)));
        assertSame(assets.enemyAttackEffect,
                provider.effect(Combat.AnimationType.ATTACK,
                        new Fighter("Slime", false, 100, 20, 10, 50)));
    }

    @Test
    void defendAnimationUsesShieldEffect() {
        GameAssets assets = new GameAssets();
        assets.defendEffect = clip(0xFF00FF00);
        AnimationProvider provider = new AssetAnimationProvider(assets.visuals());

        assertSame(assets.defendEffect,
                provider.effect(Combat.AnimationType.DEFEND,
                        new Fighter("Paladin", true, 100, 20, 10, 50)));
    }

    @Test
    void skillIconsFollowCurrentHeroRatherThanOneGlobalEffect() {
        GameAssets assets = new GameAssets();
        Fighter warrior = new Fighter("Warrior", true, 100, 20, 10, 50);
        Fighter paladin = new Fighter("Paladin", true, 100, 20, 10, 50);
        BattleArt.Art warriorArt = new BattleArt.Art();
        BattleArt.Art paladinArt = new BattleArt.Art();
        warriorArt.skillEffect = clip(0xFFFF0000);
        paladinArt.skillEffect = clip(0xFF00FFFF);
        assets.art.put(warrior, warriorArt);
        assets.art.put(paladin, paladinArt);

        AnimationProvider provider = new AssetAnimationProvider(assets.visuals());
        BattleArt.Clip warriorIcon = provider.effect(Combat.AnimationType.SKILL, warrior);
        BattleArt.Clip paladinIcon = provider.effect(Combat.AnimationType.SKILL, paladin);

        assertSame(warriorArt.skillEffect, warriorIcon);
        assertSame(paladinArt.skillEffect, paladinIcon);
        assertNotSame(warriorIcon.frames[0], paladinIcon.frames[0]);
    }

    @Test
    void animationFramesCanBeRenderedAsButtonIcons() {
        BattleArt.Clip effect = clip(0xFFFF00FF);
        BufferedImage canvas = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();
        graphics.drawImage(effect.frame(0, false), 8, 8, 25, 25, null);
        graphics.dispose();

        assertEquals(0xFFFF00FF, canvas.getRGB(15, 15));
    }

    @Test
    void missingAnimationIsHandledSafely() {
        AnimationProvider provider = new AssetAnimationProvider(new GameAssets().visuals());
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        assertNull(provider.effect(null, hero));
        assertNull(provider.effect(Combat.AnimationType.SKILL, null));
        assertNull(provider.effect(Combat.AnimationType.SKILL, hero));
    }
}
