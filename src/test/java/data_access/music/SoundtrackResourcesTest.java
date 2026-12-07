package data_access.music;

import org.junit.jupiter.api.Test;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/** Tests that all 25 bundled tracks decode and are distinct. */
class SoundtrackResourcesTest {
    @Test void allTwentyFiveTracksDecodeAndHaveDistinctLoopReadyPcm() throws Exception {
        Set<String> hashes = new HashSet<>();
        for (int i = 1; i <= 25; i++) {
            String id = i == 25 ? "boss" : String.format(Locale.ROOT, "%02d", i);
            var resource = WavTrack.class.getResource("/music/" + id + ".wav");
            assertNotNull(resource, id);
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(resource)) {
                AudioFormat format = audio.getFormat();
                assertEquals(AudioFormat.Encoding.PCM_SIGNED, format.getEncoding());
                assertEquals(16, format.getSampleSizeInBits());
                assertEquals(1, format.getChannels());
                assertFalse(format.isBigEndian());
                assertTrue(audio.getFrameLength() / format.getFrameRate() >= 10, id);
                byte[] pcm = audio.readAllBytes();
                assertEquals(0, pcm[0] | pcm[1], id);
                assertEquals(0, pcm[pcm.length - 2] | pcm[pcm.length - 1], id);
                long power = 0;
                for (int offset = 0; offset < pcm.length; offset += 2) {
                    short sample = (short) ((pcm[offset + 1] << 8) | (pcm[offset] & 255));
                    power += (long) sample * sample;
                }
                assertTrue(power / (pcm.length / 2) > 10000, "Silent track " + id);
                byte[] hash = MessageDigest.getInstance("SHA-256").digest(pcm);
                assertTrue(hashes.add(Base64.getEncoder().encodeToString(hash)), "Duplicate track " + id);
            }
        }
    }
}
