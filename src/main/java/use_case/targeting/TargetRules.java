package use_case.targeting;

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
}
