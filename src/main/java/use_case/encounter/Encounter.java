package use_case.encounter;

import entity.Battle;

/** The chosen background travels with the fighters it was drawn for. */
public final class Encounter {
    public static final int ORDINARY_ENEMIES = 3;
    public static final int BACKGROUNDS = 24;

    public final Battle battle;
    public final int backgroundId;

    public Encounter(Battle battle, int backgroundId) {
        if (backgroundId < 1 || backgroundId > BACKGROUNDS) {
            throw new IllegalArgumentException("Unknown battle background: " + backgroundId);
        }
        this.battle = battle;
        this.backgroundId = backgroundId;
    }
}
