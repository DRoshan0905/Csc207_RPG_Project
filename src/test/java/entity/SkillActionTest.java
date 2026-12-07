package entity;

import org.junit.jupiter.api.Test;
import use_case.Combat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests hero skill damage, guarding against skills and registering new skills. */
class SkillActionTest {

    private Fighter hero(String name) {
        return new Fighter(name, true, 100, 40, 10, 90);
    }

    private Fighter enemy() {
        return new Fighter("Slime", false, 500, 20, 20, 30);
    }

    @Test
    void eachHeroHasDistinctConfiguredSkillDamage() {
        SkillRegistry registry = new SkillRegistry();
        Fighter target = enemy();
        int[] expected = {45, 43, 52, 47, 55};
        String[] names = {"Warrior", "Paladin", "Mage", "Bowman", "Wizard"};

        for (int i = 0; i < names.length; i++) {
            Fighter attacker = hero(names[i]);
            assertEquals(expected[i],
                    registry.forFighter(attacker).calculate(attacker, target),
                    names[i]);
        }
    }

    @Test
    void skillDealsMoreDamageThanBasicAttackForWarrior() {
        Fighter attacker = hero("Warrior");
        Fighter target = enemy();
        assertTrue(new SkillRegistry().forFighter(attacker).calculate(attacker, target)
                > new BasicDamagePolicy().calculate(attacker, target));
    }

    @Test
    void guardingReducesSkillDamage() {
        Fighter attacker = hero("Mage");
        Fighter target = enemy();
        SkillDamagePolicy policy = new SkillRegistry().forFighter(attacker);
        int normal = policy.calculate(attacker, target);
        target.defend();
        assertEquals(Math.max(1, normal / 5), policy.calculate(attacker, target));
    }

    @Test
    void customSkillCanBeRegisteredWithoutChangingCombat() {
        SkillRegistry registry = new SkillRegistry();
        registry.register("Warrior", (attacker, target) -> 77);
        assertEquals(77, registry.forFighter(hero("Warrior"))
                .calculate(hero("Warrior"), enemy()));
    }

    @Test
    void skillActionAppliesDamageAndReportsSuccess() {
        Fighter attacker = hero("Warrior");
        Fighter target = enemy();
        Battle battle = new Battle(List.of(attacker), List.of(target));
        RecordingOutput output = new RecordingOutput();

        Combat.Skill skill = new Combat.Skill(battle, output);
        skill.execute(target);

        assertEquals(455, target.getHp());
        assertNotNull(output.success);
        assertNull(output.failure);
        assertEquals(Combat.AnimationType.SKILL, skill.animationType());
    }

    @Test
    void skillRejectsFriendlyFireWithoutChangingHp() {
        Fighter attacker = hero("Warrior");
        Fighter ally = hero("Mage");
        Battle battle = new Battle(List.of(attacker, ally), List.of(enemy()));
        RecordingOutput output = new RecordingOutput();

        new Combat.Skill(battle, output).execute(ally);

        assertEquals(100, ally.getHp());
        assertNotNull(output.failure);
        assertNull(output.success);
    }

    @Test
    void skillCanDefeatEnemyAndEndBattle() {
        Fighter attacker = hero("Warrior");
        Fighter target = new Fighter("Slime", false, 5, 20, 20, 30);
        Battle battle = new Battle(List.of(attacker), List.of(target));

        new Combat.Skill(battle, new RecordingOutput()).execute(target);

        assertFalse(target.alive());
        assertTrue(battle.isVictory());
        assertEquals(1, attacker.getFinishingBlows());
    }

    @Test
    void damageModifierValidation() {
        assertThrows(IllegalArgumentException.class, () -> new HeroSkillDamage(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new HeroSkillDamage(10, 101));
    }

    private static final class RecordingOutput implements Combat.OutputBoundary {
        String success;
        String failure;

        @Override
        public void success(String message) {
            success = message;
        }

        @Override
        public void fail(String message) {
            failure = message;
        }
    }
}
