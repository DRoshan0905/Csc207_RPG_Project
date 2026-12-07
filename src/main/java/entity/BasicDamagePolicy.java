package entity;

/** Normal attack damage: attack minus half the target's defense, reduced while the target guards. */
public final class BasicDamagePolicy implements DamagePolicy {

    private static final int GUARD_PERCENT = 20;

    @Override
    public int calculate(Fighter attacker, Fighter target) {
        int damage = Math.max(
                1,
                attacker.getAttack() - target.getDefense() / 2
        );

        if (target.guarding) {
            damage = Math.max(1, damage * GUARD_PERCENT / 100);
        }

        return damage;
    }
}
