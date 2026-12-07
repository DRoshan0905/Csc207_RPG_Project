package use_case.next_turn;

/** Whether the battle ended and who acts next. */
public class NextTurnOutputData {
    private final boolean battleEnded;
    private final String nextFighterName;

    public NextTurnOutputData(boolean battleEnded, String nextFighterName) {
        this.battleEnded = battleEnded;
        this.nextFighterName = nextFighterName;
    }

    /** True once the battle is over, so nobody takes another turn. */
    public boolean isBattleEnded() {
        return battleEnded;
    }

    /** Whose turn it is now, or "" when the battle has ended. */
    public String getNextFighterName() {
        return nextFighterName;
    }
}
