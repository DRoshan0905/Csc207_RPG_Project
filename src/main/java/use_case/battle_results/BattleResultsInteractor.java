package use_case.battle_results;

import entity.Battle;
import entity.Fighter;
import entity.Inventory;

/**
 * Summarises a finished battle. Create one when the battle starts: items used
 * are counted from that point, because the inventory carries over between waves.
 */
public class BattleResultsInteractor implements BattleResultsInputBoundary {
    private final Battle battle;
    private final Inventory inventory;
    private final BattleResultsOutputBoundary presenter;
    private final int itemsUsedAtStart;

    public BattleResultsInteractor(Battle battle, Inventory inventory,
                                   BattleResultsOutputBoundary presenter) {
        this(battle, inventory, presenter, inventory.getUsedCount());
    }

    public BattleResultsInteractor(Battle battle, Inventory inventory,
                                   BattleResultsOutputBoundary presenter, int itemsUsedAtStart) {
        this.battle = battle;
        this.inventory = inventory;
        this.presenter = presenter;
        this.itemsUsedAtStart = itemsUsedAtStart;
    }

    @Override
    public void execute() {
        if (!battle.isEnded()) {
            presenter.prepareFailView("The battle isn't over yet.");
            return;
        }

        int heroesStanding = (int) battle.getPlayers().stream().filter(Fighter::alive).count();
        int enemiesDefeated = (int) battle.getEnemies().stream().filter(e -> !e.alive()).count();

        presenter.prepareSuccessView(new BattleResultsOutputData(
                battle.isVictory(),
                battle.isEscaped(),
                battle.getWave(),
                battle.getTurnsTaken(),
                inventory.getUsedCount() - itemsUsedAtStart,
                heroesStanding,
                battle.getPlayers().size(),
                enemiesDefeated,
                battle.getEnemies().size()));
    }
}
