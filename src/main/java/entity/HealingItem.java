package entity;

/** An item that restores HP to a living hero. */
public class HealingItem implements Item {
    private final String name;
    private final int amount;

    public HealingItem(String name, int amount) {
        this.name = name;
        this.amount = amount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Restores " + amount + " HP";
    }

    @Override
    public ItemKind getKind() {
        return ItemKind.HEALING;
    }

    @Override
    public boolean canUse(ItemTarget target) {
        return target.alive() && target.getHp() < target.getMaxHp();
    }

    @Override
    public String use(ItemTarget target) {
        int before = target.getHp();
        target.restoreHp(amount);
        return "+" + (target.getHp() - before) + " HP";
    }
}
