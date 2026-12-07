package interface_adapter.battle_results;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** What the results screen shows: victory, defeat or escape, and the battle's stats. */
public class BattleResultsViewModel {
    /** Fired when new results are ready to show. */
    public static final String RESULTS = "results";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private String title = "";
    private String subtitle = "";
    private List<String> stats = List.of();
    private boolean victory;
    private String error = "";

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    /** Lines such as "Turns taken: 14". */
    public List<String> getStats() {
        return stats;
    }

    /** True if the party won, so the next wave can be started. */
    public boolean isVictory() {
        return victory;
    }

    public String getError() {
        return error;
    }

    public void setResults(String title, String subtitle, List<String> stats, boolean victory) {
        this.title = title;
        this.subtitle = subtitle;
        this.stats = List.copyOf(stats);
        this.victory = victory;
        this.error = "";
        support.firePropertyChange(RESULTS, null, this);
    }

    public void setError(String error) {
        this.error = error;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
