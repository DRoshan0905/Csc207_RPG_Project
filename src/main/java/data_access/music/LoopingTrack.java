package data_access.music;

/** A loaded audio resource, owned by the playback worker. */
interface LoopingTrack extends AutoCloseable {
    void start();
    @Override void close();
}
