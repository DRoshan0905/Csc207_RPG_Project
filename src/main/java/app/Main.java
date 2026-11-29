package app;

import data_access.GameAssets;
import entity.Battle;
import interface_adapter.items.ItemsViewModel;
import use_case.Combat;
import view.BattleView;
import view.BattleViewModel;
import view.ItemMenuView;

import javax.swing.SwingUtilities;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }

    static BattleView createBattleView(GameAssets assets, Runnable onVictory) {
        Battle battle = assets.battle;
        BattleViewModel viewModel = new BattleViewModel();
        Combat.OutputBoundary presenter = new Combat.Presenter(viewModel);

        Map<String, Combat.Action> actions = new LinkedHashMap<>();
        actions.put("Attack", new Combat.Attack(battle, presenter));
        actions.put("Defend", new Combat.Defend(battle, presenter));
        actions.put("Skill", new Combat.Skill(battle, presenter));
        Combat.Controller controller = new Combat.Controller(new Combat.Interactor());

        ItemsViewModel itemsViewModel = new ItemsViewModel();
        ItemMenuView itemMenu = ItemMenuFactory.create(battle, assets.inventory, assets.icons, itemsViewModel);

        return new BattleView(assets, controller, viewModel, actions, itemMenu, itemsViewModel, onVictory);
    }
}
