import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Random;

/** Original instrumental song, synthesized with the standard Java Sound API. */
public class FullSong {
    static final int SR = 44100;
    static final int BPM = 100;
    static final double BEAT = 60.0 / BPM;
    static final int BARS = 50;
    static final double TAIL = 1.2;
    static final int SAMPLES = (int) ((BARS * 4 * BEAT + TAIL) * SR);
    static final double[] mix = new double[SAMPLES];
    static final Random random = new Random(42);

    // MIDI note numbers: C4=60, A4=69. A minor / C major.
    static final int[][] CHORDS = {
            {57, 60, 64}, // Am
            {53, 57, 60}, // F
            {55, 60, 64}, // C
            {55, 59, 62}, // G
            {53, 57, 62}, // Dm
            {56, 59, 64}  // E major
    };
    static final int[] ROOTS = {45, 41, 36, 43, 38, 40};
    static final int[] PROGRESSION = {0, 1, 2, 3};
    static final int[] BRIDGE = {4, 1, 0, 5};

    // Each row is a bar. Each cell represents half a beat.
    // -1 = hold previous note; 0 = rest.
    static final int[][] INTRO = {
            {64,-1,-1,-1,69,-1,-1,-1},
            {69,-1,67,-1,65,-1,-1,-1},
            {64,-1,-1,-1,67,-1,72,-1},
            {71,-1,67,-1,62,-1,-1,0}
    };
    static final int[][] VERSE = {
            {69,-1,72,71,69,-1,64,-1},
            {65,-1,69,-1,67,65,64,-1},
            {64,-1,67,69,72,-1,67,-1},
            {71,-1,69,67,62,-1,-1,0},
            {64,69,72,-1,71,69,64,-1},
            {65,-1,69,72,69,-1,65,-1},
            {67,64,67,72,76,-1,72,-1},
            {74,-1,71,-1,67,-1,-1,0}
    };
    static final int[][] CHORUS = {
            {76,-1,76,74,72,-1,69,-1},
            {72,-1,77,-1,76,72,69,-1},
            {76,-1,79,-1,76,74,72,-1},
            {74,-1,71,72,74,-1,-1,0},
            {76,-1,81,-1,79,76,72,-1},
            {77,-1,76,72,69,-1,72,-1},
            {76,74,72,67,72,-1,76,-1},
            {74,-1,71,-1,69,-1,67,-1}
    };
    static final int[][] BRIDGE_MELODY = {
            {65,-1,-1,-1,69,-1,74,-1},
            {72,-1,-1,-1,69,-1,65,-1},
            {64,-1,69,-1,72,-1,76,-1},
            {76,-1,74,-1,71,-1,68,-1}
    };
    static final int[][] OUTRO = {
            {69,-1,72,-1,76,-1,72,-1},
            {69,-1,-1,-1,-1,-1,-1,-1}
    };

    public static void main(String[] args) throws Exception {
        boolean wavOnly = false;
        File output = new File("FullSong.wav");
        for (String arg : args) {
            if (arg.equals("--wav-only")) wavOnly = true;
            else if (arg.startsWith("--output=")) output = new File(arg.substring(9));
            else throw new IllegalArgumentException("Unknown argument: " + arg);
        }
        System.out.println("Rendering: Midnight Circuit");
        int bar = 0;
        bar = section(bar, INTRO, PROGRESSION, 0);
        bar = section(bar, VERSE, PROGRESSION, 1);
        bar = section(bar, CHORUS, PROGRESSION, 2);
        bar = section(bar, VERSE, PROGRESSION, 1);
        bar = section(bar, CHORUS, PROGRESSION, 2);
        bar = section(bar, BRIDGE_MELODY, BRIDGE, 0);
        bar = section(bar, CHORUS, PROGRESSION, 3);
        bar = section(bar, OUTRO, new int[]{0, 0}, 0);
        if (bar != BARS) throw new IllegalStateException("Incorrect song length");
        for (int note : CHORDS[0]) tone(note, 199, 2.8, 0.045, false);
        tone(45, 199, 2.8, 0.10, false);

        byte[] pcm = toPcm();
        AudioFormat format = new AudioFormat(SR, 16, 1, true, false);
        try (AudioInputStream audio = new AudioInputStream(
                new ByteArrayInputStream(pcm), format, pcm.length / 2)) {
            AudioSystem.write(audio, AudioFileFormat.Type.WAVE, output);
        }
        System.out.printf("WAV saved: %s (%.1f seconds)%n", output.getAbsolutePath(), SAMPLES / (double) SR);
        if (!wavOnly) {
            try {
                play(pcm, format);
            } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
                System.out.println("Audio playback unavailable. Open the saved WAV instead.");
                System.out.println(e.getMessage());
            }
        }
    }

    static int section(int firstBar, int[][] melody, int[] progression, int energy) {
        for (int b = 0; b < melody.length; b++) {
            double start = (firstBar + b) * 4.0;
            int chord = progression[b % progression.length];
            int[] notes = melody[b];
            for (int i = 0; i < notes.length; ) {
                int next = i + 1;
                while (next < notes.length && notes[next] == -1) next++;
                if (notes[i] > 0) {
                    double length = (next - i) * 0.5;
                    tone(notes[i], start + i * 0.5, length * 0.94,
                            energy >= 2 ? 0.26 : 0.21, true);
                    if (energy == 3) tone(notes[i] - 12, start + i * 0.5, length * 0.9, 0.065, true);
                }
                i = next;
            }
            for (int n : CHORDS[chord]) tone(n, start, 3.95, 0.065, false);
            for (int i = 0; i < 8; i++) {
                int n = CHORDS[chord][i % 3] + 12;
                tone(n, start + i * 0.5, 0.38, energy == 0 ? 0.065 : 0.04, false);
            }
            if (energy == 0) {
                tone(ROOTS[chord], start, 3.8, 0.14, false);
            } else {
                for (int beat = 0; beat < 4; beat++) {
                    tone(ROOTS[chord] + (beat == 3 && energy >= 2 ? 12 : 0),
                            start + beat, 0.82, 0.21, false);
                    if (beat % 2 == 0 || energy >= 2) kick(start + beat);
                    if (beat % 2 == 1) snare(start + beat);
                    hat(start + beat, 0.065);
                    hat(start + beat + 0.5, 0.04);
                }
            }
        }
        return firstBar + melody.length;
    }

    static double hz(int midi) { return 440 * Math.pow(2, (midi - 69) / 12.0); }
    static int sampleAt(double beat) { return (int) Math.round(beat * BEAT * SR); }

    static void tone(int note, double beat, double length, double volume, boolean lead) {
        int start = sampleAt(beat), count = sampleAt(length);
        double frequency = hz(note);
        for (int i = 0; i < count && start + i < SAMPLES; i++) {
            double t = i / (double) SR;
            double phase = 2 * Math.PI * frequency * t;
            if (lead) phase += 0.35 * Math.sin(2 * Math.PI * 5.2 * t);
            double wave = Math.sin(phase) + 0.25 * Math.sin(2 * phase)
                    + (lead ? 0.12 : 0.045) * Math.sin(3 * phase);
            double attack = Math.min(1, t / (lead ? 0.012 : 0.035));
            double release = Math.min(1, (count - 1 - i) / (SR * 0.055));
            mix[start + i] += wave * volume * attack * release * (0.72 + 0.28 * Math.exp(-2 * t));
        }
    }

    static void kick(double beat) {
        int start = sampleAt(beat);
        for (int i = 0; i < SR * 0.28 && start + i < SAMPLES; i++) {
            double t = i / (double) SR;
            double phase = 2 * Math.PI * (44 * t + 85 * (1 - Math.exp(-25 * t)) / 25);
            mix[start + i] += Math.sin(phase) * Math.exp(-15 * t) * 0.53;
        }
    }

    static void snare(double beat) {
        int start = sampleAt(beat);
        for (int i = 0; i < SR * 0.18 && start + i < SAMPLES; i++) {
            double t = i / (double) SR;
            double noise = random.nextDouble() * 2 - 1;
            mix[start + i] += (0.8 * noise + 0.2 * Math.sin(2 * Math.PI * 180 * t))
                    * Math.exp(-25 * t) * Math.min(1, t / 0.002) * 0.29;
        }
    }

    static void hat(double beat, double volume) {
        int start = sampleAt(beat);
        double previous = 0;
        for (int i = 0; i < SR * 0.07 && start + i < SAMPLES; i++) {
            double t = i / (double) SR;
            double noise = random.nextDouble() * 2 - 1;
            mix[start + i] += (noise - previous) * Math.exp(-75 * t) * volume;
            previous = noise;
        }
    }

    static byte[] toPcm() {
        double peak = 0;
        for (double value : mix) peak = Math.max(peak, Math.abs(value));
        double gain = peak > 0 ? 0.92 / peak : 1;
        byte[] pcm = new byte[SAMPLES * 2];
        for (int i = 0; i < SAMPLES; i++) {
            double fade = Math.min(1, (SAMPLES - 1 - i) / (SR * 0.6));
            short s = (short) Math.round(mix[i] * gain * fade * Short.MAX_VALUE);
            pcm[2 * i] = (byte) s;
            pcm[2 * i + 1] = (byte) (s >> 8);
        }
        return pcm;
    }

    static void play(byte[] pcm, AudioFormat format) throws LineUnavailableException {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            for (int offset = 0; offset < pcm.length; ) {
                int written = line.write(pcm, offset, Math.min(8192, pcm.length - offset));
                if (written <= 0) throw new IllegalArgumentException("Audio output stopped.");
                offset += written;
            }
            line.drain();
        }
    }
}
