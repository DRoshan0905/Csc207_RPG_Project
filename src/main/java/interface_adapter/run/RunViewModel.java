package interface_adapter.run;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Holds the run result message and notifies the view of escapes and refusals. */
public class RunViewModel {
    /** Fired after a run attempt; the new value is true if the party escaped. */
    public static final String RUN_ATTEMPTED = "runAttempted";
    /** Fired when running was not allowed; no turn is used. */
    public static final String RUN_REFUSED = "runRefused";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private String message = "";

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void fireRunAttempted(boolean escaped) {
        support.firePropertyChange(RUN_ATTEMPTED, null, escaped);
    }

    public void fireRunRefused() {
        support.firePropertyChange(RUN_REFUSED, null, message);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
