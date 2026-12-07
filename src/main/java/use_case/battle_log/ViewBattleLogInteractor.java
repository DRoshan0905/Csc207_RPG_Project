package use_case.battle_log;

import entity.Battle;

/** Returns a copy of the live battle log and whether the battle is over. */
public final class ViewBattleLogInteractor implements BattleLogInputBoundary {
    private final Battle battle;

    public ViewBattleLogInteractor(Battle battle) {
        this.battle = battle;
    }

    @Override
    public BattleLogOutputData execute() {
        return new BattleLogOutputData(battle.getLog(), battle.isEnded(), null);
    }
}
