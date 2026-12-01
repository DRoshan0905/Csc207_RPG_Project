package entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class SpeedTurnOrderPolicy implements TurnOrderPolicy {
    @Override
    public List<Fighter> order(List<Fighter> fighters) {
        Objects.requireNonNull(fighters);
        List<Fighter> result = new ArrayList<>(fighters);
        result.sort(Comparator.comparingInt((Fighter fighter) -> fighter.speed).reversed());
        return result;
    }
}
