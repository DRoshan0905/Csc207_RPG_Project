package entity;

/** An item that brings a defeated hero back with part of their HP. */
public class ReviveItem implements Item {
    private final String name;

    public ReviveItem(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return "Revives at half HP";
    }

    @Override
    public ItemKind getKind() {
        return ItemKind.REVIVE;
    }

    @Override
    public boolean canUse(ItemTarget target) {
        return !target.alive();
    }

    @Override
    public String use(ItemTarget target) {
        int before = target.getHp();
        target.restoreHp(target.getMaxHp() / 2);
        return "+" + (target.getHp() - before) + " HP";
    }
}
