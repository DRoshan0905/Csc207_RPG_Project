package entity;

import java.util.List;

public interface TurnOrderPolicy {
    List<Fighter> order(List<Fighter> fighters);
}
