# Midnight Circuit — FullSong

Πρωτότυπο instrumental ηλεκτρονικής μουσικής σε Λα ελάσσονα, 100 BPM.
Διάρκεια: 2:01,2. Περιέχει εισαγωγή, δύο στροφές, ρεφρέν, γέφυρα,
τελικό ρεφρέν και κατακλείδα. Συντίθεται με Java Sound χωρίς βιβλιοθήκες.

## IntelliJ IDEA
1. Αποσυμπίεσε ολόκληρο το ZIP.
2. Άνοιξε IntelliJ IDEA → File → Open και επίλεξε τον φάκελο FullSong-IntelliJ.
3. Αν ζητηθεί JDK, επίλεξε JDK 17 ή 21 (File → Project Structure → Project → SDK).
4. Άνοιξε src/FullSong.java και πάτησε το πράσινο Run δίπλα στη main,
   ή επίλεξε το έτοιμο run configuration FullSong.
5. Το πρόγραμμα αποθηκεύει FullSong.wav και έπειτα παίζει το τραγούδι.
   Το WAV βρίσκεται στον φάκελο του project, αν χρησιμοποιείς το έτοιμο configuration.
   Αν η συσκευή ήχου δεν είναι διαθέσιμη, άνοιξε το WAV με έναν media player.

## Τερματικό (μέσα στον φάκελο του project)
```sh
javac -encoding UTF-8 -d out src/FullSong.java
java -cp out FullSong
```
Μόνο δημιουργία WAV, χωρίς αναπαραγωγή:
```sh
java -cp out FullSong --wav-only
```
Προαιρετική ονομασία αρχείου: `java -cp out FullSong --wav-only --output=MySong.wav`

## Αλλαγές στον κώδικα
- BPM: ταχύτητα.
- INTRO, VERSE, CHORUS, BRIDGE_MELODY, OUTRO: μελωδίες με αριθμούς MIDI.
- CHORDS, ROOTS, PROGRESSION: συγχορδίες και μπάσο.
- tone, kick, snare, hat: ηχόχρωμα και κρουστά.
- Κάθε γραμμή μελωδίας έχει οκτώ μισούς χρόνους. -1 κρατά την προηγούμενη νότα, 0 είναι παύση.
- Αν αλλάξεις τον αριθμό μέτρων, ενημέρωσε BARS και τη θέση της τελευταίας συγχορδίας.

WAV: PCM, mono, 44.1 kHz, 16-bit. Το αρχείο ήχου δημιουργείται κατά την εκτέλεση.
