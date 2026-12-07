package use_case.targeting;

import entity.Fighter;

import java.util.List;
import java.util.function.IntPredicate;

/** Ready-made target rules: living enemies, yourself, living allies, or what an item can affect. */
public final class TargetRules {
    private TargetRules() { }

    public static TargetRule livingEnemies() {
        return (actor, candidate) -> actor != null && candidate != null
                && actor.alive() && candidate.alive()
                && actor.player != candidate.player;
    }

    public static TargetRule self() {
        return (actor, candidate) -> actor != null && actor.alive()
                && actor == candidate;
    }

    public static TargetRule livingAllies() {
        return (actor, candidate) -> actor != null && candidate != null
                && actor.alive() && candidate.alive()
                && actor.player == candidate.player;
    }

    /**
     * Targets for an item, used by a living hero. The item says which positions on
     * its side it would affect (for example Revive only works on defeated heroes),
     * so defeated fighters can be valid here, unlike the combat rules.
     *
     * @param targetsEnemies whether the item is used on the enemy side
     * @param side           the fighters on that side, in display order
     * @param usableAt       whether the item works on the fighter at a position
     */
    public static TargetRule item(boolean targetsEnemies, List<Fighter> side,
                                  IntPredicate usableAt) {
        return (actor, candidate) -> actor != null && candidate != null
                && actor.alive() && actor.player
                && candidate.player != targetsEnemies
                && side.contains(candidate)
                && usableAt.test(side.indexOf(candidate));
    }
}
