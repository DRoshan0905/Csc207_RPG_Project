package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests poison: damage per turn, duration, defeating fighters and stacking rules. */
class StatusEffectTest {

    private Fighter slime;
    private StatusEffectItem poisonVial;

    @BeforeEach
    void setUp() {
        slime = new Fighter("Slime", false, 100, 10, 5, 10);
        poisonVial = new StatusEffectItem("Poison Vial", "Poison: 8% HP x3 turns",
                () -> new PoisonEffect(8, 3));
    }

    @Test
    void vialTargetsEnemiesAndAddsPoison() {
        assertEquals(TargetSide.ENEMY, poisonVial.getTargetSide());

        String effect = poisonVial.use(slime);

        assertEquals("Poison for 3 turns", effect);
        assertTrue(slime.hasEffect("Poison"));
        assertEquals(3, slime.getEffects().get(0).getTurnsLeft());
    }

    @Test
    void poisonDealsPercentOfMaxHpEachTurn() {
        poisonVial.use(slime);

        String message = slime.startTurn();

        assertEquals(92, slime.hp);
        assertEquals("Slime takes 8 poison damage.", message);
        assertEquals(2, slime.getEffects().get(0).getTurnsLeft());
    }

    @Test
    void poisonWearsOffAfterThreeTurns() {
        poisonVial.use(slime);

        slime.startTurn();
        slime.startTurn();
        String last = slime.startTurn();

        assertEquals(76, slime.hp);
        assertTrue(last.endsWith("The poison wore off."));
        assertFalse(slime.hasEffect("Poison"));
        assertEquals("", slime.startTurn());
        assertEquals(76, slime.hp);
    }

    @Test
    void poisonCanDefeatAFighter() {
        Fighter weak = new Fighter("Bat", false, 50, 10, 5, 10);
        weak.takeDamage(48);
        poisonVial.use(weak);

        String message = weak.startTurn();

        assertFalse(weak.alive());
        assertEquals("Bat takes 4 poison damage.\nBat was defeated!", message);
        assertTrue(weak.getEffects().isEmpty());
    }

    @Test
    void alwaysDealsAtLeastOneDamage() {
        Fighter tiny = new Fighter("Sprite", false, 5, 1, 1, 1);
        poisonVial.use(tiny);

        tiny.startTurn();

        assertEquals(4, tiny.hp);
    }

    @Test
    void cannotPoisonTwiceOrPoisonTheDefeated() {
        poisonVial.use(slime);
        assertFalse(poisonVial.canUse(slime));

        Fighter dead = new Fighter("Bat", false, 50, 10, 5, 10);
        dead.takeDamage(50);
        assertFalse(poisonVial.canUse(dead));
    }

    @Test
    void eachUseGetsItsOwnCounter() {
        Fighter bat = new Fighter("Bat", false, 100, 10, 5, 10);
        poisonVial.use(slime);
        poisonVial.use(bat);

        slime.startTurn();

        assertEquals(2, slime.getEffects().get(0).getTurnsLeft());
        assertEquals(3, bat.getEffects().get(0).getTurnsLeft());
    }

    @Test
    void newEffectsNeedNoBattleChanges() {
        // A made-up effect, to show Fighter runs any StatusEffect.
        StatusEffect regen = new StatusEffect() {
            int turns = 1;

            @Override
            public String getName() {
                return "Regen";
            }

            @Override
            public int getTurnsLeft() {
                return turns;
            }

            @Override
            public String onTurnStart(Fighter fighter) {
                fighter.restoreHp(5);
                turns--;
                return fighter.name + " regenerates.";
            }
        };
        slime.takeDamage(10);
        slime.addEffect(regen);

        assertEquals("Slime regenerates.", slime.startTurn());
        assertEquals(95, slime.hp);
        assertFalse(slime.hasEffect("Regen"));
    }
}
