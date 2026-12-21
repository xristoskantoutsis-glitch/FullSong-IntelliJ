# Midnight Circuit - FullSong

An original electronic instrumental synthesized in Java with melody, chords,
bass, and drums. The program renders a 100 BPM song to a WAV file and can
also play it using the Java Sound API. No external libraries are required.

## Getting started

Install JDK 17 or 21, then run these commands from the `FullSong-IntelliJ`
folder:

```sh
javac -encoding UTF-8 -d out src/FullSong.java
java -cp out FullSong
```

The program writes `FullSong.wav` to the current working directory before
playing it. To render without playback, add `--wav-only`. To choose another
output file, add `--output=MySong.wav`.

For IntelliJ IDEA setup, more command examples, and details on changing the
music, see the [project README](FullSong-IntelliJ/README.md).
