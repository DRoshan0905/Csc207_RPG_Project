package view;

import entity.Fighter;

/** Raises the active card and holds it until control passes to another fighter. */
final class HeroPortraitCue {
    static final long DURATION_NANOS = 200_000_000L;
    static final int HEIGHT_GAIN = 48;
    private Fighter active;
    private long startedAt;

    void start(Fighter fighter, long now) {
        active = fighter != null && fighter.player ? fighter : null;
        startedAt = now;
    }

    int lift(Fighter portrait, boolean ended, long now) {
        long elapsed = now - startedAt;
        if (ended || portrait != active || elapsed <= 0) {
            return 0;
        }
        if (elapsed >= DURATION_NANOS) return HEIGHT_GAIN;
        double progress = (double) elapsed / DURATION_NANOS;
        return (int) Math.round(HEIGHT_GAIN * (1 - Math.pow(1 - progress, 3)));
    }
}
