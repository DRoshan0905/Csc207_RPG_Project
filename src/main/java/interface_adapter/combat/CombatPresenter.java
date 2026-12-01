package interface_adapter.combat;

import use_case.Combat;

/** Puts the result of a combat action into the battle view model. */
public class CombatPresenter implements Combat.OutputBoundary {

    private final BattleViewModel viewModel;

    public CombatPresenter(BattleViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void success(String message) {
        viewModel.setMessage(message);
    }

    @Override
    public void fail(String message) {
        viewModel.setMessage(message);
    }
}
