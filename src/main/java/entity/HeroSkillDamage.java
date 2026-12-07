package entity;

/** A hero skill's damage: a bonus over a basic attack plus some armor piercing. */
public final class HeroSkillDamage implements SkillDamagePolicy {
    private final int bonusPercent;
    private final int defensePiercingPercent;

    public HeroSkillDamage(int bonusPercent, int defensePiercingPercent) {
        if (bonusPercent < 0 || defensePiercingPercent < 0 || defensePiercingPercent > 100) {
            throw new IllegalArgumentException("Invalid skill modifiers");
        }
        this.bonusPercent = bonusPercent;
        this.defensePiercingPercent = defensePiercingPercent;
    }

    @Override
    public int calculate(Fighter attacker, Fighter target) {
        int defense = target.getDefense() * (100 - defensePiercingPercent) / 100;
        int base = Math.max(1, attacker.getAttack() - defense / 2);
        int damage = Math.max(1, base * (100 + bonusPercent) / 100);
        return target.guarding ? Math.max(1, damage / 5) : damage;
    }
}
