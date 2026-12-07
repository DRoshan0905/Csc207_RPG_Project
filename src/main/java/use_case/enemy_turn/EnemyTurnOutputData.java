package use_case.enemy_turn;

/** Which enemy attacks and which hero it targets. */
public class EnemyTurnOutputData {
    private final String attackerName;
    private final int targetIndex;

    public EnemyTurnOutputData(String attackerName, int targetIndex) {
        this.attackerName = attackerName;
        this.targetIndex = targetIndex;
    }

    /** The enemy that acts, or "" when no enemy can act. */
    public String getAttackerName() {
        return attackerName;
    }

    /** Position of the hero to attack in the party, or -1 when there is nothing to do. */
    public int getTargetIndex() {
        return targetIndex;
    }
}
