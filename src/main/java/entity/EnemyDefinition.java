package entity;

/** Enemy templates shared by encounter generation and artwork lookup. */
public enum EnemyDefinition {
    SLIME("slime", "Slime", 145, 27, 21, 50),
    BAT("bat", "Bat", 120, 30, 18, 82),
    MUSHROOM("mushroom", "Mushroom", 160, 29, 24, 60);

    public final String id;
    public final String displayName;
    public final int hp;
    public final int attack;
    public final int defense;
    public final int speed;

    EnemyDefinition(String id, String displayName, int hp, int attack, int defense, int speed) {
        this.id = id;
        this.displayName = displayName;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
    }

    public Fighter createFighter() {
        return new Fighter(displayName, false, hp, attack, defense, speed, false, id);
    }
}
