package interface_adapter.next_turn;

public class NextTurnViewModel {
    private boolean battleEnded;
    private String currentFighterName = "";

    public boolean isBattleEnded() {
        return battleEnded;
    }

    public void setBattleEnded(boolean battleEnded) {
        this.battleEnded = battleEnded;
    }

    /** Whose turn it is, or "" when the battle has ended. */
    public String getCurrentFighterName() {
        return currentFighterName;
    }

    public void setCurrentFighterName(String currentFighterName) {
        this.currentFighterName = currentFighterName;
    }
}
