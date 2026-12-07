package entity;

import java.util.List;

/** Strategy that decides the order fighters take their turns in. */
public interface TurnOrderPolicy {
    List<Fighter> order(List<Fighter> fighters);
}
