package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Tracks whose turn it is, skips defeated fighters and previews the coming turns. */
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

    List<Fighter> savedOrder() {
        return List.copyOf(order);
    }

    int savedIndex() {
        return index;
    }

    void restore(List<Fighter> savedOrder, int savedIndex) {
        order.clear();
        order.addAll(savedOrder);
        index = savedIndex;
    }

    /**
     * The living fighter whose turn it is. Reading this does not move the turn pointer,
     * so if the turn holder is defeated, {@link #advance()} moves to the very next fighter.
     */
    public Fighter current() {
        int position = firstLivingFrom(index);
        return position < 0 ? null : order.get(position);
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
        int position = firstLivingFrom(index);
        while (result.size() < amount) {
            Fighter fighter = order.get(position);
            if (fighter.alive()) {
                result.add(fighter);
            }
            position = (position + 1) % order.size();
        }
        return result;
    }

    private int firstLivingFrom(int start) {
        for (int checked = 0; checked < order.size(); checked++) {
            int position = (start + checked) % order.size();
            if (order.get(position).alive()) {
                return position;
            }
        }
        return -1;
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
