package view;

import org.junit.jupiter.api.Test;
import rendering.BattleArt;

import java.awt.Point;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class CombatAnimationPlaybackTest {
    @Test
    void approachAndReturnFollowOriginalEasing() {
        Point home = new Point(100, 200);
        Point contact = new Point(300, 100);
        assertEquals(home, CombatAnimation.position(home, contact, CombatAnimation.Phase.APPROACH, 0));
        assertEquals(new Point(131, 184), CombatAnimation.position(home, contact,
                CombatAnimation.Phase.APPROACH, 75));
        assertEquals(contact, CombatAnimation.position(home, contact, CombatAnimation.Phase.APPROACH, 300));
        assertEquals(contact, CombatAnimation.position(home, contact, CombatAnimation.Phase.STRIKE, 10));
        assertEquals(new Point(200, 150), CombatAnimation.position(home, contact,
                CombatAnimation.Phase.RETURN, 150));
        assertEquals(home, CombatAnimation.position(home, contact, CombatAnimation.Phase.RETURN, 500));
        assertEquals(new Point(100, 200), home);
        assertEquals(new Point(300, 100), contact);
    }

    @Test
    void attackAndSkillPlayOnceWhileMovementLoops() {
        BattleArt.Art art = art();
        CombatAnimation.Frame attack = CombatAnimation.frame(art, true,
                CombatAnimation.Phase.STRIKE, false, 100, 80, 0);
        CombatAnimation.Frame skill = CombatAnimation.frame(art, true,
                CombatAnimation.Phase.STRIKE, true, 100, 80, 0);
        assertSame(art.attack, attack.clip);
        assertSame(art.skill, skill.clip);
        assertEquals(80L, attack.elapsed);
        assertFalse(attack.loop);
        assertFalse(skill.loop);
        CombatAnimation.Frame returning = CombatAnimation.frame(art, true,
                CombatAnimation.Phase.RETURN, false, 100, 50, 0);
        assertSame(art.move, returning.clip);
        assertTrue(returning.loop);
        assertFalse(returning.mirror);
        CombatAnimation.Frame approaching = CombatAnimation.frame(art, true,
                CombatAnimation.Phase.APPROACH, false, 100, 50, 0);
        assertSame(art.move, approaching.clip);
        assertTrue(approaching.mirror);
    }

    @Test
    void defeatedFighterUsesDeathClipOrOriginalFade() {
        BattleArt.Art art = art();
        CombatAnimation.Frame dead = CombatAnimation.frame(art, false,
                CombatAnimation.Phase.STRIKE, true, 100, 80, 50);
        assertSame(art.dead, dead.clip);
        assertEquals(50L, dead.elapsed);
        assertFalse(dead.loop);
        art.dead = null;
        CombatAnimation.Frame fading = CombatAnimation.frame(art, false,
                CombatAnimation.Phase.IDLE, false, 100, 80, 175);
        assertSame(art.idle, fading.clip);
        assertEquals(0.5f, fading.alpha, 0.001f);
        assertEquals(100L, fading.elapsed);
        assertTrue(fading.loop);
        CombatAnimation.Frame idle = CombatAnimation.frame(art, true,
                CombatAnimation.Phase.IDLE, false, 100, 80, 0);
        assertSame(art.idle, idle.clip);
        assertEquals(1f, idle.alpha, 0.001f);
    }

    private static BattleArt.Art art() {
        BattleArt.Art art = new BattleArt.Art();
        art.idle = clip();
        art.move = clip();
        art.attack = clip();
        art.skill = clip();
        art.dead = clip();
        art.mirror = true;
        return art;
    }

    private static BattleArt.Clip clip() {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        return new BattleArt.Clip(new BufferedImage[]{image}, new int[]{100}, 2, 2);
    }
}
