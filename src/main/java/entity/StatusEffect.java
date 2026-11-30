package entity;

/**
 * An effect that lasts a number of turns, such as poison. Battle never needs
 * to know about specific effects: each one decides what happens when the
 * affected fighter's turn starts.
 */
public interface StatusEffect {
    /** Display name, such as "Poison". */
    String getName();

    int getTurnsLeft();

    /** Applies the effect at the start of the fighter's turn, uses up a turn, and describes what happened. */
    String onTurnStart(Fighter fighter);

    default boolean isExpired() {
        return getTurnsLeft() <= 0;
    }
}
