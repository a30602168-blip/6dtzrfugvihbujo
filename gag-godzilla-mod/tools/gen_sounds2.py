import sys
src = open('gen_sounds.py').read().split('# ---------------- Gebruell')[0]
exec(src)

def screech(name, dur, seed, base, peak, end, release=1.2, mix=0.3):
    # drei Koepfe: drei leicht verstimmte Stimmen
    xs = []
    for k, (m, sd) in enumerate([(1.0, 0), (1.31, 11), (0.78, 23)]):
        x = roar_core(dur, seed + sd, base * m, peak * m, end * m, 0.32, 0.8, tremolo=22 + 9 * k)
        xs.append(x * (1.0 if k == 0 else 0.7))
    x = sum(xs)
    r = np.random.default_rng(seed)
    n = len(x)
    # hohes Kreischen oben drauf
    t = np.arange(n) / SR
    sweep = 900 + 1400 * np.sin(np.pi * t / dur) ** 2
    sc = np.sin(2 * np.pi * np.cumsum(sweep * (1 + 0.04 * np.sin(2 * np.pi * 9 * t))) / SR)
    x = x + 0.25 * sc * np.sin(np.pi * t / dur)
    e = env_adsr(n, 0.12, 0.3, 0.85, release)
    x = np.tanh(1.4 * x / (np.std(x) + 1e-9)) * e
    x = reverb(x, 2.0, mix, seed)
    save(name, x)

screech("ghidorah_roar1", 4.6, 31, 190, 460, 150)
screech("ghidorah_roar2", 4.0, 32, 230, 520, 190)
screech("ghidorah_hurt", 1.5, 33, 200, 380, 160, release=0.5, mix=0.2)
screech("ghidorah_death", 6.0, 34, 300, 240, 70, release=2.6, mix=0.35)

def beam():
    dur = 4.0
    n = int(SR * dur)
    t = np.arange(n) / SR
    r = np.random.default_rng(40)
    hum = sum(np.sin(2 * np.pi * f * t + r.random() * 6) / (i + 1) for i, f in enumerate([55, 110, 165, 220, 330]))
    buzz = np.sign(np.sin(2 * np.pi * 120 * t)) * 0.3
    crack = (r.random(n) > 0.9985).astype(float)
    crack = lowpass(signal.lfilter([1], [1, -0.97], crack), 6000) * 14
    zap = bandpass(r.standard_normal(n), 2000, 9000) * (0.3 + 0.7 * (np.sin(2 * np.pi * 31 * t) > 0))
    rumble = lowpass(r.standard_normal(n), 140) * 1.4
    x = 0.6 * hum + buzz + crack + 0.35 * zap + rumble
    x *= np.minimum(1, t / 0.2) * np.minimum(1, (dur - t) / 0.4)
    x = reverb(x, 1.6, 0.22, 41)
    save("ghidorah_beam", np.tanh(1.5 * x / (np.std(x) + 1e-9)))
beam()

def flap():
    dur = 1.3
    n = int(SR * dur)
    t = np.arange(n) / SR
    r = np.random.default_rng(42)
    w = lowpass(r.standard_normal(n), 420) * np.sin(np.pi * np.clip(t / 0.9, 0, 1)) ** 1.5
    thump = np.sin(2 * np.pi * (45 + 40 * np.exp(-t * 9)) * t) * np.exp(-t * 4)
    snap = bandpass(r.standard_normal(n), 500, 2500) * np.exp(-((t - 0.45) / 0.07) ** 2) * 0.5
    x = 1.6 * w + 1.0 * thump + snap
    x = reverb(x, 1.0, 0.18, 43)
    save("ghidorah_flap", np.tanh(1.6 * x / (np.std(x) + 1e-9)))
flap()
print("fertig")
