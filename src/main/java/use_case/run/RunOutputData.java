package use_case.run;

/** Who tried to run, whether they escaped, and the escape chance. */
public class RunOutputData {
    private final String runnerName;
    private final boolean escaped;
    private final int chancePercent;

    public RunOutputData(String runnerName, boolean escaped, int chancePercent) {
        this.runnerName = runnerName;
        this.escaped = escaped;
        this.chancePercent = chancePercent;
    }

    public String getRunnerName() {
        return runnerName;
    }

    /** True if the party got away; false if the attempt failed and the turn is used. */
    public boolean isEscaped() {
        return escaped;
    }

    public int getChancePercent() {
        return chancePercent;
    }

    public String getMessage() {
        if (escaped) {
            return runnerName + " led the party away. You escaped!";
        }
        return runnerName + " tried to run (" + chancePercent + "% chance) but couldn't get away!";
    }
}
