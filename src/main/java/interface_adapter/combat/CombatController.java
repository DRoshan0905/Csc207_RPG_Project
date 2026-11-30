package interface_adapter.combat;

import entity.Fighter;
import use_case.Combat;

/** Passes the player's chosen combat action to the use case. */
public class CombatController {

    private final Combat.InputBoundary inputBoundary;

    public CombatController(Combat.InputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    public void execute(Combat.Action action, Fighter target) {
        inputBoundary.execute(action, target);
    }
}
