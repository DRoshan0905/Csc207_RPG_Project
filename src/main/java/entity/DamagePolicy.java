package entity;

/** Strategy for how much damage one fighter deals to another. */
public interface DamagePolicy {
    int calculate(Fighter attacker, Fighter target);
}
