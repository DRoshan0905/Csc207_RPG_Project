package app;

import data_access.EnemyDropsDataAccess;
import data_access.GameAssets;
import entity.Battle;
import interface_adapter.combat.BattleViewModel;
import interface_adapter.combat.CombatController;
import interface_adapter.combat.CombatPresenter;
import interface_adapter.enemy_drops.EnemyDropsController;
import interface_adapter.enemy_drops.EnemyDropsPresenter;
import interface_adapter.enemy_drops.EnemyDropsViewModel;
import interface_adapter.items.ItemsViewModel;
import interface_adapter.run.RunController;
import interface_adapter.run.RunPresenter;
import interface_adapter.run.RunViewModel;
import interface_adapter.status_effects.StatusEffectsController;
import interface_adapter.status_effects.StatusEffectsPresenter;
import interface_adapter.status_effects.StatusEffectsViewModel;
import use_case.Combat;
import use_case.enemy_drops.EnemyDropsInteractor;
import use_case.run.RunInteractor;
import use_case.status_effects.StatusEffectsInteractor;
import view.BattleView;
import view.ItemMenuView;

import javax.swing.SwingUtilities;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }

    static BattleView createBattleView(GameAssets assets, boolean restored, Runnable onBattleEnded) {
        Battle battle = assets.battle;
        BattleViewModel viewModel = new BattleViewModel();
        Combat.OutputBoundary presenter = new CombatPresenter(viewModel);

        Map<String, Combat.Action> actions = new LinkedHashMap<>();
        actions.put("Attack", new Combat.Attack(battle, presenter));
        actions.put("Defend", new Combat.Defend(battle, presenter));
        actions.put("Skill", new Combat.Skill(battle, presenter));
        CombatController controller = new CombatController(new Combat.Interactor());

        ItemsViewModel itemsViewModel = new ItemsViewModel();
        ItemMenuView itemMenu = ItemMenuFactory.create(battle, assets.inventory, assets.icons, itemsViewModel);

        StatusEffectsViewModel effectsViewModel = new StatusEffectsViewModel();
        StatusEffectsController effectsController = new StatusEffectsController(
                new StatusEffectsInteractor(battle, new StatusEffectsPresenter(effectsViewModel)));
        EnemyDropsViewModel dropsViewModel = new EnemyDropsViewModel();
        Random random = new Random();
        EnemyDropsController dropsController = new EnemyDropsController(new EnemyDropsInteractor(
                new EnemyDropsDataAccess(battle, assets.inventory, assets.dropTables),
                new EnemyDropsPresenter(dropsViewModel), random::nextDouble, restored));
        RunViewModel runViewModel = new RunViewModel();
        RunController runController = new RunController(
                new RunInteractor(battle, new RunPresenter(runViewModel), random::nextDouble));

        return new BattleView(assets, controller, viewModel, actions, itemMenu, itemsViewModel,
                effectsController, effectsViewModel, dropsController, dropsViewModel,
                runController, runViewModel, onBattleEnded);
    }
}
