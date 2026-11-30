package entity;

/** The only things an item needs to know about a fighter. */
public interface ItemTarget {
    String getName();

    boolean alive();

    int getHp();

    int getMaxHp();

    /** Adds HP without exceeding the maximum. */
    void restoreHp(int amount);

    /** The stat's value right now, including any item reductions and boosts. */
    int getStat(Stat stat);

    /** The stat's value before any item reductions or boosts. */
    int getBaseStat(Stat stat);

    /** Lowers the stat by the given amount for the rest of the battle. */
    void lowerStat(Stat stat, int amount);

    /** How much items have raised the stat so far. */
    int getBoost(Stat stat);

    /** Raises the stat by the given amount for the rest of the battle. */
    void raiseStat(Stat stat, int amount);

    /** Starts a status effect such as poison. */
    void addEffect(StatusEffect effect);

    /** True if an effect with this name is active. */
    boolean hasEffect(String name);
}
