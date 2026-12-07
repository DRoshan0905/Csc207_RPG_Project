package use_case.use_item;

/** Who used which item on whom, its effect, and what kind of item it was. */
public class UseItemOutputData {
    private final String userName;
    private final String itemName;
    private final String targetName;
    private final String effect;
    private final boolean enemyTarget;
    private final int targetIndex;
    private final String itemKind;

    public UseItemOutputData(String userName, String itemName,
                             String targetName, String effect,
                             boolean enemyTarget, int targetIndex,
                             String itemKind) {
        this.userName = userName;
        this.itemName = itemName;
        this.targetName = targetName;
        this.effect = effect;
        this.enemyTarget = enemyTarget;
        this.targetIndex = targetIndex;
        this.itemKind = itemKind;
    }

    public String getUserName() {
        return userName;
    }

    public String getItemName() {
        return itemName;
    }

    public String getTargetName() {
        return targetName;
    }

    /** What changed, such as "+30 HP" or "ATK 40 \u2192 30". */
    public String getEffect() {
        return effect;
    }

    public boolean isEnemyTarget() {
        return enemyTarget;
    }

    public int getTargetIndex() {
        return targetIndex;
    }

    /** The item's kind, such as "HEALING" or "WEAKEN", for picking an effect to show. */
    public String getItemKind() {
        return itemKind;
    }

    public String getMessage() {
        return userName + " uses " + itemName + " on " + targetName + " (" + effect + ").";
    }
}
