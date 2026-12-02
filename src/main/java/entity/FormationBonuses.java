package entity;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/** Immutable formation derived from the lineup, including knocked-out heroes. */
public final class FormationBonuses {
    public static final FormationBonuses NONE = new FormationBonuses(Map.of());

    private final Map<HeroDefinition, Integer> pairs;
    public final int attackPercent;
    public final int defensePercent;
    public final int speedPercent;
    public final int skillDamagePercent;

    private FormationBonuses(Map<HeroDefinition, Integer> pairs) {
        this.pairs = Map.copyOf(pairs);
        attackPercent = 10 * pairsOf(HeroDefinition.WARRIOR) + 5 * pairsOf(HeroDefinition.WIZARD);
        defensePercent = 10 * pairsOf(HeroDefinition.PALADIN);
        speedPercent = 10 * pairsOf(HeroDefinition.BOWMAN);
        skillDamagePercent = 10 * pairsOf(HeroDefinition.MAGE) + 5 * pairsOf(HeroDefinition.WIZARD);
    }

    /** Shared by battle initialization and callers previewing an unconfirmed lineup. */
    public static FormationBonuses forParty(Collection<HeroDefinition> party) {
        Map<HeroDefinition, Integer> counts = new EnumMap<>(HeroDefinition.class);
        for (HeroDefinition hero : party) {
            counts.merge(hero, 1, Integer::sum);
        }
        counts.replaceAll((hero, count) -> count / 2);
        return new FormationBonuses(counts);
    }

    /** Contribution of one active hero type to this formation's total. */
    public FormationBonuses contributionOf(HeroDefinition hero) {
        return new FormationBonuses(Map.of(hero, pairsOf(hero)));
    }

    public int pairsOf(HeroDefinition hero) {
        return pairs.getOrDefault(hero, 0);
    }

    static int increase(int value, int percent) {
        return (int) Math.min(Integer.MAX_VALUE, value + (long) value * percent / 100);
    }
}
