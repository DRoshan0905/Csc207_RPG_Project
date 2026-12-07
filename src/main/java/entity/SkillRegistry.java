package entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Maps each hero to its skill damage, so a new skill is one register call. */
public final class SkillRegistry {
    private final Map<String, SkillDamagePolicy> policies = new HashMap<>();
    private final SkillDamagePolicy fallback = new HeroSkillDamage(25, 0);

    public SkillRegistry() {
        register("Warrior", new HeroSkillDamage(50, 0));
        register("Warrior 2", policies.get("Warrior"));
        register("Paladin", new HeroSkillDamage(25, 50));
        register("Mage", new HeroSkillDamage(65, 20));
        register("Bowman", new HeroSkillDamage(40, 35));
        register("Wizard", new HeroSkillDamage(80, 10));
    }

    public void register(String name, SkillDamagePolicy policy) {
        policies.put(Objects.requireNonNull(name), Objects.requireNonNull(policy));
    }

    public SkillDamagePolicy forFighter(Fighter fighter) {
        return policies.getOrDefault(fighter.name, fallback);
    }
}
