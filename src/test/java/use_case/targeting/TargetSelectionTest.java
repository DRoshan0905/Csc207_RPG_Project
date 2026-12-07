package use_case.targeting;

import entity.Fighter;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Tests choosing targets with keys and the mouse, skipping invalid ones. */
class TargetSelectionTest {
    private Fighter fighter(String name, boolean player) {
        return new Fighter(name, player, 100, 30, 10, 15);
    }

    @Test void defaultsToFirstLivingEnemyAndWrapsBothDirections() {
        Fighter hero = fighter("Hero", true);
        Fighter first = fighter("First", false);
        Fighter second = fighter("Second", false);
        Fighter third = fighter("Third", false);
        TargetSelection selection = new TargetSelection(hero,
                List.of(first, second, third), TargetRules.livingEnemies());
        assertSame(first, selection.selected());
        assertSame(second, selection.move(1));
        assertSame(third, selection.move(1));
        assertSame(first, selection.move(1));
        assertSame(third, selection.move(-1));
    }

    @Test void excludesDeadAndRejectsInvalidMouseSelections() {
        Fighter hero = fighter("Hero", true);
        Fighter first = fighter("First", false);
        Fighter second = fighter("Second", false);
        first.takeDamage(999);
        TargetSelection selection = new TargetSelection(hero,
                List.of(first, second), TargetRules.livingEnemies());
        assertSame(second, selection.selected());
        assertFalse(selection.choose(first));
        assertFalse(selection.choose(hero));
        assertSame(second, selection.move(1));
    }

    @Test void selfConfirmationOnlyAllowsActiveFighter() {
        Fighter hero = fighter("Hero", true);
        Fighter ally = fighter("Ally", true);
        TargetSelection selection = new TargetSelection(hero,
                List.of(ally, hero), TargetRules.self());
        assertSame(hero, selection.selected());
        assertFalse(selection.choose(ally));
    }

    @Test void customItemRuleSupportsDeadAlliesForRevive() {
        Fighter hero = fighter("Hero", true);
        Fighter ally = fighter("Ally", true);
        ally.takeDamage(999);
        TargetSelection selection = new TargetSelection(hero,
                List.of(hero, ally), (actor, candidate) -> !candidate.alive());
        assertSame(ally, selection.selected());
    }

    @Test void selectionRevalidatesAfterTargetDies() {
        Fighter hero = fighter("Hero", true);
        Fighter first = fighter("First", false);
        Fighter second = fighter("Second", false);
        TargetSelection selection = new TargetSelection(hero,
                List.of(first, second), TargetRules.livingEnemies());
        first.takeDamage(999);
        assertSame(second, selection.selected());
    }

    @Test void emptyCandidateListIsSafe() {
        Fighter hero = fighter("Hero", true);
        TargetSelection selection = new TargetSelection(hero,
                List.of(), TargetRules.livingEnemies());
        assertNull(selection.selected());
        assertNull(selection.move(1));
    }
}
