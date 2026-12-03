package use_case.next_turn;

import entity.Battle;
import entity.Fighter;

/**
 * Ends the current turn. The view used to call Battle.next() itself; moving it
 * here keeps every change to game state inside a use case.
 */
public class NextTurnInteractor implements NextTurnInputBoundary {
    private final Battle battle;
    private final NextTurnOutputBoundary presenter;

    public NextTurnInteractor(Battle battle, NextTurnOutputBoundary presenter) {
        this.battle = battle;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        battle.next();
        Fighter next = battle.current();
        presenter.prepareSuccessView(new NextTurnOutputData(
                battle.isEnded(), next == null ? "" : next.name));
    }
}
