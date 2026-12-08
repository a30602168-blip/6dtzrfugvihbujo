import numpy as np, sys
from PIL import Image
exec(open('gen_texture.py').read().split("def make(")[0])   # voronoi, noise, region_arr

W2, H2 = 512, 256

def make2(charged=False):
    img = np.zeros((H2, W2, 3), dtype=float)
    # ---- goldene Schuppen (links 0..256) ----
    best, second, idx, pts = voronoi(256, 256, 560, 17)
    edge = np.clip((second - best) / 1.5, 0, 1)
    cell = np.random.default_rng(23).random(560)[idx]
    n1 = noise(256, 256, 4, 31); n2 = noise(256, 256, 14, 33)
    base = np.array([172, 128, 38], dtype=float)
    tone = 0.72 + 0.45 * cell + 0.25 * (n1 - 0.5) + 0.25 * (n2 - 0.5)
    skin = base[None, None, :] * tone[..., None]
    skin *= (0.42 + 0.58 * edge)[..., None]
    hl = (edge > 0.97) & (cell > 0.75)
    skin[hl] += np.array([40, 34, 10])
    if charged:
        glow = (1 - edge) ** 2.0
        skin[..., 0] += glow * 110; skin[..., 1] += glow * 100; skin[..., 2] += glow * 10
    img[:, :256] = skin

    # ---- BELLY (176,176,80,80): blasses Gold, Baender ----
    ys, xs = region_arr(176, 176, 80, 80)
    bb = np.zeros((80, 80, 3))
    for y in range(80):
        bb[y] = np.array([214, 188, 120]) * (0.80 + 0.20 * np.sin(y * 1.2))
    bb *= (0.9 + 0.2 * noise(80, 80, 3, 41))[..., None]
    img[ys, xs] = bb
    # ---- BONE (0,224,64,32): Zaehne/Hoerner/Krallen ----
    ys, xs = region_arr(0, 224, 64, 32)
    bone = np.array([236, 222, 170])[None, None, :] * (0.85 + 0.2 * noise(64, 32, 3, 13))[..., None]
    bone[::4] *= 0.92
    img[ys, xs] = bone
    # ---- MOUTH (0,176,96,48) ----
    ys, xs = region_arr(0, 176, 96, 48)
    mc = np.array([110, 30, 24]) if not charged else np.array([230, 190, 40])
    img[ys, xs] = mc[None, None, :] * (0.75 + 0.5 * noise(96, 48, 4, 17))[..., None]
    # ---- EYE (64,240,32,16): rot ----
    ys, xs = region_arr(64, 240, 32, 16)
    eye = np.zeros((16, 32, 3))
    for y in range(16):
        for x in range(32):
            d = min(1.0, ((x - 16) / 16.0) ** 2 + ((y - 8) / 8.0) ** 2)
            eye[y, x] = np.array([255, 40, 20]) * (1 - 0.4 * d) + np.array([0, 40, 0]) * (1 - d)
    img[ys, xs] = np.clip(eye + (30 if charged else 0), 0, 255)

    # ---- WING (256,0,256,256): Membran, dunkles Braun mit goldenen Adern ----
    b2, s2, i2, _ = voronoi(256, 256, 90, 77)
    e2 = np.clip((s2 - b2) / 2.2, 0, 1)
    n3 = noise(256, 256, 7, 9)
    wing = np.array([96, 58, 30], dtype=float)[None, None, :] * (0.7 + 0.5 * n3 + 0.15 * np.random.default_rng(5).random(90)[i2])[..., None]
    veins = (1 - e2) ** 1.6
    wing = wing * (0.8 + 0.2 * e2)[..., None] + veins[..., None] * np.array([120, 90, 20])
    if charged:
        wing += veins[..., None] * np.array([90, 90, 10])
    img[:, 256:] = wing
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").convert("RGBA")

if __name__ == "__main__":
    out = sys.argv[1]
    make2(False).save(f"{out}/king_ghidorah.png")
    make2(True).save(f"{out}/king_ghidorah_charged.png")
    print("ok")
