package use_case.end_turn;

import entity.Battle;
import entity.Fighter;
import entity.PoisonEffect;
import org.junit.jupiter.api.Test;
import use_case.enemy_drops.EnemyDropsOutputData;
import use_case.next_turn.NextTurnInteractor;
import use_case.next_turn.NextTurnOutputData;
import use_case.status_effects.StatusEffectsInteractor;
import use_case.status_effects.StatusEffectsOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the order of end-of-turn steps and the messages they report. */
class EndTurnInteractorTest {
    private EndTurnOutputData output;
    private final EndTurnOutputBoundary presenter = data -> output = data;
    private final List<String> steps = new ArrayList<>();

    @Test
    void runsDropsNextTurnEffectsThenDropsAgain() {
        new EndTurnInteractor(
                out -> () -> { steps.add("drops"); out.prepareSuccessView(new EnemyDropsOutputData(List.of())); },
                out -> () -> { steps.add("next"); out.prepareSuccessView(new NextTurnOutputData(false, "Bat")); },
                out -> () -> { steps.add("effects"); out.prepareSuccessView(new StatusEffectsOutputData(List.of())); },
                presenter).execute();

        assertEquals(List.of("drops", "next", "effects", "drops"), steps);
    }

    @Test
    void collectsWhatEachStepReportsInOrder() {
        int[] dropCalls = {0};
        new EndTurnInteractor(
                out -> () -> out.prepareSuccessView(new EnemyDropsOutputData(++dropCalls[0] == 1
                        ? List.of(new EnemyDropsOutputData.Drop("Slime", "Potion"))
                        : List.of(new EnemyDropsOutputData.Drop("Bat", "Iron Skin")))),
                out -> () -> out.prepareSuccessView(new NextTurnOutputData(false, "Bat")),
                out -> () -> out.prepareSuccessView(new StatusEffectsOutputData(List.of("Bat takes 4 poison damage."))),
                presenter).execute();

        assertEquals(List.of("Slime dropped a Potion!", "Bat takes 4 poison damage.", "Bat dropped an Iron Skin!"),
                output.getMessages());
    }

    @Test
    void quietTurnsReportNothing() {
        EndTurnInteractor interactor = new EndTurnInteractor(
                out -> () -> out.prepareSuccessView(new EnemyDropsOutputData(List.of())),
                out -> () -> out.prepareSuccessView(new NextTurnOutputData(false, "Bat")),
                out -> () -> out.prepareSuccessView(new StatusEffectsOutputData(List.of())),
                presenter);

        interactor.execute();
        interactor.execute();

        assertTrue(output.getMessages().isEmpty());
    }

    @Test
    void poisonActsOnTheNextFighterWithTheRealSteps() {
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 90);
        Fighter slime = new Fighter("Slime", false, 100, 10, 5, 40);
        Battle battle = new Battle(List.of(hero), List.of(slime));
        slime.addEffect(new PoisonEffect(8, 3));

        new EndTurnInteractor(
                out -> () -> out.prepareSuccessView(new EnemyDropsOutputData(List.of())),
                out -> new NextTurnInteractor(battle, out),
                out -> new StatusEffectsInteractor(battle, out),
                presenter).execute();

        assertSame(slime, battle.current());
        assertEquals(92, slime.hp);
        assertEquals(List.of("Slime takes 8 poison damage."), output.getMessages());
    }
}
