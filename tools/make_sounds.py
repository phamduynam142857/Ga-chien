#!/usr/bin/env python3
"""
Tạo âm thanh cho Gà Chiến bằng tổng hợp (chỉ dùng thư viện chuẩn của Python), ghi vào res/audio/sfx và res/audio/music.
Định dạng bắt buộc của game: WAV PCM 16-bit, mono, 22050 Hz (AudioManager đọc thẳng, không đổi tần số lấy mẫu).

Chạy:  python3 tools/make_sounds.py
Muốn thay bằng âm thanh thật: giữ nguyên tên file và định dạng (hoặc sửa res/data/audio.csv), không cần sửa code.
"""
import math
import os
import random
import struct
import wave

SR = 22050
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "res", "audio")
random.seed(7)


def write(path, samples):
    peak = max(1e-9, max(abs(s) for s in samples))
    scale = min(1.0, 0.92 / peak) if peak > 0.92 else 1.0
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1.0, min(1.0, s * scale)) * 32000)) for s in samples))


def tone(dur, f0, f1=None, kind="sq", vol=0.5, attack=0.003, decay=2.0, duty=0.5):
    n = max(1, int(dur * SR))
    out = []
    phase = 0.0
    a = max(1, int(attack * SR))
    for i in range(n):
        t = i / n
        f = f0 + (f1 - f0) * t if f1 is not None else f0
        phase += f / SR
        ph = phase % 1.0
        if kind == "sq":
            s = 1.0 if ph < duty else -1.0
        elif kind == "tri":
            s = 4.0 * abs(ph - 0.5) - 1.0
        elif kind == "saw":
            s = 2.0 * ph - 1.0
        elif kind == "sine":
            s = math.sin(2 * math.pi * ph)
        else:
            s = random.uniform(-1.0, 1.0)
        env = min(1.0, i / a) * (1.0 - t) ** decay
        out.append(s * vol * env)
    return out


def noise(dur, vol=0.4, decay=2.0):
    return tone(dur, 0, None, "noise", vol, 0.002, decay)


def lowpass(x, a):
    y, out = 0.0, []
    for s in x:
        y += a * (s - y)
        out.append(y)
    return out


def trem(x, rate, depth):
    return [s * (1 - depth + depth * (0.5 + 0.5 * math.sin(2 * math.pi * rate * i / SR))) for i, s in enumerate(x)]


def mix(*parts):
    n = max(len(p) for p in parts)
    out = [0.0] * n
    for p in parts:
        for i, s in enumerate(p):
            out[i] += s
    return out


def cat(*parts):
    out = []
    for p in parts:
        out.extend(p)
    return out


def hz(m):
    return 440.0 * 2 ** ((m - 69) / 12.0)


# ===== HIỆU ỨNG =====

def sfx():
    d = os.path.join(ROOT, "sfx")
    out = {}
    out["shoot_normal"] = tone(0.07, 900, 520, "sq", 0.30, duty=0.25)
    out["shoot_bomb"] = mix(tone(0.15, 260, 110, "sq", 0.35), noise(0.10, 0.2))
    out["shoot_rocket"] = mix(tone(0.20, 400, 1300, "saw", 0.22, decay=1.0), lowpass(noise(0.18, 0.4, 1.0), 0.3))
    out["shoot_lemon"] = tone(0.045, 1500, 1100, "sq", 0.22, duty=0.125)
    out["enemy_die"] = mix(tone(0.14, 520, 120, "sq", 0.32), noise(0.14, 0.22))
    out["boss_die"] = cat(mix(lowpass(noise(0.5, 0.8, 1.2), 0.25), tone(0.5, 200, 50, "saw", 0.4, decay=1.0)),
                          mix(lowpass(noise(0.5, 0.8, 1.2), 0.2), tone(0.5, 150, 40, "saw", 0.4, decay=1.0)),
                          mix(lowpass(noise(0.9, 0.9, 1.0), 0.15), tone(0.9, 110, 30, "saw", 0.5, decay=1.0)))
    out["coin"] = cat(tone(0.05, 1318, None, "sq", 0.26, duty=0.25), tone(0.13, 1760, None, "sq", 0.26, duty=0.25))
    out["heal"] = cat(*[tone(0.075, hz(m), None, "tri", 0.45, decay=1.0) for m in (72, 76, 79, 84)])
    out["powerup"] = tone(0.28, 400, 1700, "sq", 0.26, duty=0.25, decay=0.7)
    out["shield"] = trem(mix(tone(0.4, 600, None, "sine", 0.3, decay=1.0), tone(0.4, 905, None, "sine", 0.22, decay=1.0)), 18, 0.5)
    out["star"] = cat(*[tone(0.06, hz(m), None, "sq", 0.22, duty=0.25) for m in (84, 88, 91, 96)])
    out["player_hit"] = mix(tone(0.22, 190, 60, "sq", 0.42), noise(0.2, 0.28))
    out["player_die"] = cat(tone(0.9, 440, 60, "saw", 0.38, decay=1.0))
    out["level_up"] = cat(*[tone(0.09, hz(m), None, "sq", 0.26, duty=0.25) for m in (72, 76, 79)],
                          tone(0.3, hz(84), None, "sq", 0.28, duty=0.25, decay=1.2))
    out["dash"] = mix(tone(0.16, 300, 1300, "saw", 0.14, decay=1.0), lowpass(noise(0.16, 0.35, 1.0), 0.5))
    out["thunder"] = mix(lowpass(noise(0.9, 0.9, 1.5), 0.12), tone(0.9, 70, 38, "sine", 0.55, decay=1.2))
    out["boss_warning"] = cat(*[tone(0.3, a, b, "sq", 0.28, decay=0.2) for a, b in ((600, 900), (900, 600), (600, 900), (900, 600))])
    out["boss_phase"] = mix(tone(0.55, 120, 420, "saw", 0.3, decay=1.0), lowpass(noise(0.55, 0.5, 1.0), 0.2))
    out["win"] = cat(*[tone(0.12, hz(m), None, "sq", 0.26, duty=0.25) for m in (72, 76, 79, 84)],
                     mix(tone(0.6, hz(84), None, "sq", 0.22, duty=0.25, decay=1.2), tone(0.6, hz(79), None, "sq", 0.18, duty=0.25, decay=1.2)))
    out["lose"] = cat(*[tone(0.24, hz(m), None, "tri", 0.45, decay=0.8) for m in (67, 65, 63)], tone(0.7, hz(60), None, "tri", 0.45, decay=1.0))
    out["ui_move"] = tone(0.025, 1000, None, "sq", 0.18)
    out["ui_click"] = tone(0.055, 700, 1000, "sq", 0.24, duty=0.25)
    out["ui_back"] = tone(0.075, 800, 500, "sq", 0.24)
    out["ui_buy"] = cat(tone(0.05, 1318, None, "sq", 0.24, duty=0.25), tone(0.05, 1760, None, "sq", 0.24, duty=0.25),
                        tone(0.14, 2093, None, "sq", 0.24, duty=0.25))
    out["ui_deny"] = tone(0.16, 110, None, "sq", 0.38)
    out["dialogue"] = tone(0.035, 600, None, "tri", 0.3, decay=1.0)
    out["ending_chime"] = mix(tone(1.6, 880, None, "sine", 0.35, decay=1.5), tone(1.6, 1320, None, "sine", 0.22, decay=1.8), tone(1.6, 1760, None, "sine", 0.12, decay=2.0))
    for name, s in out.items():
        write(os.path.join(d, name + ".wav"), s)
    return list(out)


# ===== NHẠC (chiptune, vòng lặp liền mạch) =====

NOTE = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}


def midi(name):
    n = NOTE[name[0]]
    i = 1
    if i < len(name) and name[i] == "#":
        n += 1
        i += 1
    elif i < len(name) and name[i] == "b":
        n -= 1
        i += 1
    return 12 * (int(name[i:]) + 1) + n


def add(buf, start, dur, freq, kind, vol, decay=1.5, duty=0.5):
    s = int(start * SR)
    seg = tone(dur, freq, None, kind, vol, 0.004, decay, duty)
    for i, v in enumerate(seg):
        if s + i < len(buf):
            buf[s + i] += v


def track(name, bpm, melody, bass, drums, lead_kind="sq", lead_vol=0.2, duty=0.25, bass_kind="tri", bass_vol=0.34, lead_decay=1.2):
    eighth = 60.0 / bpm / 2
    bars = len(melody)
    total = bars * 8 * eighth
    buf = [0.0] * int(total * SR)
    for b in range(bars):
        for k, nm in enumerate(melody[b].split()):
            t = (b * 8 + k) * eighth
            if nm != ".":
                add(buf, t, eighth * 1.6, hz(midi(nm)), lead_kind, lead_vol, lead_decay, duty)
        for k, nm in enumerate(bass[b].split()):
            t = (b * 8 + k) * eighth
            if nm != ".":
                add(buf, t, eighth * 1.1, hz(midi(nm)), bass_kind, bass_vol, 1.0)
        if drums:
            for k in range(8):
                t = (b * 8 + k) * eighth
                step = k  # 0..7: 0 và 4 là phách mạnh
                if drums in ("soft", "hard") and k % 2 == 1:
                    add(buf, t, 0.03, 0, "noise", 0.05 if drums == "soft" else 0.09, 2.0)
                if drums == "hard" and k % 2 == 0:
                    add(buf, t, 0.03, 0, "noise", 0.08, 2.0)
                if drums == "hard" and k in (0, 4):
                    add(buf, t, 0.12, 90, "sine", 0.45, 1.5)
                if drums == "hard" and k in (2, 6):
                    add(buf, t, 0.09, 0, "noise", 0.2, 2.0)
                if drums == "soft" and k in (0, 4):
                    add(buf, t, 0.1, 80, "sine", 0.25, 1.5)
    fade = int(0.01 * SR)
    for i in range(fade):
        buf[-1 - i] *= i / fade
    write(os.path.join(ROOT, "music", name + ".wav"), buf)


def music():
    track("music_menu", 96,
          ["E5 G5 C6 G5 E5 G5 E5 D5", "C5 E5 A5 E5 C5 E5 D5 C5", "A4 C5 F5 C5 A4 C5 G4 A4", "B4 D5 G5 D5 B4 D5 C5 B4",
           "E5 G5 C6 B5 A5 G5 E5 G5", "A5 G5 E5 C5 E5 A5 G5 E5", "F5 A5 C6 A5 F5 E5 D5 C5", "D5 G5 B5 G5 D5 G5 F5 D5"],
          ["C3 C3 G3 C3 C3 G3 C3 G3", "A2 A2 E3 A2 A2 E3 A2 E3", "F2 F2 C3 F2 F2 C3 F2 C3", "G2 G2 D3 G2 G2 D3 G2 D3"] * 2, "soft")
    track("music_battle", 150,
          ["A4 C5 E5 A5 E5 C5 E5 A5", "F4 A4 C5 F5 C5 A4 C5 F5", "G4 C5 E5 G5 E5 C5 E5 G5", "G4 B4 D5 G5 D5 B4 D5 B4",
           "A4 C5 E5 A5 G5 E5 C5 E5", "F5 E5 C5 A4 C5 F5 E5 C5", "D5 G5 B5 G5 D5 B4 D5 G5", "E5 G#5 B5 G#5 E5 B4 G#4 B4"],
          ["A2 A2 A3 A2 A2 A3 A2 A3", "F2 F2 F3 F2 F2 F3 F2 F3", "C3 C3 C4 C3 C3 C4 C3 C4", "G2 G2 G3 G2 G2 G3 G2 G3",
           "A2 A2 A3 A2 A2 A3 A2 A3", "F2 F2 F3 F2 F2 F3 F2 F3", "G2 G2 G3 G2 G2 G3 G2 G3", "E2 E2 E3 E2 E2 E3 E2 E3"], "hard", lead_vol=0.19, bass_kind="saw", bass_vol=0.2)
    track("music_boss", 165,
          ["D5 F5 A5 F5 D5 F5 A5 D6", "Bb4 D5 F5 D5 Bb4 D5 F5 Bb5", "C5 E5 G5 E5 C5 E5 G5 C6", "A4 C#5 E5 C#5 A4 E5 A5 E5",
           "D5 A5 D6 A5 F5 A5 D6 F6", "F5 Bb5 D6 Bb5 F5 D5 Bb4 D5", "G4 Bb4 D5 G5 D5 Bb4 G4 D5", "A4 E5 A5 C#6 A5 E5 C#5 E5"],
          ["D2 D2 D3 D2 D2 D3 D2 D3", "Bb1 Bb1 Bb2 Bb1 Bb1 Bb2 Bb1 Bb2", "C2 C2 C3 C2 C2 C3 C2 C3", "A1 A1 A2 A1 A1 A2 A1 A2",
           "D2 D2 D3 D2 D2 D3 D2 D3", "Bb1 Bb1 Bb2 Bb1 Bb1 Bb2 Bb1 Bb2", "G1 G1 G2 G1 G1 G2 G1 G2", "A1 A1 A2 A1 A1 A2 A1 A2"], "hard",
          lead_kind="saw", lead_vol=0.14, bass_kind="saw", bass_vol=0.22, lead_decay=0.9)
    track("music_shop", 108,
          ["A4 . C5 A4 F5 . C5 .", "D5 . F5 D5 A5 . F5 .", "Bb4 . D5 Bb4 F5 . D5 .", "C5 E5 G5 . E5 C5 G4 .",
           "A4 . C5 A4 F5 . A5 .", "D5 . F5 A5 F5 D5 A4 .", "Bb4 D5 F5 . D5 Bb4 D5 .", "C5 . E5 G5 C6 . G5 ."],
          ["F2 . C3 . F2 . C3 .", "D2 . A2 . D2 . A2 .", "Bb1 . F2 . Bb1 . F2 .", "C2 . G2 . C2 . G2 .",
           "F2 . C3 . F2 . C3 .", "D2 . A2 . D2 . A2 .", "Bb1 . F2 . Bb1 . F2 .", "C2 . G2 . C2 . G2 ."], "soft", lead_vol=0.2, lead_decay=1.8)
    track("music_ending", 66,
          ["A4 C5 E5 A5 E5 C5 E5 C5", "F4 A4 C5 F5 C5 A4 C5 A4", "C5 E5 G5 C6 G5 E5 G5 E5", "G4 B4 D5 G5 D5 B4 D5 B4"],
          ["A2 . . . E3 . . .", "F2 . . . C3 . . .", "C3 . . . G3 . . .", "G2 . . . D3 . . ."], None,
          lead_kind="sine", lead_vol=0.3, bass_kind="sine", bass_vol=0.3, lead_decay=1.6)


if __name__ == "__main__":
    names = sfx()
    music()
    print("Đã tạo %d hiệu ứng và 5 bài nhạc trong %s" % (len(names), os.path.normpath(ROOT)))
