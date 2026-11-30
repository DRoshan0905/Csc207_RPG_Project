package use_case.run;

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
}
