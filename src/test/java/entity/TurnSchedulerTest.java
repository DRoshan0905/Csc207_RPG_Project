package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests turn order, wrapping, skipping the defeated and swapping the policy. */
class TurnSchedulerTest {
    private Fighter fighter(String name, int speed) {
        return new Fighter(name, true, 100, 20, 10, speed);
    }

    @Test void sortsFastestFirstAndPreservesTieOrder() {
        Fighter slow = fighter("slow", 2);
        Fighter first = fighter("first", 9);
        Fighter second = fighter("second", 9);
        List<Fighter> input = new ArrayList<>(Arrays.asList(slow, first, second));
        TurnScheduler scheduler = new TurnScheduler(input, new SpeedTurnOrderPolicy());
        assertEquals(Arrays.asList(first, second, slow, first), scheduler.preview(4));
        assertEquals(Arrays.asList(slow, first, second), input);
    }

    @Test void advancesAndWrapsAround() {
        Fighter fast = fighter("fast", 20);
        Fighter slow = fighter("slow", 5);
        TurnScheduler scheduler = new TurnScheduler(Arrays.asList(slow, fast), new SpeedTurnOrderPolicy());
        assertSame(fast, scheduler.current());
        scheduler.advance();
        assertSame(slow, scheduler.current());
        scheduler.advance();
        assertSame(fast, scheduler.current());
    }

    @Test void skipsDefeatedFightersAndUpdatesPreview() {
        Fighter fast = fighter("fast", 20);
        Fighter mid = fighter("mid", 10);
        Fighter slow = fighter("slow", 5);
        TurnScheduler scheduler = new TurnScheduler(Arrays.asList(fast, mid, slow), new SpeedTurnOrderPolicy());
        fast.takeDamage(100);
        assertSame(mid, scheduler.current());
        mid.takeDamage(100);
        assertEquals(Arrays.asList(slow, slow, slow), scheduler.preview(3));
        slow.takeDamage(100);
        assertNull(scheduler.current());
        assertTrue(scheduler.preview(5).isEmpty());
    }

    @Test void defeatedTurnHolderAdvancesToVeryNextFighter() {
        Fighter fast = fighter("fast", 20);
        Fighter mid = fighter("mid", 10);
        Fighter slow = fighter("slow", 5);
        TurnScheduler scheduler = new TurnScheduler(Arrays.asList(fast, mid, slow), new SpeedTurnOrderPolicy());
        fast.takeDamage(100);
        assertSame(mid, scheduler.current());
        scheduler.advance();
        assertSame(mid, scheduler.current());
    }

    @Test void emptyAndInvalidPreviewAreSafe() {
        TurnScheduler scheduler = new TurnScheduler(new ArrayList<>(), new SpeedTurnOrderPolicy());
        assertNull(scheduler.current());
        scheduler.advance();
        assertTrue(scheduler.preview(5).isEmpty());
        assertTrue(scheduler.preview(-1).isEmpty());
    }

    @Test void policyCanBeReplacedWithoutChangingScheduler() {
        Fighter slow = fighter("slow", 1);
        Fighter fast = fighter("fast", 20);
        TurnOrderPolicy custom = fighters -> new ArrayList<>(fighters);
        TurnScheduler scheduler = new TurnScheduler(Arrays.asList(slow, fast), custom);
        assertSame(slow, scheduler.current());
    }

    @Test void rejectsPolicyThatLosesFighters() {
        Fighter first = fighter("first", 1);
        assertThrows(IllegalArgumentException.class, () ->
                new TurnScheduler(Arrays.asList(first), fighters -> new ArrayList<>()));
    }
}
