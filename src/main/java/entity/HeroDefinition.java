package entity;

/** Starting roster in display order. Asset IDs are also used in saved games. */
public enum HeroDefinition {
    WARRIOR("warrior", "Warrior", 160, 34, 24, 75),
    PALADIN("paladin", "Paladin", 180, 29, 32, 55),
    MAGE("mage", "Mage", 125, 40, 18, 70),
    BOWMAN("bowman", "Bowman", 135, 33, 20, 90),
    WIZARD("Wizard", "Wizard", 130, 38, 19, 65);

    public final String id;
    public final String displayName;
    public final int hp, attack, defense, speed;

    HeroDefinition(String id, String displayName, int hp, int attack, int defense, int speed) {
        this.id = id;
        this.displayName = displayName;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
    }

    public Fighter createFighter() {
        return new Fighter(displayName, true, hp, attack, defense, speed, false, id);
    }
}
