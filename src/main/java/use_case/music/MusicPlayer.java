package use_case.music;

/** Output port for one looping battle score. */
public interface MusicPlayer extends AutoCloseable {
    void play(String track);
    void stop();
    @Override void close();
}
