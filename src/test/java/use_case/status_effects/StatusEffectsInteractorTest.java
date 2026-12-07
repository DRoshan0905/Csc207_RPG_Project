package use_case.status_effects;

import entity.Battle;
import entity.Fighter;
import entity.PoisonEffect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests applying status effects at turn start, including defeat by poison. */
class StatusEffectsInteractorTest {

    private final Recorder presenter = new Recorder();

    @Test
    void appliesEffectsOfFighterWhoseTurnStarts() {
        Fighter slime = new Fighter("Slime", false, 100, 10, 5, 90);
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        Battle battle = new Battle(List.of(hero), List.of(slime));
        slime.addEffect(new PoisonEffect(8, 3));

        new StatusEffectsInteractor(battle, presenter).execute(); // slime is first

        assertEquals(92, slime.hp);
        assertEquals(List.of("Slime takes 8 poison damage."), presenter.output.getMessages());
        assertSame(slime, battle.current());
    }

    @Test
    void nothingHappensWithoutEffects() {
        Battle battle = new Battle(
                List.of(new Fighter("Warrior", true, 100, 20, 10, 50)),
                List.of(new Fighter("Slime", false, 100, 10, 5, 10)));

        new StatusEffectsInteractor(battle, presenter).execute();

        assertTrue(presenter.output.getMessages().isEmpty());
    }

    @Test
    void poisonedFighterThatDiesLosesItsTurn() {
        Fighter bat = new Fighter("Bat", false, 50, 10, 5, 90);
        Fighter slime = new Fighter("Slime", false, 50, 10, 5, 70);
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        Battle battle = new Battle(List.of(hero), List.of(bat, slime));
        bat.takeDamage(48);
        bat.addEffect(new PoisonEffect(8, 3));

        new StatusEffectsInteractor(battle, presenter).execute();

        assertFalse(bat.alive());
        assertSame(slime, battle.current());
        assertEquals(List.of("Bat takes 4 poison damage.\nBat was defeated!"),
                presenter.output.getMessages());
    }

    @Test
    void poisonDefeatingLastEnemyWinsTheBattle() {
        Fighter bat = new Fighter("Bat", false, 50, 10, 5, 90);
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        Battle battle = new Battle(List.of(hero), List.of(bat));
        bat.takeDamage(49);
        bat.addEffect(new PoisonEffect(8, 3));

        new StatusEffectsInteractor(battle, presenter).execute();

        assertTrue(battle.isEnded());
        assertTrue(battle.isVictory());
    }

    @Test
    void nextFightersEffectsRunWhenTurnIsSkipped() {
        Fighter bat = new Fighter("Bat", false, 50, 10, 5, 90);
        Fighter slime = new Fighter("Slime", false, 100, 10, 5, 70);
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        Battle battle = new Battle(List.of(hero), List.of(bat, slime));
        bat.takeDamage(48);
        bat.addEffect(new PoisonEffect(8, 3));
        slime.addEffect(new PoisonEffect(8, 3));

        new StatusEffectsInteractor(battle, presenter).execute();

        assertEquals(92, slime.hp);
        assertEquals(2, presenter.output.getMessages().size());
    }

    private static final class Recorder implements StatusEffectsOutputBoundary {
        StatusEffectsOutputData output;

        @Override
        public void prepareSuccessView(StatusEffectsOutputData outputData) {
            output = outputData;
        }
    }
}
