import numpy as np
from PIL import Image, ImageFilter

W = H = 256
rng = np.random.default_rng(2019)

def voronoi(w, h, n, seed, wrap=False):
    r = np.random.default_rng(seed)
    pts = r.random((n, 2)) * [w, h]
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.full((h, w, 2), 1e9)
    idx = np.zeros((h, w), dtype=int)
    best = np.full((h, w), 1e9)
    second = np.full((h, w), 1e9)
    for i, (px, py) in enumerate(pts):
        dist = np.sqrt((xx - px) ** 2 + (yy - py) ** 2)
        closer = dist < best
        second = np.where(closer, best, np.minimum(second, dist))
        idx = np.where(closer, i, idx)
        best = np.where(closer, dist, best)
    return best, second, idx, pts

def noise(w, h, scale, seed):
    r = np.random.default_rng(seed)
    small = r.random((h // scale + 2, w // scale + 2))
    img = Image.fromarray((small * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC)
    return np.asarray(img, dtype=float) / 255.0

def region_arr(x0, y0, w, h):
    return slice(y0, y0 + h), slice(x0, x0 + w)

def make(charged=False):
    img = np.zeros((H, W, 3), dtype=float)

    # ---------- Haut (ganze Flaeche, Spezialregionen werden danach ueberschrieben) ----
    best, second, idx, pts = voronoi(W, H, 520, 7)
    edge = np.clip((second - best) / 1.6, 0, 1)          # 0 an der Kante, 1 in der Zellmitte
    cell = np.random.default_rng(11).random(520)[idx]
    n1 = noise(W, H, 4, 3)
    n2 = noise(W, H, 12, 5)
    base = np.array([44, 46, 52], dtype=float)
    tone = 0.80 + 0.35 * cell + 0.25 * (n1 - 0.5) + 0.2 * (n2 - 0.5)
    # Zellen: oben heller (Pseudo-Licht), Kante dunkel
    yy, xx = np.mgrid[0:H, 0:W]
    light = 1.0 + 0.10 * np.sin(xx * 0.31 + yy * 0.17)
    skin = base[None, None, :] * (tone * light)[..., None]
    skin *= (0.45 + 0.55 * edge)[..., None]
    # kleine Narben / helle Schuppenhighlights
    hl = (edge > 0.97) & (cell > 0.8)
    skin[hl] += 14
    # leichter Braun/Blau-Ton
    skin[..., 2] *= 1.04
    skin[..., 0] *= 1.0
    img[:] = skin

    # Narben
    r = np.random.default_rng(99)
    for _ in range(60):
        x0, y0 = r.integers(0, 176), r.integers(0, 176)
        L = r.integers(6, 22)
        dx, dy = r.choice([-1, 0, 1]), r.choice([-1, 1])
        for k in range(L):
            x, y = x0 + dx * k, y0 + dy * k
            if 0 <= x < 176 and 0 <= y < 176:
                img[y, x] = img[y, x] * 0.45 + np.array([95, 85, 85]) * 0.55

    if charged:
        # schwach blau leuchtende Schuppenfugen (Energie sickert durch)
        glow = (1 - edge) ** 2.0
        img[..., 0] += glow * 10
        img[..., 1] += glow * 80
        img[..., 2] += glow * 120

    # ---------- BELLY (176,176,80,80): heller, gebaenderte Bauchschuppen -------------
    ys, xs = region_arr(176, 176, 80, 80)
    bb = np.zeros((80, 80, 3))
    for y in range(80):
        band = 0.78 + 0.22 * np.sin(y * 1.25)
        bb[y, :, :] = np.array([108, 106, 104]) * band
    nn = noise(80, 80, 3, 21)
    bb *= (0.9 + 0.2 * nn)[..., None]
    # vertikale Mittelnaht
    bb[:, ::10, :] *= 0.75
    img[ys, xs] = bb
    if charged:
        img[ys, xs, 2] += 10

    # ---------- PLATE (96,176,80,80) -------------------------------------------------
    ys, xs = region_arr(96, 176, 80, 80)
    b2, s2, i2, _ = voronoi(80, 80, 22, 33)
    e2 = np.clip((s2 - b2) / 2.5, 0, 1)
    n3 = noise(80, 80, 5, 8)
    if not charged:
        pc = np.array([168, 186, 200], dtype=float)
        pl = pc[None, None, :] * (0.72 + 0.3 * n3 + 0.12 * np.random.default_rng(4).random(22)[i2])[..., None]
        pl *= (0.55 + 0.45 * e2)[..., None]
        # dunkler Fuss (unten) -> Verlauf in v-Richtung
        grad = np.linspace(0.78, 1.08, 80)[:, None, None]
        pl *= grad
    else:
        # leuchtend blau-weiss, helle Adern
        core = np.array([120, 215, 255], dtype=float)
        veins = (1 - e2) ** 1.5
        pl = core[None, None, :] * (0.85 + 0.35 * n3)[..., None]
        pl = pl + veins[..., None] * np.array([110, 40, 0])
        pl[..., 0] = np.clip(pl[..., 0], 0, 255)
    img[ys, xs] = pl

    # ---------- BONE (0,224,64,32): Zaehne / Krallen --------------------------------
    ys, xs = region_arr(0, 224, 64, 32)
    n4 = noise(64, 32, 3, 13)
    bone = np.array([228, 220, 196])[None, None, :] * (0.86 + 0.18 * n4)[..., None]
    bone[::4, :, :] *= 0.93
    img[ys, xs] = bone

    # ---------- MOUTH (0,176,96,48): dunkles Maul -----------------------------------
    ys, xs = region_arr(0, 176, 96, 48)
    n5 = noise(96, 48, 4, 17)
    if not charged:
        mc = np.array([66, 22, 26])
    else:
        mc = np.array([40, 120, 210])
    mouth = mc[None, None, :] * (0.75 + 0.5 * n5)[..., None]
    img[ys, xs] = mouth

    # ---------- EYE (64,240,32,16): amber, leuchtend -------------------------------
    ys, xs = region_arr(64, 240, 32, 16)
    eye = np.zeros((16, 32, 3))
    for y in range(16):
        for x in range(32):
            d = ((x - 16) / 16.0) ** 2 + ((y - 8) / 8.0) ** 2
            eye[y, x] = np.array([255, 160, 20]) * (1.0 - 0.35 * min(d, 1.0)) + np.array([0, 60, 0]) * (1 - min(d, 1))
    eye = np.clip(eye + 25, 0, 255)
    img[ys, xs] = eye

    img = np.clip(img, 0, 255).astype(np.uint8)
    return Image.fromarray(img, "RGB").convert("RGBA")

if __name__ == "__main__":
    import sys
    out = sys.argv[1]
    make(False).save(f"{out}/godzilla.png")
    make(True).save(f"{out}/godzilla_charged.png")
    print("ok")
