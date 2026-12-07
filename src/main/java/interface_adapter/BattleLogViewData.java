package interface_adapter;

import use_case.battle_log.BattleLogOutputData;

import java.util.List;

/** Battle log entries ready to show, with a 'Saved ...' subtitle for saved logs. */
public final class BattleLogViewData {
    public final List<String> entries;
    public final boolean battleEnded;
    public final String subtitle;

    BattleLogViewData(BattleLogOutputData log) {
        entries = log.entries;
        battleEnded = log.battleEnded;
        subtitle = log.savedAt == null ? null : "Saved " + log.savedAt;
    }
}
