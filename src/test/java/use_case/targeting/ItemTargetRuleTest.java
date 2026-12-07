package use_case.targeting;

import entity.Fighter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests which targets each item may be used on. */
class ItemTargetRuleTest {
    private final Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
    private final Fighter mage = new Fighter("Mage", true, 80, 30, 5, 40);
    private final Fighter slime = new Fighter("Slime", false, 50, 10, 5, 30);
    private final Fighter bat = new Fighter("Bat", false, 40, 10, 5, 60);
    private final List<Fighter> heroes = List.of(hero, mage);
    private final List<Fighter> enemies = List.of(slime, bat);

    @Test
    void onlyAllowsPositionsTheItemCanAffect() {
        Set<Integer> usable = Set.of(1);
        TargetRule rule = TargetRules.item(true, enemies, usable::contains);

        assertFalse(rule.allows(hero, slime));
        assertTrue(rule.allows(hero, bat));
    }

    @Test
    void allowsDefeatedHeroesWhenTheItemWorksOnThem() {
        mage.takeDamage(mage.maxHp);
        Set<Integer> usable = Set.of(1); // e.g. Revive
        TargetRule rule = TargetRules.item(false, heroes, usable::contains);

        assertTrue(rule.allows(hero, mage));
        assertFalse(rule.allows(hero, hero));
    }

    @Test
    void rejectsTheWrongSide() {
        TargetRule enemyItem = TargetRules.item(true, enemies, i -> true);
        TargetRule heroItem = TargetRules.item(false, heroes, i -> true);

        assertFalse(enemyItem.allows(hero, mage));
        assertFalse(heroItem.allows(hero, slime));
    }

    @Test
    void onlyLivingHeroesUseItems() {
        TargetRule rule = TargetRules.item(true, enemies, i -> true);
        assertFalse(rule.allows(slime, bat));

        hero.takeDamage(hero.maxHp);
        assertFalse(rule.allows(hero, slime));
        assertFalse(rule.allows(null, slime));
    }

    @Test
    void selectionSkipsTargetsTheItemCannotAffect() {
        Fighter third = new Fighter("Mushroom", false, 50, 10, 5, 20);
        List<Fighter> side = List.of(slime, bat, third);
        Set<Integer> usable = Set.of(0, 2);
        TargetSelection selection = new TargetSelection(hero, side,
                TargetRules.item(true, side, usable::contains));

        assertSame(slime, selection.selected());
        assertSame(third, selection.move(1));
        assertSame(slime, selection.move(1));
        assertFalse(selection.choose(bat));
        assertEquals(List.of(slime, third), selection.eligible());
    }

    @Test
    void noEligibleTargetMeansNothingSelected() {
        TargetSelection selection = new TargetSelection(hero, enemies,
                TargetRules.item(true, enemies, i -> false));

        assertNull(selection.selected());
    }
}
