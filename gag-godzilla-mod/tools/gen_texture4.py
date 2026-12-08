import numpy as np, sys
from PIL import Image
exec(open('gen_texture.py').read().split("def make(")[0])

def scales(w, h, sx, sy, seed):
    """Ueberlappende Fischschuppen: liefert Helligkeit 0..1 (unten an jeder Schuppe dunkler Rand)."""
    r = np.random.default_rng(seed)
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    row = np.floor(yy / sy)
    off = (row % 2) * (sx / 2)
    fx = ((xx + off) % sx) / sx          # 0..1 in der Schuppe
    fy = (yy % sy) / sy
    arc = np.abs(fx - 0.5) * 2           # 0 Mitte .. 1 Rand
    edge = np.clip(fy * 1.0 + arc ** 2 * 0.9, 0, 1.6)
    shade = 0.55 + 0.55 * (1 - np.clip(edge - 0.55, 0, 1))          # Kante dunkel
    var = (r.random((int(h / sy) + 2, int(w / sx) + 3)))
    cellv = var[row.astype(int), ((xx + off) // sx).astype(int)]
    return shade * (0.8 + 0.4 * cellv)

def make4(charged=False):
    img = np.zeros((256, 256, 3), dtype=float)
    sc = scales(256, 256, 7, 5, 3)
    n1 = noise(256, 256, 3, 7); n2 = noise(256, 256, 10, 9)
    base = np.array([66, 58, 50], dtype=float)                       # Bronze-Braungrau
    tone = sc * (0.75 + 0.5 * (n1 - 0.5) + 0.35 * (n2 - 0.5) + 0.5)
    skin = base[None, None, :] * tone[..., None]
    # helle Bronze-Kanten (Highlights wie auf den Referenzbildern)
    hl = (sc > 1.12)
    skin[hl] += np.array([26, 20, 10])
    # dunkle Zwischenraeume
    skin[sc < 0.55] *= 0.6
    # Narbenwuelste
    r = np.random.default_rng(31)
    for _ in range(120):
        x0, y0 = r.integers(0, 176), r.integers(0, 176)
        L = r.integers(6, 22)
        dx, dy = r.choice([-1, 0, 1]), r.choice([-1, 1])
        for k in range(L):
            x, y = x0 + dx * k, y0 + dy * k
            if 0 <= x < 176 and 0 <= y < 176:
                skin[y, x] = skin[y, x] * 0.5 + np.array([104, 90, 74]) * 0.5
    if charged:
        edge = np.clip((sc - 0.55) * 2, 0, 1)
        glow = (1 - edge) ** 2
        skin[..., 0] += glow * 60; skin[..., 1] += glow * 140; skin[..., 2] += glow * 230   # blaue Strahlung aus den Fugen
    img[:] = skin

    # BELLY (176,176,80,80): Baender, heller
    ys, xs = region_arr(176, 176, 80, 80)
    bb = np.zeros((80, 80, 3))
    for y in range(80):
        bb[y] = np.array([96, 84, 70]) * (0.7 + 0.3 * np.sin(y * 1.5))
    bb *= (0.85 + 0.3 * noise(80, 80, 3, 21))[..., None]
    img[ys, xs] = bb

    # PLATE (96,176,80,80): aschgrau-braun, gezackt
    ys, xs = region_arr(96, 176, 80, 80)
    b2, s2, i2, _ = voronoi(80, 80, 18, 61)
    e2 = np.clip((s2 - b2) / 2.2, 0, 1)
    n3 = noise(80, 80, 4, 8)
    if not charged:
        pl = np.array([128, 120, 110], dtype=float)[None, None, :] * (0.7 + 0.4 * n3)[..., None]
        pl *= (0.5 + 0.5 * e2)[..., None] * np.linspace(0.7, 1.15, 80)[:, None, None]
    else:
        veins = (1 - e2) ** 1.5
        pl = np.array([140, 225, 255], dtype=float)[None, None, :] * (0.85 + 0.35 * n3)[..., None]
        pl = pl + veins[..., None] * np.array([100, 40, 0])
    img[ys, xs] = pl

    # BONE: Krallen/Zaehne/Dornen, dunkles Elfenbein
    ys, xs = region_arr(0, 224, 64, 32)
    bone = np.array([198, 184, 150])[None, None, :] * (0.78 + 0.3 * noise(64, 32, 3, 13))[..., None]
    bone[::4] *= 0.88
    img[ys, xs] = bone

    # MOUTH
    ys, xs = region_arr(0, 176, 96, 48)
    mc = np.array([120, 30, 40]) if not charged else np.array([90, 170, 255])
    img[ys, xs] = mc[None, None, :] * (0.7 + 0.5 * noise(96, 48, 4, 17))[..., None]

    # EYE
    ys, xs = region_arr(64, 240, 32, 16)
    eye = np.zeros((16, 32, 3))
    for y in range(16):
        for x in range(32):
            d = min(1.0, ((x - 16) / 16.0) ** 2 + ((y - 8) / 8.0) ** 2)
            eye[y, x] = np.array([255, 205, 70]) * (1 - 0.4 * d) + np.array([30, 20, 0]) * (1 - d)
    img[ys, xs] = np.clip(eye + (40 if charged else 0), 0, 255)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").convert("RGBA")

if __name__ == "__main__":
    out = sys.argv[1]
    make4(False).save(f"{out}/godzilla_minus_one_reborn.png")
    make4(True).save(f"{out}/godzilla_minus_one_reborn_charged.png")
    print("ok")
