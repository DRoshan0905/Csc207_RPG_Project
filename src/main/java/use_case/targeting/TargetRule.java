package use_case.targeting;

import entity.Fighter;

/** Decides whether an acting fighter may target a given fighter. */
@FunctionalInterface
public interface TargetRule {
    boolean allows(Fighter actor, Fighter candidate);
}
