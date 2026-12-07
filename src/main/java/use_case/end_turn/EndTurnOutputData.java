package use_case.end_turn;

import java.util.List;

/** The messages from each end-of-turn step, in order. */
public class EndTurnOutputData {
    private final List<String> messages;

    public EndTurnOutputData(List<String> messages) {
        this.messages = List.copyOf(messages);
    }

    /** What happened between turns, in order, such as drops and poison damage. */
    public List<String> getMessages() {
        return messages;
    }
}
