package interface_adapter.end_turn;

public class EndTurnViewModel {
    private String message = "";

    /** What happened between turns, one line per event, or "". */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
