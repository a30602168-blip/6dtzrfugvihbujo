import numpy as np, sys
from PIL import Image
exec(open('gen_texture.py').read().split("def make(")[0])

def make3(charged=False):
    img = np.zeros((256, 256, 3), dtype=float)
    best, second, idx, pts = voronoi(256, 256, 380, 91)
    edge = np.clip((second - best) / 2.0, 0, 1)
    cell = np.random.default_rng(5).random(380)[idx]
    n1 = noise(256, 256, 3, 7); n2 = noise(256, 256, 9, 8)
    base = np.array([34, 34, 38], dtype=float)
    tone = 0.65 + 0.5 * cell + 0.5 * (n1 - 0.5) + 0.3 * (n2 - 0.5)
    skin = base[None, None, :] * tone[..., None] * (0.35 + 0.65 * edge)[..., None]
    # Keloid-Narben: helle, wulstige, laengliche Streifen
    r = np.random.default_rng(77)
    for _ in range(170):
        x0, y0 = r.integers(0, 176), r.integers(0, 176)
        L = r.integers(8, 30)
        dx, dy = r.choice([-1, 0, 1]), r.choice([-1, 0, 1])
        if dx == 0 and dy == 0:
            dy = 1
        for k in range(L):
            for w in (0, 1):
                x, y = x0 + dx * k + (w if dy != 0 else 0), y0 + dy * k + (w if dx != 0 else 0)
                if 0 <= x < 176 and 0 <= y < 176:
                    skin[y, x] = skin[y, x] * 0.4 + np.array([92, 82, 80]) * 0.6
    if charged:
        glow = (1 - edge) ** 2.2
        skin[..., 0] += glow * 150; skin[..., 1] += glow * 60; skin[..., 2] += glow * 10   # orangerote Glut in den Rissen
    img[:] = skin

    ys, xs = region_arr(176, 176, 80, 80)
    bb = np.zeros((80, 80, 3))
    for y in range(80):
        bb[y] = np.array([92, 88, 86]) * (0.75 + 0.25 * np.sin(y * 1.4))
    bb *= (0.85 + 0.3 * noise(80, 80, 3, 21))[..., None]
    img[ys, xs] = bb

    ys, xs = region_arr(96, 176, 80, 80)
    b2, s2, i2, _ = voronoi(80, 80, 16, 55)
    e2 = np.clip((s2 - b2) / 2.5, 0, 1)
    n3 = noise(80, 80, 4, 8)
    if not charged:
        pl = np.array([176, 176, 182], dtype=float)[None, None, :] * (0.7 + 0.35 * n3)[..., None]
        pl *= (0.5 + 0.5 * e2)[..., None] * np.linspace(0.7, 1.1, 80)[:, None, None]
    else:
        veins = (1 - e2) ** 1.5
        pl = np.array([130, 220, 255], dtype=float)[None, None, :] * (0.85 + 0.35 * n3)[..., None]
        pl = pl + veins[..., None] * np.array([110, 40, 0])
    img[ys, xs] = pl

    ys, xs = region_arr(0, 224, 64, 32)
    bone = np.array([206, 196, 170])[None, None, :] * (0.8 + 0.25 * noise(64, 32, 3, 13))[..., None]
    bone[::4] *= 0.9
    img[ys, xs] = bone

    ys, xs = region_arr(0, 176, 96, 48)
    mc = np.array([70, 18, 20]) if not charged else np.array([255, 120, 40])
    img[ys, xs] = mc[None, None, :] * (0.7 + 0.5 * noise(96, 48, 4, 17))[..., None]

    ys, xs = region_arr(64, 240, 32, 16)
    eye = np.zeros((16, 32, 3))
    for y in range(16):
        for x in range(32):
            d = min(1.0, ((x - 16) / 16.0) ** 2 + ((y - 8) / 8.0) ** 2)
            eye[y, x] = np.array([240, 200, 60]) * (1 - 0.4 * d) + np.array([20, 20, 0]) * (1 - d)
    img[ys, xs] = np.clip(eye + (30 if charged else 0), 0, 255)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").convert("RGBA")

if __name__ == "__main__":
    out = sys.argv[1]
    make3(False).save(f"{out}/godzilla_minus_one.png")
    make3(True).save(f"{out}/godzilla_minus_one_charged.png")
    print("ok")
