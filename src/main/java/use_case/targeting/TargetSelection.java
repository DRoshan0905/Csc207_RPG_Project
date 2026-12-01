package use_case.targeting;

import entity.Fighter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** UI-independent selection session; candidate order is supplied by its caller. */
public final class TargetSelection {
    private final Fighter actor;
    private final List<Fighter> candidates;
    private final TargetRule rule;
    private Fighter selected;

    public TargetSelection(Fighter actor, List<Fighter> candidates, TargetRule rule) {
        this.actor = Objects.requireNonNull(actor);
        this.candidates = new ArrayList<>(Objects.requireNonNull(candidates));
        this.rule = Objects.requireNonNull(rule);
        selected = firstEligible();
    }

    public Fighter selected() {
        if (selected != null && rule.allows(actor, selected)) {
            return selected;
        }
        selected = firstEligible();
        return selected;
    }

    public boolean choose(Fighter fighter) {
        if (candidates.contains(fighter) && rule.allows(actor, fighter)) {
            selected = fighter;
            return true;
        }
        return false;
    }

    public Fighter move(int direction) {
        List<Fighter> eligible = eligible();
        if (eligible.isEmpty()) {
            selected = null;
            return null;
        }
        int index = eligible.indexOf(selected());
        if (index < 0) index = 0;
        else index = Math.floorMod(index + Integer.signum(direction), eligible.size());
        selected = eligible.get(index);
        return selected;
    }

    public List<Fighter> eligible() {
        List<Fighter> result = new ArrayList<>();
        for (Fighter candidate : candidates) {
            if (rule.allows(actor, candidate)) result.add(candidate);
        }
        return result;
    }

    private Fighter firstEligible() {
        for (Fighter candidate : candidates) {
            if (rule.allows(actor, candidate)) return candidate;
        }
        return null;
    }
}
