package use_case.targeting;

import entity.Fighter;

@FunctionalInterface
public interface TargetRule {
    boolean allows(Fighter actor, Fighter candidate);
}
