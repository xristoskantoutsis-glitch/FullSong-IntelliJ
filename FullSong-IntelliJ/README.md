# Midnight Circuit - FullSong

An original electronic instrumental in A minor at 100 BPM.
The song is 2 minutes and 1.2 seconds long and includes an intro, two verses,
choruses, a bridge, a final chorus, and an outro. It is synthesized with the
Java Sound API without external libraries.

## IntelliJ IDEA

1. Extract the entire ZIP archive.
2. In IntelliJ IDEA, select **File > Open** and choose the `FullSong-IntelliJ` folder.
3. If prompted for a JDK, choose JDK 17 or 21 (**File > Project Structure > Project > SDK**).
4. Open `src/FullSong.java` and click the green Run button next to `main`,
   or select the included `FullSong` run configuration.
5. The program saves `FullSong.wav` and then plays the song. With the included
   run configuration, the WAV is saved in the project folder. If an audio
   device is unavailable, open the WAV in a media player.

## Terminal

From the `FullSong-IntelliJ` project folder:

```sh
javac -encoding UTF-8 -d out src/FullSong.java
java -cp out FullSong
```

To create the WAV without playing it:

```sh
java -cp out FullSong --wav-only
```

To specify an output file:

```sh
java -cp out FullSong --wav-only --output=MySong.wav
```

## Changing the code

- `BPM` controls the tempo.
- `INTRO`, `VERSE`, `CHORUS`, `BRIDGE_MELODY`, and `OUTRO` contain melodies as MIDI note numbers.
- `CHORDS`, `ROOTS`, and `PROGRESSION` define chords and bass notes.
- `tone`, `kick`, `snare`, and `hat` generate instrument and percussion sounds.
- Each melody row contains eight half-beat slots. `-1` holds the previous note; `0` is a rest.
- If you change the number of bars, update `BARS` and the position of the final chord.

The generated WAV uses mono 16-bit PCM at 44.1 kHz.
