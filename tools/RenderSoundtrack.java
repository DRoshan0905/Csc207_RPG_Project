import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Standalone Java 11 source-file tool. See tools/README.md for invocation. */
public final class RenderSoundtrack {
    private static final int RATE = 22050;
    private static final double[][] RHYTHMS = {
        {0, .75, 1.5, 3}, {0, 1, 2.5, 3.25}, {.5, 1, 2, 3}
    };

    private static final class Score {
        final String name, lead, harmony, hook;
        final int bpm, tonic;
        final int[] scale;

        Score(String name, int bpm, int tonic, String mode, String lead, String harmony, String hook) {
            this.name = name;
            this.bpm = bpm;
            this.tonic = tonic;
            this.lead = lead;
            this.harmony = harmony;
            this.hook = hook;
            switch (mode) {
                case "major": scale = new int[]{0, 2, 4, 5, 7, 9, 11}; break;
                case "minor": scale = new int[]{0, 2, 3, 5, 7, 8, 10}; break;
                case "dorian": scale = new int[]{0, 2, 3, 5, 7, 9, 10}; break;
                case "phrygian": scale = new int[]{0, 1, 3, 5, 7, 8, 10}; break;
                case "lydian": scale = new int[]{0, 2, 4, 6, 7, 9, 11}; break;
                default: throw new IllegalArgumentException(mode);
            }
        }
    }

    // File, tempo, MIDI tonic, mode, lead voice, chord roots, melodic hook.
    private static final Score[] SCORES = {
        new Score("01", 112, 62, "major", "reed", "0344", "02475432"),
        new Score("02", 96, 59, "minor", "bell", "0524", "42032104"),
        new Score("03", 118, 64, "phrygian", "pluck", "0103", "01431042"),
        new Score("04", 88, 57, "minor", "flute", "0543", "65320214"),
        new Score("05", 108, 65, "lydian", "bell", "0134", "03467642"),
        new Score("06", 92, 61, "dorian", "flute", "0354", "24654210"),
        new Score("07", 115, 67, "major", "bell", "0534", "74245432"),
        new Score("08", 98, 62, "minor", "bell", "0324", "53021465"),
        new Score("09", 122, 60, "minor", "reed", "0340", "02045642"),
        new Score("10", 94, 55, "phrygian", "pluck", "0104", "10143210"),
        new Score("11", 116, 65, "major", "flute", "0314", "02465742"),
        new Score("12", 90, 62, "dorian", "pluck", "0353", "43206420"),
        new Score("13", 124, 67, "lydian", "reed", "0143", "23467542"),
        new Score("14", 102, 59, "dorian", "bell", "0531", "64231042"),
        new Score("15", 114, 60, "major", "pluck", "0345", "42024754"),
        new Score("16", 89, 56, "minor", "bell", "0523", "64202143"),
        new Score("17", 106, 62, "dorian", "reed", "0134", "03424310"),
        new Score("18", 92, 57, "phrygian", "flute", "0310", "41032101"),
        new Score("19", 120, 65, "major", "pluck", "0434", "45742420"),
        new Score("20", 86, 58, "minor", "flute", "0504", "75243210"),
        new Score("21", 111, 64, "dorian", "flute", "0354", "24675320"),
        new Score("22", 100, 60, "minor", "reed", "0532", "32104532"),
        new Score("23", 126, 62, "major", "bell", "0414", "04765424"),
        new Score("24", 96, 55, "phrygian", "reed", "0140", "10435310"),
        new Score("boss", 136, 52, "phrygian", "brass", "0104", "01041063")
    };

    private final Score score;
    private final Random noise;
    private final double beat;
    private final double[] mix;

    private RenderSoundtrack(Score score, int index) {
        this.score = score;
        noise = new Random(index);
        beat = 60.0 / score.bpm;
        mix = new double[frames(32)];
    }

    private int frames(double beats) {
        return (int) Math.rint(beats * beat * RATE);
    }

    private static double voice(String instrument, double phase, double t) {
        double fundamental = Math.sin(phase);
        switch (instrument) {
            case "bell": return fundamental + .4 * Math.sin(2.01 * phase) * Math.exp(-6 * t);
            case "pluck": return fundamental + .32 * Math.sin(3 * phase) * Math.exp(-9 * t);
            case "reed": return fundamental + .29 * Math.sin(3 * phase) + .12 * Math.sin(5 * phase);
            case "brass": return fundamental + .55 * Math.sin(2 * phase) + .28 * Math.sin(3 * phase);
            case "flute": return Math.sin(phase + .035 * Math.sin(2 * Math.PI * 5 * t));
            default: return fundamental + .18 * Math.sin(2 * phase);
        }
    }

    private void note(double start, double length, int degree, String instrument, double gain) {
        int offset = frames(start);
        int size = Math.min(frames(length), mix.length - offset);
        int midi = score.tonic + 12 * Math.floorDiv(degree, 7) + score.scale[Math.floorMod(degree, 7)];
        double frequency = 440 * Math.pow(2, (midi - 69) / 12.0);
        double attack = instrument.equals("pad") ? .045 : .009;
        for (int i = 0; i < size; i++) {
            double t = (double) i / RATE;
            double envelope = Math.min(1, t / attack) * Math.min(1, (size - 1 - i) / (RATE * .045));
            if (instrument.equals("bell") || instrument.equals("pluck")) envelope *= Math.exp(-2.7 * t);
            mix[offset + i] += gain * envelope * voice(instrument, 2 * Math.PI * frequency * t, t);
        }
    }

    private void drum(double start, boolean kick) {
        int offset = frames(start);
        int size = Math.min((int) Math.rint(.18 * RATE), mix.length - offset);
        for (int i = 0; i < size; i++) {
            double t = (double) i / RATE;
            double sound = kick
                    ? .19 * Math.sin(2 * Math.PI * (48 * t + 1.5 * (1 - Math.exp(-28 * t)))) * Math.exp(-24 * t)
                    : .06 * (2 * noise.nextDouble() - 1) * Math.exp(-60 * t);
            mix[offset + i] += sound * Math.min(1, t / .002);
        }
    }

    private void arrange(double[] rhythm) {
        for (int bar = 0; bar < 8; bar++) {
            int start = bar * 4;
            int root = score.harmony.charAt(bar % 4) - '0';
            for (int interval : new int[]{0, 2, 4}) note(start, 3.9, root + interval - 7, "pad", .055);
            for (int step = 0; step < 4; step++) {
                note(start + step, .72, root - 14 + (step == 3 ? 4 : 0), "bass", .17);
                drum(start + step, step % 2 == 0);
                int degree = score.hook.charAt(bar % 2 * 4 + step) - '0';
                if (bar == 4 || bar == 5) degree += 2;
                if (bar == 7 && step == 3) degree = 0;
                note(start + rhythm[step], .65, degree, score.lead, .26);
            }
            if (score.name.equals("boss")) {
                for (int step = 0; step < 8; step++)
                    note(start + step / 2.0, .29, root - 7 + (step % 4 == 3 ? 1 : 0), "brass", .13);
            } else {
                int[] pattern = {0, 2, 4, 2};
                for (int step = 0; step < 4; step++)
                    note(start + step + .5, .34, root + pattern[step], "pluck", .075);
            }
        }
    }

    private void write(Path file) throws IOException {
        double peak = 0;
        for (double sample : mix) peak = Math.max(peak, Math.abs(sample));
        int fade = (int) Math.rint(.008 * RATE);
        byte[] pcm = new byte[mix.length * 2];
        for (int i = 0; i < mix.length; i++) {
            double tail = Math.min(1, (mix.length - 1 - i) / (double) (fade - 1));
            int sample = (int) Math.rint(mix[i] * (.34 / peak) * tail * 32767);
            pcm[2 * i] = (byte) sample;
            pcm[2 * i + 1] = (byte) (sample >> 8);
        }
        var format = new AudioFormat(RATE, 16, 1, true, false);
        try (var audio = new AudioInputStream(new ByteArrayInputStream(pcm), format, mix.length)) {
            AudioSystem.write(audio, AudioFileFormat.Type.WAVE, file.toFile());
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 1) throw new IllegalArgumentException("Usage: java tools/RenderSoundtrack.java [directory]");
        Path directory = Path.of(args.length == 1 ? args[0] : "target/rendered-soundtrack");
        Files.createDirectories(directory);
        for (int i = 0; i < SCORES.length; i++) {
            Score score = SCORES[i];
            var renderer = new RenderSoundtrack(score, i);
            renderer.arrange(RHYTHMS[i % RHYTHMS.length]);
            renderer.write(directory.resolve(score.name + ".wav"));
        }
    }
}
