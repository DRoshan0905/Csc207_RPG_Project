package use_case.music;

import entity.Battle;
import entity.EnemyDefinition;
import entity.Fighter;
import entity.HeroDefinition;
import org.junit.jupiter.api.Test;
import use_case.encounter.Encounter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/** Tests that each background has its own theme and bosses use the boss theme. */
class BattleMusicTest {
    private final Recorder player = new Recorder();
    private final BattleMusic music = new BattleMusic(player);

    @Test void everyEnvironmentHasItsOwnThemeAndBossesOverrideAllOfThem() {
        Set<String> environments = new HashSet<>();
        Battle ordinary = battle(false);
        Battle boss = battle(true);
        for (int id = 1; id <= Encounter.BACKGROUNDS; id++) {
            music.enter(ordinary, id);
            environments.add(player.last());
            music.enter(boss, id);
            assertEquals("boss", player.last());
        }
        assertFalse(environments.contains("boss"));
        assertEquals(24, environments.size());
    }

    @Test void continueUsesSavedFightersAndOrdinaryMusicReturnsAfterABoss() {
        Battle ordinary = battle(false);
        Battle boss = battle(true);
        music.enter(Battle.restore(ordinary.snapshot()), 8);
        music.leave();
        music.enter(Battle.restore(boss.snapshot()), 8);
        music.leave();
        music.enter(ordinary, 8);
        music.close();
        assertEquals(List.of("08", "stop", "boss", "stop", "08", "close"), player.events);
    }

    @Test void completedCheckpointDoesNotStartMusic() {
        Battle battle = battle(false);
        battle.escape();
        music.enter(Battle.restore(battle.snapshot()), 4);
        assertEquals(List.of("stop"), player.events);
    }

    private Battle battle(boolean boss) {
        Fighter enemy = EnemyDefinition.BAT.createFighter();
        if (boss) {
            enemy = new Fighter("Bat Boss", false, 250, 40, 30, 82, true, "bat");
        }
        return new Battle(List.of(HeroDefinition.WARRIOR.createFighter()), List.of(enemy), boss ? 2 : 1);
    }

    private static final class Recorder implements MusicPlayer {
        private final List<String> events = new ArrayList<>();
        public void play(String track) { events.add(track); }
        public void stop() { events.add("stop"); }
        public void close() { events.add("close"); }
        String last() { return events.get(events.size() - 1); }
    }
}
