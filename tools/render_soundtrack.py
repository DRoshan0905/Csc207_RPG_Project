"""Render the original battle scores to bundled, loop-ready PCM WAVs.

Development tool only. Run with Python 3 and NumPy; the game needs neither.
Pitches use scale degrees, so melody, bass, and harmony share the same mode.
"""
from pathlib import Path
import wave

import numpy as np


RATE = 22050
DEST = Path(__file__).resolve().parents[1] / "src/main/resources/music"
MODES = {
    "major": (0, 2, 4, 5, 7, 9, 11),
    "dorian": (0, 2, 3, 5, 7, 9, 10),
    "minor": (0, 2, 3, 5, 7, 8, 10),
    "phrygian": (0, 1, 3, 5, 7, 8, 10),
    "lydian": (0, 2, 4, 6, 7, 9, 11),
}
# Filename, tempo, tonic (MIDI), mode, lead voice, four-bar harmony, two-bar hook.
SCORES = [
    ("01", 112, 62, "major", "reed", "0344", "02475432"),
    ("02", 96, 59, "minor", "bell", "0524", "42032104"),
    ("03", 118, 64, "phrygian", "pluck", "0103", "01431042"),
    ("04", 88, 57, "minor", "flute", "0543", "65320214"),
    ("05", 108, 65, "lydian", "bell", "0134", "03467642"),
    ("06", 92, 61, "dorian", "flute", "0354", "24654210"),
    ("07", 115, 67, "major", "bell", "0534", "74245432"),
    ("08", 98, 62, "minor", "bell", "0324", "53021465"),
    ("09", 122, 60, "minor", "reed", "0340", "02045642"),
    ("10", 94, 55, "phrygian", "pluck", "0104", "10143210"),
    ("11", 116, 65, "major", "flute", "0314", "02465742"),
    ("12", 90, 62, "dorian", "pluck", "0353", "43206420"),
    ("13", 124, 67, "lydian", "reed", "0143", "23467542"),
    ("14", 102, 59, "dorian", "bell", "0531", "64231042"),
    ("15", 114, 60, "major", "pluck", "0345", "42024754"),
    ("16", 89, 56, "minor", "bell", "0523", "64202143"),
    ("17", 106, 62, "dorian", "reed", "0134", "03424310"),
    ("18", 92, 57, "phrygian", "flute", "0310", "41032101"),
    ("19", 120, 65, "major", "pluck", "0434", "45742420"),
    ("20", 86, 58, "minor", "flute", "0504", "75243210"),
    ("21", 111, 64, "dorian", "flute", "0354", "24675320"),
    ("22", 100, 60, "minor", "reed", "0532", "32104532"),
    ("23", 126, 62, "major", "bell", "0414", "04765424"),
    ("24", 96, 55, "phrygian", "reed", "0140", "10435310"),
    ("boss", 136, 52, "phrygian", "brass", "0104", "01041063"),
]
RHYTHMS = [
    (0, .75, 1.5, 3), (0, 1, 2.5, 3.25), (.5, 1, 2, 3),
]


def pitch(tonic, scale, degree):
    octave, index = divmod(degree, 7)
    return 440 * 2 ** ((tonic + 12 * octave + scale[index] - 69) / 12)


def voice(kind, freq, t):
    phase = 2 * np.pi * freq * t
    fundamental = np.sin(phase)
    if kind == "bell":
        return fundamental + .4 * np.sin(phase * 2.01) * np.exp(-6 * t)
    if kind == "pluck":
        return fundamental + .32 * np.sin(3 * phase) * np.exp(-9 * t)
    if kind == "reed":
        return fundamental + .29 * np.sin(3 * phase) + .12 * np.sin(5 * phase)
    if kind == "brass":
        return fundamental + .55 * np.sin(2 * phase) + .28 * np.sin(3 * phase)
    if kind == "flute":
        return np.sin(phase + .035 * np.sin(2 * np.pi * 5 * t))
    return fundamental + .18 * np.sin(2 * phase)


def render(score, index):
    name, bpm, tonic, mode, lead, harmony, hook = score
    boss = name == "boss"
    beat = 60 / bpm
    mix = np.zeros(round(32 * beat * RATE))
    rng = np.random.default_rng(index)
    scale = MODES[mode]

    def note(start, length, degree, kind, gain):
        offset = round(start * beat * RATE)
        size = min(round(length * beat * RATE), len(mix) - offset)
        t = np.arange(size) / RATE
        attack = .045 if kind == "pad" else .009
        envelope = np.minimum(1, t / attack) * np.minimum(1, (size - 1 - np.arange(size)) / (RATE * .045))
        if kind in ("bell", "pluck"):
            envelope *= np.exp(-2.7 * t)
        mix[offset:offset + size] += gain * envelope * voice(kind, pitch(tonic, scale, degree), t)

    def drum(start, low):
        offset = round(start * beat * RATE)
        t = np.arange(min(round(.18 * RATE), len(mix) - offset)) / RATE
        if low:
            sound = np.sin(2 * np.pi * (48 * t + 1.5 * (1 - np.exp(-28 * t)))) * np.exp(-24 * t)
        else:
            sound = rng.uniform(-1, 1, len(t)) * np.exp(-60 * t)
        mix[offset:offset + len(t)] += (.19 if low else .06) * sound * np.minimum(1, t / .002)

    for bar in range(8):
        start = bar * 4
        root = int(harmony[bar % 4])
        for interval in (0, 2, 4):
            note(start, 3.9, root + interval - 7, "pad", .055)
        for step in range(4):
            note(start + step, .72, root - 14 + (4 if step == 3 else 0), "bass", .17)
            drum(start + step, step % 2 == 0)
        rhythm = RHYTHMS[index % len(RHYTHMS)]
        for step, when in enumerate(rhythm):
            degree = int(hook[bar % 2 * 4 + step])
            answer = 2 if bar in (4, 5) else 0
            if bar == 7 and step == 3:
                degree = 0
            note(start + when, .65, degree + answer, lead, .26)
        if boss:
            for step in range(8):
                note(start + step / 2, .29, root - 7 + (1 if step % 4 == 3 else 0), "brass", .13)
        else:
            for step in (0, 1, 2, 3):
                note(start + step + .5, .34, root + (0, 2, 4, 2)[step], "pluck", .075)

    # Leave headroom for battle effects and meet the loop boundary at zero.
    mix *= .34 / np.max(np.abs(mix))
    fade = round(.008 * RATE)
    mix[-fade:] *= np.linspace(1, 0, fade)
    with wave.open(str(DEST / (name + ".wav")), "wb") as out:
        out.setparams((1, 2, RATE, len(mix), "NONE", ""))
        out.writeframes(np.rint(mix * 32767).astype("<i2").tobytes())


if __name__ == "__main__":
    DEST.mkdir(parents=True, exist_ok=True)
    for index, score in enumerate(SCORES):
        render(score, index)
