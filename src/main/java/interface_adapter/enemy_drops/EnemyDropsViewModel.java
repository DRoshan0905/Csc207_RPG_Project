package interface_adapter.enemy_drops;

/** Holds the item-drop message for the battle screen. */
public class EnemyDropsViewModel {
    private String message = "";

    /** Lines such as "Slime dropped a Potion!", or "" if nothing dropped. */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
