package use_case.enemy_turn;

import entity.Battle;
import entity.Fighter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Enemy AI: the enemy whose turn it is attacks a random living hero. This used
 * to be decided inside BattleView; the view now only animates the result.
 */
public class EnemyTurnInteractor implements EnemyTurnInputBoundary {
    private final Battle battle;
    private final IntUnaryOperator nextInt;
    private final EnemyTurnOutputBoundary presenter;

    /**
     * @param nextInt returns a number from 0 (inclusive) to its argument (exclusive)
     */
    public EnemyTurnInteractor(Battle battle, IntUnaryOperator nextInt,
                               EnemyTurnOutputBoundary presenter) {
        this.battle = battle;
        this.nextInt = nextInt;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        Fighter enemy = battle.current();
        if (battle.isEnded() || enemy == null || enemy.player) {
            presenter.prepareSuccessView(new EnemyTurnOutputData("", -1));
            return;
        }

        List<Fighter> heroes = battle.getPlayers();
        List<Integer> living = new ArrayList<>();
        for (int i = 0; i < heroes.size(); i++) {
            if (heroes.get(i).alive()) {
                living.add(i);
            }
        }
        int target = living.isEmpty() ? -1 : living.get(nextInt.applyAsInt(living.size()));
        presenter.prepareSuccessView(new EnemyTurnOutputData(enemy.name, target));
    }
}
