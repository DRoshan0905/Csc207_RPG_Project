package use_case.party_management;

/** Read-only display data for a selectable hero. */
public final class HeroRosterData {
    /** Case-sensitive asset and selection ID. */
    private final String id;
    /** Name shown on the card. */
    private final String name;
    /** Starting health. */
    private final int hp;
    /** Starting attack. */
    private final int attack;
    /** Starting defense. */
    private final int defense;
    /** Starting speed. */
    private final int speed;

    HeroRosterData(final String heroId, final String displayName,
                   final int health, final int baseAttack,
                   final int baseDefense, final int baseSpeed) {
        id = heroId;
        name = displayName;
        hp = health;
        attack = baseAttack;
        defense = baseDefense;
        speed = baseSpeed;
    }

    /** @return the selection ID */
    public String getId() {
        return id;
    }

    /** @return the display name */
    public String getName() {
        return name;
    }

    /** @return the starting hp */
    public int getHp() {
        return hp;
    }

    /** @return the starting attack */
    public int getAttack() {
        return attack;
    }

    /** @return the starting defense */
    public int getDefense() {
        return defense;
    }

    /** @return the starting speed */
    public int getSpeed() {
        return speed;
    }
}
