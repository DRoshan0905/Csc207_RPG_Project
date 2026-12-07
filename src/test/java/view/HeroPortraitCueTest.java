package view;

import entity.EnemyDefinition;
import entity.Fighter;
import entity.HeroDefinition;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests when a hero's battle card is raised or at rest. */
class HeroPortraitCueTest {
    @Test void cardStaysRaisedUntilTheNextWarriorTakesOver() {
        HeroPortraitCue cue = new HeroPortraitCue();
        Fighter first = HeroDefinition.WARRIOR.createFighter();
        Fighter second = HeroDefinition.WARRIOR.createFighter();
        long duration = HeroPortraitCue.DURATION_NANOS;
        cue.start(first, 0);
        assertEquals(0, cue.lift(first, false, 0));
        assertEquals(42, cue.lift(first, false, duration / 2));
        assertEquals(0, cue.lift(second, false, duration / 2));
        assertEquals(48, cue.lift(first, false, duration));
        assertEquals(48, cue.lift(first, false, duration * 100));
        cue.start(second, duration);
        assertEquals(0, cue.lift(first, false, duration + duration / 2));
        assertEquals(42, cue.lift(second, false, duration + duration / 2));
    }

    @Test void enemyTurnsAndBattleEndKeepPortraitsAtRest() {
        HeroPortraitCue cue = new HeroPortraitCue();
        Fighter hero = HeroDefinition.MAGE.createFighter();
        cue.start(hero, 0);
        assertEquals(0, cue.lift(hero, true, HeroPortraitCue.DURATION_NANOS / 2));
        cue.start(EnemyDefinition.BAT.createFighter(), 0);
        assertEquals(0, cue.lift(hero, false, HeroPortraitCue.DURATION_NANOS / 2));
    }
}
