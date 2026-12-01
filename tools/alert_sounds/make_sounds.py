"""Generates the alert signals in app/src/main/res/raw (wayfinder alerts 04): own sounds, no licence questions.

alert_fault.wav     — three 2.3 kHz pulses (150 ms on, 100 ms off), the "Неисправность" signal.
alert_attention.wav — two quiet, short 2.3 kHz pulses (same proven speaker range as the fault signal), with soft fades.

Run: python3 tools/alert_sounds/make_sounds.py
"""
import math
import os
import struct
import wave

RATE = 22050
OUT = os.path.join(os.path.dirname(__file__), "..", "..", "app", "src", "main", "res", "raw")


def tone(freq, ms, volume, fade_ms=8, harmonics=((1, 1.0),)):
    n = int(RATE * ms / 1000)
    fade = int(RATE * fade_ms / 1000)
    out = []
    for i in range(n):
        env = min(1.0, i / fade if fade else 1.0, (n - i) / fade if fade else 1.0)
        v = sum(a * math.sin(2 * math.pi * freq * k * i / RATE) for k, a in harmonics)
        out.append(volume * env * v)
    return out


def chime(freq, ms, volume, decay=2.4):
    # Pure, softly struck tone. Both attack and release reach zero smoothly, preventing clicks.
    n = int(RATE * ms / 1000)
    attack = int(RATE * 0.012)
    release = int(RATE * 0.045)
    out = []
    for i in range(n):
        t = i / RATE
        attack_env = math.sin(0.5 * math.pi * min(1.0, i / attack)) ** 2
        release_start = max(0, n - release)
        if i >= release_start:
            x = min(1.0, (i - release_start) / release)
            release_env = 0.5 * (1.0 + math.cos(math.pi * x))
        else:
            release_env = 1.0
        env = attack_env * math.exp(-decay * t) * release_env
        # A nearly pure sine keeps the chime clear on small car speakers.
        v = math.sin(2 * math.pi * freq * t) + 0.035 * math.sin(2 * math.pi * 2 * freq * t)
        out.append(volume * env * v / 1.035)
    return out


def silence(ms):
    return [0.0] * int(RATE * ms / 1000)


def write(name, samples):
    path = os.path.join(OUT, name)
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1.0, min(1.0, s)) * 32767)) for s in samples))
    print(path, len(samples) / RATE, "s")


fault = []
for _ in range(3):
    fault += tone(2300, 150, 0.85, harmonics=((1, 0.8), (3, 0.2))) + silence(100)
write("alert_fault.wav", fault)

# Two quiet pulses at the same frequency as the proven fault signal. This avoids
# the low two-note chime that some small automotive speakers reproduce harshly.
attention = tone(2300, 105, 0.22, fade_ms=12) + silence(75) + tone(2300, 105, 0.22, fade_ms=12)
write("alert_attention.wav", attention)
