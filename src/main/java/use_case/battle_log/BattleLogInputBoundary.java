package use_case.battle_log;

/** Input boundary for reading the current battle log. */
public interface BattleLogInputBoundary {
    BattleLogOutputData execute();
}
