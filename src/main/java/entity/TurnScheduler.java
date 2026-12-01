package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TurnScheduler {
    private final List<Fighter> order;
    private int index;

    public TurnScheduler(List<Fighter> fighters, TurnOrderPolicy policy) {
        this.order = new ArrayList<>(Objects.requireNonNull(policy).order(
                Objects.requireNonNull(fighters)));
        if (order.size() != fighters.size() || order.contains(null)
                || !order.containsAll(fighters)) {
            throw new IllegalArgumentException("Turn policy must preserve all fighters");
        }
        skipDefeated();
    }

    public Fighter current() {
        if (order.isEmpty()) {
            return null;
        }
        skipDefeated();
        return order.get(index).alive() ? order.get(index) : null;
    }

    public void advance() {
        if (order.isEmpty()) {
            return;
        }
        index = (index + 1) % order.size();
        skipDefeated();
    }

    public List<Fighter> preview(int amount) {
        List<Fighter> result = new ArrayList<>();
        if (amount <= 0 || order.isEmpty() || current() == null) {
            return result;
        }
        int position = index;
        while (result.size() < amount) {
            Fighter fighter = order.get(position);
            if (fighter.alive()) {
                result.add(fighter);
            }
            position = (position + 1) % order.size();
        }
        return result;
    }

    private void skipDefeated() {
        for (int checked = 0; checked < order.size(); checked++) {
            if (order.get(index).alive()) {
                return;
            }
            index = (index + 1) % order.size();
        }
    }
}
