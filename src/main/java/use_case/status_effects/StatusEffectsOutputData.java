package use_case.status_effects;

import java.util.List;

public class StatusEffectsOutputData {
    private final List<String> messages;

    public StatusEffectsOutputData(List<String> messages) {
        this.messages = List.copyOf(messages);
    }

    /** What the effects did, such as "Slime takes 4 poison damage." */
    public List<String> getMessages() {
        return messages;
    }
}
