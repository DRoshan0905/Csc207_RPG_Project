package entity;

/** Something in the inventory that can be used on a hero or an enemy. */
public interface Item {
    String getName();

    String getDescription();

    /** Heroes by default; debuff items override this to target monsters. */
    default TargetSide getTargetSide() {
        return TargetSide.ALLY;
    }

    boolean canUse(ItemTarget target);

    /** What kind of item this is, such as healing or weaken. */
    ItemKind getKind();

    /** Applies the item and returns a short summary such as "+30 HP". */
    String use(ItemTarget target);
}
