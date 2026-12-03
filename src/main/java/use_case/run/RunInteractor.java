package use_case.run;

import entity.Battle;
import entity.Fighter;

import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * Lets the party try to escape. Faster parties escape more often:
 * chance = party speed / (party speed + enemy speed), using the average
 * speed of living fighters, kept between 20% and 90%. Bosses can't be fled.
 */
public class RunInteractor implements RunInputBoundary {
    static final double MIN_CHANCE = 0.2;
    static final double MAX_CHANCE = 0.9;

    private final Battle battle;
    private final RunOutputBoundary presenter;
    private final DoubleSupplier random;

    /**
     * @param random returns a number in [0, 1); the party escapes when it is
     *               below the escape chance
     */
    public RunInteractor(Battle battle, RunOutputBoundary presenter,
                         DoubleSupplier random) {
        this.battle = battle;
        this.presenter = presenter;
        this.random = random;
    }

    @Override
    public void execute() {
        Fighter runner = battle.current();

        if (battle.isEnded() || runner == null || !runner.player) {
            presenter.prepareFailView("You can't run right now.");
            return;
        }

        if (battle.getEnemies().stream().anyMatch(e -> e.alive() && e.isBoss())) {
            presenter.prepareFailView("You can't run from a boss!");
            return;
        }

        double chance = escapeChance(battle);
        boolean escaped = random.getAsDouble() < chance;

        if (escaped) {
            battle.escape();
            battle.next(); // the escape still counts as a turn
        }

        RunOutputData output = new RunOutputData(runner.name, escaped, (int) Math.round(chance * 100));
        battle.recordEvent(output.getMessage());
        presenter.prepareSuccessView(output);
    }

    /** The chance from 0 to 1 that the party gets away. */
    public static double escapeChance(Battle battle) {
        double party = averageSpeed(battle.getPlayers());
        double enemies = averageSpeed(battle.getEnemies());

        if (party + enemies == 0) {
            return MIN_CHANCE;
        }

        double chance = party / (party + enemies);
        return Math.max(MIN_CHANCE, Math.min(MAX_CHANCE, chance));
    }

    private static double averageSpeed(List<Fighter> fighters) {
        return fighters.stream()
                .filter(Fighter::alive)
                .mapToInt(f -> f.speed)
                .average()
                .orElse(0);
    }
}
