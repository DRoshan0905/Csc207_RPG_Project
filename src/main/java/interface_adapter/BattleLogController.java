package interface_adapter;

import use_case.battle_log.BattleLogInputBoundary;

/** Reads the live battle log or the saved one for the log window. */
public final class BattleLogController {
    private final BattleLogInputBoundary interactor;

    public BattleLogController(BattleLogInputBoundary interactor) {
        this.interactor = interactor;
    }

    public BattleLogViewData read() {
        return new BattleLogViewData(interactor.execute());
    }
}
