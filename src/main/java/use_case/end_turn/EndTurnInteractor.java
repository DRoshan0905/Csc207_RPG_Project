package use_case.end_turn;

import use_case.enemy_drops.EnemyDropsInputBoundary;
import use_case.enemy_drops.EnemyDropsOutputBoundary;
import use_case.next_turn.NextTurnInputBoundary;
import use_case.next_turn.NextTurnOutputBoundary;
import use_case.status_effects.StatusEffectsInputBoundary;
import use_case.status_effects.StatusEffectsOutputBoundary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Owns the order of the steps between two turns, which used to live in
 * BattleView: defeated enemies drop items, the turn passes to the next fighter,
 * that fighter's status effects run, and anything those effects defeated drops
 * items too. Each step is still its own use case; this one only sequences them
 * and collects what they report.
 */
public class EndTurnInteractor implements EndTurnInputBoundary {
    private final EnemyDropsInputBoundary drops;
    private final NextTurnInputBoundary nextTurn;
    private final StatusEffectsInputBoundary effects;
    private final EndTurnOutputBoundary presenter;
    private final List<String> messages = new ArrayList<>();

    /**
     * Each step is built here so that it reports back to this use case.
     *
     * @param drops    builds the enemy-drops step from the output boundary it should report to
     * @param nextTurn builds the next-turn step
     * @param effects  builds the status-effects step
     */
    public EndTurnInteractor(Function<EnemyDropsOutputBoundary, EnemyDropsInputBoundary> drops,
                             Function<NextTurnOutputBoundary, NextTurnInputBoundary> nextTurn,
                             Function<StatusEffectsOutputBoundary, StatusEffectsInputBoundary> effects,
                             EndTurnOutputBoundary presenter) {
        this.drops = drops.apply(output -> add(output.getMessage()));
        this.nextTurn = nextTurn.apply(output -> { });
        this.effects = effects.apply(output -> output.getMessages().forEach(this::add));
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        messages.clear();
        drops.execute();
        nextTurn.execute();
        effects.execute();
        // Enemies defeated by an effect drop items straight away too.
        drops.execute();
        presenter.prepareSuccessView(new EndTurnOutputData(messages));
    }

    private void add(String message) {
        if (message != null && !message.isEmpty()) {
            messages.add(message);
        }
    }
}
