package entity;

import java.util.Optional;

/** Starting roster in display order. Asset IDs are also used in saved games. */
public enum HeroDefinition {
    WARRIOR("warrior", "Warrior", 160, 34, 24, 75),
    PALADIN("paladin", "Paladin", 180, 29, 32, 55),
    MAGE("mage", "Mage", 125, 40, 18, 70),
    BOWMAN("bowman", "Bowman", 135, 33, 20, 90),
    WIZARD("Wizard", "Wizard", 130, 38, 19, 65),
    WARRIOR_TWO("warrior2", "Warrior 2", 160, 34, 24, 75);

    public final String id;
    public final String displayName;
    public final int hp;
    public final int attack;
    public final int defense;
    public final int speed;

    HeroDefinition(String id, String displayName, int hp, int attack, int defense, int speed) {
        this.id = id;
        this.displayName = displayName;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
    }

    /**
     * Finds a roster entry by its case-sensitive selection ID.
     * @param selectedId ID supplied by the caller
     * @return the matching definition, or empty for an unknown or null ID
     */
    public static Optional<HeroDefinition> findById(final String selectedId) {
        for (HeroDefinition hero : values()) {
            if (hero.id.equals(selectedId)) {
                return Optional.of(hero);
            }
        }
        return Optional.empty();
    }

    public enum PairType { WARRIOR, MAGE, NONE }

    public static boolean hasPair(java.util.Set<HeroDefinition> roster, PairType type) {
        return type != PairType.NONE && roster.stream().filter(hero -> hero.pairType() == type).count() >= 2;
    }

    public PairType pairType() {
        switch (this) {
            case WARRIOR:
            case WARRIOR_TWO: return PairType.WARRIOR;
            case MAGE:
            case WIZARD: return PairType.MAGE;
            default: return PairType.NONE;
        }
    }

    public Fighter createFighter() {
        return new Fighter(displayName, true, hp, attack, defense, speed, false, id);
    }
}
