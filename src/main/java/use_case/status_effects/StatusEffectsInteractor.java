package use_case.status_effects;

import entity.Battle;
import entity.Fighter;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs status effects at the start of a turn. If an effect defeats the fighter
 * whose turn it is, that turn is skipped and the next fighter's effects run.
 */
public class StatusEffectsInteractor implements StatusEffectsInputBoundary {
    private final Battle battle;
    private final StatusEffectsOutputBoundary presenter;

    public StatusEffectsInteractor(Battle battle, StatusEffectsOutputBoundary presenter) {
        this.battle = battle;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        List<String> messages = new ArrayList<>();
        int checked = 0;
        int fighters = battle.getPlayers().size() + battle.getEnemies().size();

        while (!battle.isEnded() && checked < fighters) {
            Fighter current = battle.current();
            if (current == null) {
                break;
            }

            String result = current.startTurn();
            if (!result.isEmpty()) {
                messages.add(result);
                battle.recordEvent(result);
            }

            if (current.alive()) {
                break;
            }

            // Defeated by an effect: move on to the next living fighter.
            battle.next();
            checked++;
        }

        presenter.prepareSuccessView(new StatusEffectsOutputData(messages));
    }
}
