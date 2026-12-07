package interface_adapter.status_effects;

/** Holds the status effect message for the battle screen. */
public class StatusEffectsViewModel {
    private String message = "";

    /** What status effects did this turn, or "". */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
