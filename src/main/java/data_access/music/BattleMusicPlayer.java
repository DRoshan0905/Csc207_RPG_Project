package data_access.music;

import use_case.music.MusicPlayer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Serializes device access and discards a load if the player has left that battle. */
public final class BattleMusicPlayer implements MusicPlayer {
    interface Loader {
        LoopingTrack open(String track) throws Exception;
    }

    private final ExecutorService worker;
    private final Loader loader;
    private long generation;
    private boolean closed;
    // Accessed exclusively by the worker.
    private LoopingTrack playing;

    public BattleMusicPlayer() {
        this(Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "battle-music");
            thread.setDaemon(true);
            return thread;
        }), WavTrack::open);
    }

    BattleMusicPlayer(ExecutorService worker, Loader loader) {
        this.worker = worker;
        this.loader = loader;
    }

    @Override
    public synchronized void play(String track) {
        if (closed) return;
        long request = ++generation;
        worker.execute(() -> switchTo(track, request));
    }

    private void switchTo(String track, long request) {
        release();
        synchronized (this) {
            if (request != generation) return;
        }
        try {
            playing = loader.open(track);
            synchronized (this) {
                if (request == generation) {
                    playing.start();
                    return;
                }
            }
        } catch (Exception failure) {
            System.err.println("Could not play battle music " + track + ": " + failure.getMessage());
        }
        release();
    }

    @Override
    public synchronized void stop() {
        if (closed) return;
        generation++;
        worker.execute(this::release);
    }

    @Override
    public synchronized void close() {
        if (closed) return;
        stop();
        closed = true;
        worker.shutdown();
    }

    private void release() {
        if (playing != null) {
            playing.close();
            playing = null;
        }
    }
}
