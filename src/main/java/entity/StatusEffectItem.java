package entity;

import java.util.function.Supplier;

/**
 * Puts a status effect on an enemy. Each use gets a fresh effect from the
 * factory, so two enemies never share one effect's turn counter.
 */
public class StatusEffectItem implements Item {
    private final String name;
    private final String description;
    private final Supplier<StatusEffect> effectFactory;

    public StatusEffectItem(String name, String description, Supplier<StatusEffect> effectFactory) {
        this.name = name;
        this.description = description;
        this.effectFactory = effectFactory;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public TargetSide getTargetSide() {
        return TargetSide.ENEMY;
    }

    /** Can't be stacked: the enemy must not already have this effect. */
    @Override
    public ItemKind getKind() {
        return ItemKind.STATUS_EFFECT;
    }

    @Override
    public boolean canUse(ItemTarget target) {
        return target.alive() && !target.hasEffect(effectFactory.get().getName());
    }

    @Override
    public String use(ItemTarget target) {
        StatusEffect effect = effectFactory.get();
        target.addEffect(effect);
        return effect.getName() + " for " + effect.getTurnsLeft() + " turns";
    }
}
