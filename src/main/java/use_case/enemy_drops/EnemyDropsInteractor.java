package use_case.enemy_drops;

import entity.Fighter;
import entity.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleSupplier;

/** Each defeated enemy gets one roll on its drop table; drops go into the inventory. */
public class EnemyDropsInteractor implements EnemyDropsInputBoundary {
    private final EnemyDropsDataAccessInterface dataAccess;
    private final EnemyDropsOutputBoundary presenter;
    private final DoubleSupplier random;

    // Enemies that already had their roll, so each one drops at most once.
    private final Set<Fighter> rolled = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * @param random returns a number in [0, 1) for each roll
     */
    public EnemyDropsInteractor(EnemyDropsDataAccessInterface dataAccess,
                                EnemyDropsOutputBoundary presenter,
                                DoubleSupplier random) {
        this(dataAccess, presenter, random, false);
    }

    public EnemyDropsInteractor(EnemyDropsDataAccessInterface dataAccess,
                                EnemyDropsOutputBoundary presenter,
                                DoubleSupplier random, boolean restored) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.random = random;
        if (restored) {
            // Checkpoints are taken after drops have been collected.
            dataAccess.getEnemies().stream().filter(enemy -> !enemy.alive()).forEach(rolled::add);
        }
    }

    @Override
    public void execute() {
        List<EnemyDropsOutputData.Drop> drops = new ArrayList<>();

        for (Fighter enemy : dataAccess.getEnemies()) {
            if (enemy.alive() || !rolled.add(enemy)) {
                continue;
            }

            Item item = dataAccess.dropTableFor(enemy).roll(random.getAsDouble());

            if (item != null) {
                dataAccess.getInventory().add(item, 1);
                drops.add(new EnemyDropsOutputData.Drop(enemy.name, item.getName()));
            }
        }

        EnemyDropsOutputData output = new EnemyDropsOutputData(drops);
        if (!drops.isEmpty()) {
            dataAccess.recordDrops(output.getMessage());
        }
        presenter.prepareSuccessView(output);
    }
}
