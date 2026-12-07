package interface_adapter.combat;

/** Holds the message shown in the battle dialogue box. */
public class BattleViewModel {

    private String message =
            "Loading characters and animations...";

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
