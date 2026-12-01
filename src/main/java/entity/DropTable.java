package entity;

import java.util.List;

/**
 * What an enemy can drop. One roll picks at most one item: each drop owns a
 * slice of [0, 1) as wide as its chance, and the rest of the range means no drop.
 */
public final class DropTable {
    public static final DropTable NONE = new DropTable(List.of());

    private final List<ItemDrop> drops;

    public DropTable(List<ItemDrop> drops) {
        double total = drops.stream().mapToDouble(ItemDrop::getChance).sum();
        if (total > 1 + 1e-9) {
            throw new IllegalArgumentException("Drop chances add up to more than 1.");
        }
        this.drops = List.copyOf(drops);
    }

    public List<ItemDrop> getDrops() {
        return drops;
    }

    /**
     * @param roll a number in [0, 1)
     * @return the dropped item, or null if nothing drops
     */
    public Item roll(double roll) {
        double upTo = 0;

        for (ItemDrop drop : drops) {
            upTo += drop.getChance();
            if (roll < upTo) {
                return drop.getItem();
            }
        }

        return null;
    }
}
