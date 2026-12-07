package view;

import rendering.BattleArt;

import java.awt.Point;

/** Pure visual calculations for combat movement and sprite playback. */
final class CombatAnimation {
    static final int MOVE_MS = 300;
    static final double ATTACK_SPEED = 1;

    enum Phase {
        IDLE, APPROACH, STRIKE, RETURN
    }

    private CombatAnimation() { }

    /** Returns a new position without modifying the supplied points. */
    static Point position(Point home, Point contact, Phase phase, long elapsed) {
        if (phase == Phase.IDLE) {
            return new Point(home);
        }
        if (phase == Phase.STRIKE) {
            return new Point(contact);
        }
        double progress = Math.min(1, elapsed / (double) MOVE_MS);
        progress = progress * progress * (3 - 2 * progress);
        if (phase == Phase.RETURN) {
            progress = 1 - progress;
        }
        return new Point((int) (home.x + (contact.x - home.x) * progress),
                (int) (home.y + (contact.y - home.y) * progress));
    }

    /** Chooses a sprite and playback settings; never changes a fighter or battle. */
    static Frame frame(BattleArt.Art art, boolean alive, Phase phase, boolean skill,
                       long idleElapsed, long phaseElapsed, long deathElapsed) {
        if (!alive) {
            if (art.dead != null) {
                return new Frame(art.dead, deathElapsed, false, art.mirror, 1f);
            }
            return new Frame(art.idle, idleElapsed, true, art.mirror,
                    Math.max(0, 1 - deathElapsed / 350f));
        }
        if (phase == Phase.STRIKE) {
            return new Frame(skill ? art.skill : art.attack,
                    (long) (phaseElapsed * ATTACK_SPEED), false, art.mirror, 1f);
        }
        if (phase == Phase.APPROACH || phase == Phase.RETURN) {
            return new Frame(art.move, phaseElapsed, true,
                    phase == Phase.RETURN ? !art.mirror : art.mirror, 1f);
        }
        return new Frame(art.idle, idleElapsed, true, art.mirror, 1f);
    }

    /** Immutable playback settings for a single paint operation. */
    static final class Frame {
        final BattleArt.Clip clip;
        final long elapsed;
        final boolean loop;
        final boolean mirror;
        final float alpha;

        private Frame(BattleArt.Clip clip, long elapsed, boolean loop, boolean mirror, float alpha) {
            this.clip = clip;
            this.elapsed = elapsed;
            this.loop = loop;
            this.mirror = mirror;
            this.alpha = alpha;
        }
    }
}
