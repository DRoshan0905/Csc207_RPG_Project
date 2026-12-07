package data_access.music;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Tests track switching, leaving during loading, and recovering from a missing track. */
class BattleMusicPlayerTest {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<String> events = new ArrayList<>();

    @AfterEach void cleanUp() {
        worker.shutdownNow();
    }

    @Test void switchingClosesThePreviousTrackBeforeTheNextStarts() throws Exception {
        var player = new BattleMusicPlayer(worker, this::track);
        player.play("01");
        drain();
        player.play("boss");
        drain();
        player.stop();
        drain();
        player.close();
        player.play("02");
        assertTrue(worker.awaitTermination(3, TimeUnit.SECONDS));
        assertEquals(List.of("start 01", "close 01", "start boss", "close boss"), events);
    }

    @Test void leavingDuringLoadingDiscardsTheStaleClip() throws Exception {
        var loading = new CountDownLatch(1);
        var finish = new CountDownLatch(1);
        var player = new BattleMusicPlayer(worker, id -> {
            loading.countDown();
            if (!finish.await(3, TimeUnit.SECONDS)) throw new IOException("Test load timed out");
            return track(id);
        });
        player.play("boss");
        assertTrue(loading.await(3, TimeUnit.SECONDS));
        player.stop();
        finish.countDown();
        drain();
        assertEquals(List.of("close boss"), events);
    }

    @Test void missingTrackDoesNotDisableLaterBattles() throws Exception {
        var player = new BattleMusicPlayer(worker, id -> {
            if (id.equals("missing")) throw new IOException("Missing test resource");
            return track(id);
        });
        player.play("missing");
        drain();
        player.play("14");
        drain();
        player.close();
        assertTrue(worker.awaitTermination(3, TimeUnit.SECONDS));
        assertEquals(List.of("start 14", "close 14"), events);
    }

    private void drain() throws Exception {
        worker.submit(() -> {}).get(3, TimeUnit.SECONDS);
    }

    private LoopingTrack track(String id) {
        return new LoopingTrack() {
            public void start() { events.add("start " + id); }
            public void close() { events.add("close " + id); }
        };
    }
}
