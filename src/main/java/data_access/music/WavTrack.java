package data_access.music;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.FileNotFoundException;
import java.net.URL;

/** A bundled WAV soundtrack opened with Java Sound and looped until closed. */
final class WavTrack implements LoopingTrack {
    private final Clip clip;

    private WavTrack(Clip clip) {
        this.clip = clip;
    }

    static WavTrack open(String track) throws Exception {
        URL resource = WavTrack.class.getResource("/music/" + track + ".wav");
        if (resource == null) {
            throw new FileNotFoundException("Missing battle music: " + track);
        }
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(resource)) {
            Clip clip = AudioSystem.getClip();
            try {
                clip.open(audio);
                return new WavTrack(clip);
            } catch (Exception failure) {
                clip.close();
                throw failure;
            }
        }
    }

    @Override
    public void start() {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    @Override
    public void close() {
        clip.close();
    }
}
