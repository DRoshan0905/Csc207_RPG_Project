package entity;

/** One possible drop: an item and the chance (0 to 1) of getting it. */
public final class ItemDrop {
    private final Item item;
    private final double chance;

    public ItemDrop(Item item, double chance) {
        if (chance < 0 || chance > 1) {
            throw new IllegalArgumentException("Chance must be between 0 and 1.");
        }
        this.item = item;
        this.chance = chance;
    }

    public Item getItem() {
        return item;
    }

    public double getChance() {
        return chance;
    }
}
