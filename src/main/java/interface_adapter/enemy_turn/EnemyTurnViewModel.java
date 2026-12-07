package interface_adapter.enemy_turn;

/** Holds which hero the enemy attacks, so the view can animate it. */
public class EnemyTurnViewModel {
    private int targetIndex = -1;

    /** Position of the hero the enemy attacks, or -1 if it does nothing. */
    public int getTargetIndex() {
        return targetIndex;
    }

    public void setTargetIndex(int targetIndex) {
        this.targetIndex = targetIndex;
    }
}
