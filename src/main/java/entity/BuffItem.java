package entity;

/**
 * Raises one of a hero's stats for the rest of the battle.
 * Uses stack, but the total raise is capped at half of the stat's base value.
 */
public class BuffItem implements Item {
    /** Largest total raise allowed, as a percentage of the base stat. */
    private static final int MAX_BOOST_PERCENT = 50;

    private final String name;
    private final Stat stat;
    private final int percent;

    public BuffItem(String name, Stat stat, int percent) {
        this.name = name;
        this.stat = stat;
        this.percent = percent;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return stat.label() + " +" + percent + "%";
    }

    // Uses the default target side: heroes.

    @Override
    public ItemKind getKind() {
        return ItemKind.BUFF;
    }

    @Override
    public boolean canUse(ItemTarget target) {
        return target.alive() && target.getBoost(stat) < cap(target);
    }

    @Override
    public String use(ItemTarget target) {
        int before = target.getStat(stat);
        int amount = Math.max(1, target.getBaseStat(stat) * percent / 100);
        int room = cap(target) - target.getBoost(stat);
        int raise = Math.min(amount, room);

        target.raiseStat(stat, raise);

        return stat.label() + " " + before + " → " + target.getStat(stat);
    }

    private int cap(ItemTarget target) {
        return target.getBaseStat(stat) * MAX_BOOST_PERCENT / 100;
    }
}
