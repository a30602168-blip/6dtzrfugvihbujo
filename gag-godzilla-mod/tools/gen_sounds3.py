import sys
src = open('gen_sounds.py').read().split('# ---------------- Gebruell')[0]
exec(src)

# Minus-One-Gebruell: hoeher, schneidender, metallischer
roar("minus_roar1", 5.0, 61, 120, 340, 100, peak_at=0.34, release=1.5, rough=1.2, mix=0.32)
roar("minus_roar2", 4.2, 62, 140, 380, 110, peak_at=0.30, release=1.3, rough=1.4, mix=0.3)

def nuke():
    dur = 11.0
    n = int(SR * dur)
    t = np.arange(n) / SR
    r = np.random.default_rng(70)
    # 1) Knall: Rauschen + Sinus-Absturz
    boom = np.sin(2 * np.pi * (12 + 80 * np.exp(-t * 3.0)) * t) * np.exp(-t * 0.55)
    thump = np.sin(2 * np.pi * (28 + 150 * np.exp(-t * 9)) * t) * np.exp(-t * 1.2)
    blast = lowpass(r.standard_normal(n), 1800) * np.exp(-t * 2.2)
    crack = highpass(r.standard_normal(n), 800) * np.exp(-t * 14) * 1.2
    # 2) langes Grollen der Druckwelle
    rumble = lowpass(r.standard_normal(n), 90) * (np.exp(-t * 0.35)) * 2.0
    rumble *= 0.6 + 0.4 * np.sin(2 * np.pi * 3.3 * t)
    # 3) Nachhall/Trümmer
    debris = lowpass(r.standard_normal(n), 2500) * np.exp(-t * 0.8) * (r.random(n) > 0.6) * 0.5
    x = 2.2 * boom + 1.5 * thump + 1.4 * blast + crack + rumble + debris
    x[:30] *= np.linspace(0, 1, 30)
    x = reverb(x, 3.5, 0.3, 71)
    x *= np.minimum(1, (dur - t) / 1.5)
    save("nuke", np.tanh(1.6 * x / (np.std(x) + 1e-9)))
nuke()
print("fertig")
