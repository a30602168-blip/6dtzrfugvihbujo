import numpy as np, subprocess, os, sys, wave
from scipy import signal

SR = 44100
OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)

def t_axis(dur):
    return np.arange(int(SR * dur)) / SR

def lowpass(x, fc, order=4):
    b, a = signal.butter(order, fc / (SR / 2), "low")
    return signal.lfilter(b, a, x)

def highpass(x, fc, order=2):
    b, a = signal.butter(order, fc / (SR / 2), "high")
    return signal.lfilter(b, a, x)

def bandpass(x, f1, f2, order=2):
    b, a = signal.butter(order, [f1 / (SR / 2), f2 / (SR / 2)], "band")
    return signal.lfilter(b, a, x)

def formant(x, fc, q):
    b, a = signal.iirpeak(fc / (SR / 2), q)
    return signal.lfilter(b, a, x)

def reverb(x, rt=1.6, mix=0.28, seed=1):
    r = np.random.default_rng(seed)
    n = int(SR * rt)
    ir = r.standard_normal(n) * np.exp(-np.arange(n) / (SR * rt / 5.5))
    ir = lowpass(ir, 3500)
    ir[0] = 0
    wet = signal.fftconvolve(x, ir)[: len(x)]
    wet /= (np.max(np.abs(wet)) + 1e-9)
    return (1 - mix) * x + mix * wet * np.max(np.abs(x))

def env_adsr(n, a, d, s, r_, sr=SR):
    e = np.ones(n) * s
    na, nd, nr = int(a * sr), int(d * sr), int(r_ * sr)
    e[:na] = np.linspace(0, 1, max(na, 1))
    e[na:na + nd] = np.linspace(1, s, max(nd, 1))[: max(0, n - na)]
    if nr > 0:
        e[-nr:] *= np.linspace(1, 0, nr)
    return e

def normalize(x, peak=0.92):
    x = x - np.mean(x)
    m = np.max(np.abs(x)) + 1e-9
    return x / m * peak

def save(name, x):
    x = normalize(x)
    wav = f"{OUT}/_{name}.wav"
    with wave.open(wav, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes())
    ogg = f"{OUT}/{name}.ogg"
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-ac", "1", "-c:a", "libvorbis", "-q:a", "5", ogg], check=True)
    os.remove(wav)
    print("ok", name, round(len(x) / SR, 2), "s")

def roar_core(dur, seed, f_start, f_peak, f_end, peak_at=0.28, rough=1.0, tremolo=36.0):
    r = np.random.default_rng(seed)
    n = int(SR * dur)
    t = np.arange(n) / SR
    u = t / dur
    # Grundfrequenz-Verlauf: Anstieg -> Peak -> Abfall
    f0 = np.where(u < peak_at,
                  f_start + (f_peak - f_start) * np.sin(u / peak_at * np.pi / 2) ** 1.5,
                  f_peak + (f_end - f_peak) * (1 - np.cos((u - peak_at) / (1 - peak_at) * np.pi / 2)))
    f0 = f0 * (1 + 0.035 * np.sin(2 * np.pi * 6.5 * t + r.random() * 6) + 0.02 * np.sin(2 * np.pi * 11.3 * t))
    # Zittern (Jitter) als langsame Zufallsbewegung
    jit = lowpass(r.standard_normal(n), 40)
    jit = jit / (np.std(jit) + 1e-9)
    f0 = f0 * (1 + 0.04 * rough * jit)
    phase = 2 * np.pi * np.cumsum(f0) / SR
    x = np.zeros(n)
    for k in range(1, 46):
        amp = 1.0 / (k ** 0.75)
        x += amp * np.sin(k * phase + r.random() * 2 * np.pi * 0.2)
    # Knurren: Amplitudenmodulation
    am = 0.55 + 0.45 * np.sin(2 * np.pi * tremolo * t + 2 * np.sin(2 * np.pi * 3.1 * t))
    x *= am
    # Atemrauschen
    noise = r.standard_normal(n)
    noise = bandpass(noise, 300, 4200)
    noise *= 0.35 * (0.4 + 0.6 * np.sin(np.pi * u) ** 0.6)
    x = x / (np.max(np.abs(x)) + 1e-9) + noise
    # Formanten (offener Mund, "aaa-ooo")
    form = formant(x, 520, 3.5) * 1.1 + formant(x, 1150, 4.0) * 0.8 + formant(x, 2400, 5.0) * 0.35
    x = 0.55 * x + 0.9 * form
    # Verzerrung
    x = np.tanh(2.6 * x / (np.std(x) + 1e-9))
    x = highpass(x, 38)
    x = lowpass(x, 9000)
    return x

def roar(name, dur, seed, f_start, f_peak, f_end, peak_at=0.28, attack=0.18, release=1.2, rough=1.0, mix=0.3):
    x = roar_core(dur, seed, f_start, f_peak, f_end, peak_at, rough)
    e = env_adsr(len(x), attack, 0.4, 0.82, release)
    # leichter Anstieg der Lautstaerke zum Peak
    u = np.arange(len(x)) / len(x)
    e = e * (0.75 + 0.25 * np.exp(-((u - peak_at) / 0.25) ** 2))
    x = x * e
    # Zusatz-Schicht: tiefer Rumpler eine Oktave tiefer
    t = t_axis(dur)
    sub = np.sin(2 * np.pi * np.cumsum(np.full_like(t, f_start * 0.5) * (1 + 0.5 * np.sin(np.pi * u))) / SR)
    x = x + 0.35 * sub * e
    x = reverb(x, 2.0, mix, seed)
    save(name, x)

# ---------------- Gebruell ----------------
roar("roar1", 5.2, 1, 70, 190, 60, peak_at=0.30, release=1.6)
roar("roar2", 4.4, 2, 85, 160, 50, peak_at=0.38, release=1.4, rough=1.3)
roar("growl", 1.6, 3, 70, 120, 55, peak_at=0.4, attack=0.08, release=0.5, mix=0.2)
roar("death", 6.2, 4, 120, 95, 28, peak_at=0.12, attack=0.1, release=2.6, rough=1.5, mix=0.35)

# ---------------- Schritt (Bodenerschuetterung) ----------------
def step():
    n = int(SR * 1.4)
    t = np.arange(n) / SR
    thump = np.sin(2 * np.pi * (28 + 55 * np.exp(-t * 18)) * t) * np.exp(-t * 3.6)
    boom = np.sin(2 * np.pi * (18 + 40 * np.exp(-t * 10)) * t) * np.exp(-t * 2.4)
    r = np.random.default_rng(5)
    crack = lowpass(r.standard_normal(n), 900) * np.exp(-t * 14)
    crumble = lowpass(r.standard_normal(n), 400) * np.exp(-t * 4) * 0.5
    x = 1.0 * thump + 0.8 * boom + 0.9 * crack + crumble
    x[:50] *= np.linspace(0, 1, 50)
    x = reverb(x, 1.2, 0.18, 8)
    save("step", np.tanh(1.8 * x))
step()

# ---------------- Schwanzschlag (Whoosh) ----------------
def whoosh():
    n = int(SR * 1.1)
    t = np.arange(n) / SR
    r = np.random.default_rng(6)
    x = r.standard_normal(n)
    out = np.zeros(n)
    center = 200 + 1400 * np.sin(np.pi * t / 1.1) ** 2
    # zeitvariables Bandpass in Bloecken
    blk = 1024
    for i in range(0, n - blk, blk):
        fc = center[i + blk // 2]
        b, a = signal.butter(2, [max(60, fc * 0.6) / (SR / 2), min(8000, fc * 1.6) / (SR / 2)], "band")
        out[i:i + blk] = signal.lfilter(b, a, x[i:i + blk])
    out *= np.sin(np.pi * t / 1.1) ** 1.4
    out += 0.5 * np.sin(2 * np.pi * 45 * t) * np.sin(np.pi * t / 1.1) ** 2
    save("whoosh", out)
whoosh()

# ---------------- Atemstrahl aufladen ----------------
def charge():
    dur = 2.6
    n = int(SR * dur)
    t = np.arange(n) / SR
    u = t / dur
    f = 90 * np.exp(u * np.log(2200 / 90))
    phase = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(phase) + 0.5 * np.sin(2 * phase) + 0.25 * np.sin(3 * phase)
    x *= (0.25 + 0.75 * u ** 1.6)
    r = np.random.default_rng(7)
    sparks = bandpass(r.standard_normal(n), 1500, 7000) * (u ** 2.5) * (0.4 + 0.6 * (np.sin(2 * np.pi * 48 * t) > 0.2))
    rumble = lowpass(r.standard_normal(n), 120) * (0.4 + 0.8 * u)
    x = x * 0.6 + 0.35 * sparks + 0.9 * rumble
    x *= np.minimum(1, t / 0.15)
    x *= np.minimum(1, (dur - t) / 0.12)
    x = reverb(x, 1.4, 0.2, 9)
    save("breath_charge", np.tanh(1.5 * x))
charge()

# ---------------- Atemstrahl (Feuer) ----------------
def breath():
    dur = 3.8
    n = int(SR * dur)
    t = np.arange(n) / SR
    r = np.random.default_rng(8)
    hiss = bandpass(r.standard_normal(n), 800, 9000)
    hiss *= (0.7 + 0.3 * np.sin(2 * np.pi * 7 * t))
    rumble = lowpass(r.standard_normal(n), 160) * 1.6
    tone = np.sin(2 * np.pi * np.cumsum(180 + 12 * np.sin(2 * np.pi * 3 * t)) / SR) * 0.5
    tone += 0.3 * np.sin(2 * np.pi * np.cumsum(360 + 25 * np.sin(2 * np.pi * 5 * t)) / SR)
    crackle = (r.random(n) > 0.9992).astype(float)
    crackle = lowpass(signal.lfilter([1], [1, -0.995], crackle), 3000) * 6
    x = 0.8 * hiss + rumble + 0.6 * tone + crackle
    e = np.minimum(1, t / 0.25) * np.minimum(1, (dur - t) / 0.35)
    x *= e
    x = reverb(x, 1.8, 0.22, 10)
    save("breath_fire", np.tanh(1.7 * x / (np.std(x) + 1e-9)))
breath()

# ---------------- Warnsirene ----------------
def alarm():
    dur = 10.0
    n = int(SR * dur)
    t = np.arange(n) / SR
    # Luftschutz-Sirene: langsam auf- und abschwellend, 3 Zyklen
    cyc = 3.2
    sweep = 0.5 - 0.5 * np.cos(2 * np.pi * t / cyc)
    f = 360 + 520 * sweep
    phase = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(phase) + 0.45 * np.sin(2 * phase) + 0.30 * np.sin(3 * phase) + 0.15 * np.sin(5 * phase)
    # zweiter, leicht verstimmter Ton fuer Rauigkeit
    x += 0.6 * np.sin(phase * 1.012) 
    x = np.tanh(1.6 * x)
    x *= (0.55 + 0.45 * sweep)
    x *= np.minimum(1, t / 0.3) * np.minimum(1, (dur - t) / 0.8)
    x = reverb(x, 1.8, 0.25, 11)
    save("alarm", x)
alarm()
print("fertig")
