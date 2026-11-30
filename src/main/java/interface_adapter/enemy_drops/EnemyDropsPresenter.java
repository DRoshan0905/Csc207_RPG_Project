package interface_adapter.enemy_drops;

import use_case.enemy_drops.EnemyDropsOutputBoundary;
import use_case.enemy_drops.EnemyDropsOutputData;

import java.util.StringJoiner;

public class EnemyDropsPresenter implements EnemyDropsOutputBoundary {
    private final EnemyDropsViewModel viewModel;

    public EnemyDropsPresenter(EnemyDropsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EnemyDropsOutputData outputData) {
        StringJoiner lines = new StringJoiner("\n");

        for (EnemyDropsOutputData.Drop drop : outputData.getDrops()) {
            lines.add(drop.getEnemyName() + " dropped " + article(drop.getItemName())
                    + " " + drop.getItemName() + "!");
        }

        viewModel.setMessage(lines.toString());
    }

    private static String article(String word) {
        return "AEIOUaeiou".indexOf(word.charAt(0)) >= 0 ? "an" : "a";
    }
}
