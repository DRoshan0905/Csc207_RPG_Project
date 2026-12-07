package use_case.battle_log;

import java.util.List;

/** The battle log's entries, whether the battle ended, and when it was saved. */
public final class BattleLogOutputData {
    public final List<String> entries;
    public final boolean battleEnded;
    public final String savedAt;

    public BattleLogOutputData(List<String> entries, boolean battleEnded, String savedAt) {
        this.entries = List.copyOf(entries);
        this.battleEnded = battleEnded;
        this.savedAt = savedAt;
    }
}
