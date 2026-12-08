import math, json, sys
import numpy as np

# ---------------------------------------------------------------
# Modell-Spezifikation (Minecraft-Modellkoordinaten in px, +y = unten,
# Boden bei y=24, Vorderseite = -z).  Wird zu Java-Code UND Vorschau.
# ---------------------------------------------------------------
REGIONS = {  # u0, v0, breite, hoehe in der 256x256-Textur
    "SKIN":  (0, 0, 176, 176),
    "PLATE": (96, 176, 80, 80),
    "BELLY": (176, 176, 80, 80),
    "BONE":  (0, 224, 64, 32),
    "MOUTH": (0, 176, 96, 48),
    "EYE":   (64, 240, 32, 16),
}

parts = {}   # name -> dict(parent, pivot, rot, cubes)
order = []
_seed = [0]

def uv_for(region, w, h, d):
    u0, v0, rw, rh = REGIONS[region]
    uw = int(math.ceil(2 * d + 2 * w)) + 1
    uh = int(math.ceil(d + h)) + 1
    if uw > rw or uh > rh:
        raise ValueError(f"Box {w}x{h}x{d} passt nicht in Region {region}")
    _seed[0] += 1
    s = _seed[0]
    u = u0 + (s * 37) % (rw - uw + 1)
    v = v0 + (s * 53) % (rh - uh + 1)
    return u, v

def cube(region, x, y, z, w, h, d):
    u, v = uv_for(region, w, h, d)
    return dict(uv=(u, v), box=(x, y, z, w, h, d), region=region)

def part(name, parent, pivot=(0, 0, 0), rot=(0, 0, 0), cubes=()):
    parts[name] = dict(parent=parent, pivot=pivot, rot=rot, cubes=list(cubes))
    order.append(name)

def mx(c):
    """Spiegelt einen Quader an der x-Achse."""
    x, y, z, w, h, d = c["box"]
    return cube(c["region"], -x - w, y, z, w, h, d)

# ------------------------------------------------------------------
# Skelett
# ------------------------------------------------------------------
PELVIS_Y = -26.0  # wird unten automatisch korrigiert, damit die Sohle bei y=24 liegt

part("pelvis", None, (0, PELVIS_Y, 0), (0, 0, 0), [
    cube("SKIN", -14, -10, -10, 28, 20, 22),
    cube("SKIN", -12, -6, 8, 24, 14, 8),
    cube("SKIN", -16, -4, -6, 5, 14, 14),
    cube("SKIN", 11, -4, -6, 5, 14, 14),
])

part("torso", "pelvis", (0, -9, -1), (0.30, 0, 0), [
    cube("SKIN", -15, -14, -11, 30, 16, 22),
    cube("SKIN", -18, -32, -12, 36, 20, 25),
    cube("SKIN", -12, -37, -6, 24, 6, 16),
    cube("BELLY", -9, -13, -12.2, 18, 14, 1.2),
    cube("BELLY", -10, -31, -13.2, 20, 18, 1.2),
    cube("SKIN", -21, -31, -7, 7, 8, 12),   # Schulter L
    cube("SKIN", 14, -31, -7, 7, 8, 12),    # Schulter R
])

part("neck", "torso", (0, -33, -5), (-0.40, 0, 0), [
    cube("SKIN", -8, -12, -8, 16, 14, 16),
    cube("BELLY", -5, -11, -9, 10, 12, 1.2),
])

head_cubes = [
    cube("SKIN", -8, -12, -12, 16, 13, 16),     # Schaedel
    cube("SKIN", -7, -9, -26, 14, 10, 15),      # Schnauze
    cube("SKIN", -4, -11, -25, 8, 3, 9),        # Nasenruecken
    cube("SKIN", -10, -13, -14, 6, 4, 9),       # Augenbraue L
    cube("SKIN", 4, -13, -14, 6, 4, 9),         # Augenbraue R
    cube("SKIN", -10, -5, -10, 3, 7, 8),        # Wange L
    cube("SKIN", 7, -5, -10, 3, 7, 8),          # Wange R
    cube("MOUTH", -3.5, -8, -26.6, 2, 1.5, 1),  # Nasenloch L
    cube("MOUTH", 1.5, -8, -26.6, 2, 1.5, 1),   # Nasenloch R
    cube("EYE", -8.6, -8, -15, 1.2, 2.5, 3.5),  # Auge L
    cube("EYE", 7.4, -8, -15, 1.2, 2.5, 3.5),   # Auge R
    cube("MOUTH", -8.6, -4, -2, 1.2, 3, 3),     # Ohr L
    cube("MOUTH", 7.4, -4, -2, 1.2, 3, 3),      # Ohr R
    cube("MOUTH", -6.5, 1, -25, 13, 0.8, 23),   # Gaumen
]
for k in range(7):                                # obere Zaehne seitlich
    z = -25 + k * 2.1
    head_cubes.append(cube("BONE", -7.0, 1, z, 1.2, 2.8, 1.2))
    head_cubes.append(cube("BONE", 5.8, 1, z, 1.2, 2.8, 1.2))
for k in range(6):                                # obere Zaehne vorn
    head_cubes.append(cube("BONE", -5.4 + k * 1.9, 1, -26.2, 1.2, 3.0, 1.2))
part("head", "neck", (0, -11, -2), (0.20, 0, 0), head_cubes)

jaw_cubes = [
    cube("SKIN", -6.5, 0, -23, 13, 4, 22),
    cube("SKIN", -5, 1, -25, 10, 3, 3),
    cube("MOUTH", -5.2, -0.8, -21, 10.4, 0.9, 19),
]
for k in range(6):
    z = -23 + k * 2.4
    jaw_cubes.append(cube("BONE", -6.2, -2.4, z, 1.1, 2.4, 1.1))
    jaw_cubes.append(cube("BONE", 5.1, -2.4, z, 1.1, 2.4, 1.1))
for k in range(5):
    jaw_cubes.append(cube("BONE", -4.0 + k * 1.8, -2.2, -24.6, 1.1, 2.2, 1.1))
part("jaw", "head", (0, 0, -1), (0, 0, 0), jaw_cubes)

# --- Arme -------------------------------------------------------
def arm(side):
    s = -1 if side == "L" else 1
    px = s * 22
    part(f"arm{side}", "torso", (px, -27, -3), (0, 0, -s * 0.10), [
        cube("SKIN", -6, -3, -6, 12, 21, 12),
        cube("SKIN", -7, -4, -7, 14, 7, 14),
    ])
    part(f"forearm{side}", f"arm{side}", (0, 19, 0), (-0.55, 0, 0), [
        cube("SKIN", -5.5, -1, -5.5, 11, 19, 11),
        cube("SKIN", -6, 2, -6, 12, 8, 12),
    ])
    part(f"hand{side}", f"forearm{side}", (0, 18, 0), (-0.15, 0, 0), [
        cube("SKIN", -4, 0, -4.5, 8, 5, 9),
        cube("SKIN", -3.8, 4, -4.5, 2.4, 6, 2.4),
        cube("SKIN", -0.8, 4, -4.5, 2.4, 6, 2.4),
        cube("SKIN", 2.2, 4, -4.5, 2.4, 6, 2.4),
        cube("BONE", -3.5, 9.5, -4.2, 1.6, 3.5, 1.6),
        cube("BONE", -0.5, 9.5, -4.2, 1.6, 3.5, 1.6),
        cube("BONE", 2.5, 9.5, -4.2, 1.6, 3.5, 1.6),
    ])
arm("L"); arm("R")

# --- Beine ------------------------------------------------------
def leg(side):
    s = -1 if side == "L" else 1
    part(f"thigh{side}", "pelvis", (s * 14, 5, 1), (-0.22, 0, 0), [
        cube("SKIN", -10, -4, -10, 20, 28, 20),
        cube("SKIN", -9, -2, 6, 18, 18, 6),
    ])
    part(f"shin{side}", f"thigh{side}", (0, 22, -1), (0.42, 0, 0), [
        cube("SKIN", -8, 0, -8, 16, 21, 16),
        cube("SKIN", -6, -3, -10.5, 12, 6, 4),
    ])
    foot_cubes = [cube("SKIN", -9, 0, -11, 18, 5, 20)]
    for tx in (-6, 0, 6):
        foot_cubes.append(cube("SKIN", tx - 2.1, 0.5, -17, 4.2, 4.5, 6))
        foot_cubes.append(cube("BONE", tx - 1.2, 2, -20.5, 2.4, 2.6, 3.5))
    foot_cubes.append(cube("SKIN", -2, 1, 7, 4, 4, 4))
    part(f"foot{side}", f"shin{side}", (0, 20, 0), (-0.20, 0, 0), foot_cubes)
leg("L"); leg("R")

# --- Schwanz ----------------------------------------------------
tail_dims = [(20, 16, 18), (18, 14, 18), (16, 12, 18), (14, 10, 18),
             (12, 9, 18), (9, 7, 18), (6, 5, 16)]
tail_rot = [-0.26, -0.14, -0.06, 0.0, 0.03, 0.05, 0.06]
for i, (w, h, l) in enumerate(tail_dims):
    parent = "pelvis" if i == 0 else f"tail{i-1}"
    pivot = (0, 0, 12) if i == 0 else (0, 0, tail_dims[i - 1][2])
    part(f"tail{i}", parent, pivot, (tail_rot[i], 0, 0), [
        cube("SKIN", -w / 2, -h / 2, 0, w, h, l),
    ])

# --- Rueckenplatten --------------------------------------------
def plate(name, parent, pivot, W, N, rot):
    """Flossenartige Platte: duenn in x, ragt N px heraus, W px breit."""
    t = 3
    part(name, parent, pivot, rot, [
        cube("PLATE", -t / 2, -W / 2, 0, t, W, N * 0.62),
        cube("PLATE", -t / 2, -W * 0.34, N * 0.62, t, W * 0.68, N * 0.26),
        cube("PLATE", -t / 2, -W * 0.16, N * 0.88, t, W * 0.32, N * 0.14),
    ])

torso_plates = [(-27, 10, 12), (-19, 14, 20), (-10, 16, 24), (-1, 12, 18)]
for i, (y, W, N) in enumerate(torso_plates):
    zb = 10.5
    plate(f"plateT{i}", "torso", (0, y, zb), W, N, (0.55, 0, 0))
    plate(f"plateTL{i}", "torso", (-9, y + 1, zb - 1), W * 0.7, N * 0.65, (0.45, -0.55, 0))
    plate(f"plateTR{i}", "torso", (9, y + 1, zb - 1), W * 0.7, N * 0.65, (0.45, 0.55, 0))
plate("plateP0", "pelvis", (0, -5, 10.5), 14, 16, (0.55, 0, 0))
plate("plateP1L", "pelvis", (-8, -3, 10), 9, 10, (0.45, -0.55, 0))
plate("plateP1R", "pelvis", (8, -3, 10), 9, 10, (0.45, 0.55, 0))
plate("plateN0", "neck", (0, -4, 7), 7, 9, (0.55, 0, 0))

tail_plate = [(15, 22), (14, 20), (12, 17), (10, 14), (8, 11), (6, 8), (4, 5)]
for i, (W, N) in enumerate(tail_plate):
    h = tail_dims[i][1]
    l = tail_dims[i][2]
    plate(f"plateK{i}", f"tail{i}", (0, -h / 2 + 1, l * 0.5), W, N, (1.25, 0, 0))
    if i < 4:
        wd = tail_dims[i][0]
        plate(f"plateKL{i}", f"tail{i}", (-wd / 2 + 3, -h / 2 + 2, l * 0.5), W * 0.7, N * 0.62, (1.2, -0.35, 0))
        plate(f"plateKR{i}", f"tail{i}", (wd / 2 - 3, -h / 2 + 2, l * 0.5), W * 0.7, N * 0.62, (1.2, 0.35, 0))

# Linke/rechte Seite spiegeln: wir haben L bei -x, R bei +x definiert,
# die Arme/Beine R wurden ohne Spiegelung (gleiche Quader, andere Pivot-Seite) angelegt.

# ------------------------------------------------------------------
# Transformationen fuer Vorschau / Messwerte
# ------------------------------------------------------------------
def rot_zyx(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx

def world_transform(name, overrides=None):
    chain = []
    n = name
    while n:
        chain.append(n)
        n = parts[n]["parent"]
    chain.reverse()
    M = np.eye(4)
    for n in chain:
        p = parts[n]
        pivot = p["pivot"]
        rot = p["rot"]
        if overrides and n in overrides:
            o = overrides[n]
            rot = tuple(rot[i] + o.get(i, 0) for i in range(3))
        T = np.eye(4); T[:3, 3] = pivot
        R = np.eye(4); R[:3, :3] = rot_zyx(*rot)
        M = M @ T @ R
    return M

def all_cubes(overrides=None):
    out = []
    for name in order:
        M = world_transform(name, overrides)
        for c in parts[name]["cubes"]:
            x, y, z, w, h, d = c["box"]
            corners = np.array([[x + dx * w, y + dy * h, z + dz * d, 1.0]
                                for dx in (0, 1) for dy in (0, 1) for dz in (0, 1)])
            out.append((name, c["region"], (M @ corners.T).T[:, :3]))
    return out

# Sohle auf y=24 legen
low = max(pts[:, 1].max() for n, r, pts in all_cubes() if n.startswith("foot"))
PELVIS_Y = 24 - (low - PELVIS_Y_START) if False else None
parts["pelvis"]["pivot"] = (0, 0, 0)
low0 = max(pts[:, 1].max() for n, r, pts in all_cubes() if n.startswith("foot"))
parts["pelvis"]["pivot"] = (0, 24 - low0, 0)
PELVIS_Y = 24 - low0

# Messwerte
cubes_now = all_cubes()
allpts = np.vstack([p for n, r, p in cubes_now])
body = np.vstack([p for n, r, p in cubes_now if not n.startswith("tail") and not n.startswith("plateK")])
head_pts = np.vstack([p for n, r, p in cubes_now if n in ("head", "jaw")])
print("Pelvis Y:", round(PELVIS_Y, 2))
print("Gesamthoehe (px ab Boden):", round(24 - allpts[:, 1].min(), 1), " Plattenspitze eingeschlossen")
print("Kopfoberkante (px):", round(24 - head_pts[:, 1].min(), 1))
print("Z-Ausdehnung vorn/hinten:", round(allpts[:, 2].min(), 1), round(allpts[:, 2].max(), 1))
print("X-Ausdehnung:", round(allpts[:, 0].min(), 1), round(allpts[:, 0].max(), 1))
jaw_front = np.vstack([p for n, r, p in cubes_now if n == "head"])
print("Schnauzenspitze  y,z:", round(24 - jaw_front[:, 1].min(), 1), "bis", round(jaw_front[:, 2].min(), 1))
# Auge
for n, r, p in cubes_now:
    if r == "EYE":
        print("Auge Hoehe px:", round(24 - p[:, 1].mean(), 1), " z:", round(p[:, 2].mean(), 1)); break
# Maul
for n, r, p in cubes_now:
    if n == "head" and r == "MOUTH":
        pass
# Schnauzenvorderkante (Zaehne vorne)
front_teeth = [p for n, r, p in cubes_now if n == "head" and r == "BONE"]
ft = np.vstack(front_teeth)
print("Maulspitze oben: Hoehe", round(24 - ft[:, 1].mean(), 1), " z", round(ft[:, 2].min(), 1))
hand_low = min(24 - p[:, 1].max() for n, r, p in cubes_now if n.startswith("hand"))
print("Hand tiefster Punkt h:", round(hand_low, 1))
tail_end = max(p[:, 2].max() for n, r, p in cubes_now if n.startswith("tail"))
print("Schwanzende z:", round(tail_end, 1))

# ------------------------------------------------------------------
# Vorschau
# ------------------------------------------------------------------
def preview(path, view="side", overrides=None, title=""):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from matplotlib.patches import Polygon
    faces_idx = [(0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5)]
    polys = []
    base = {"SKIN": (0.30, 0.31, 0.34), "PLATE": (0.62, 0.72, 0.80), "BELLY": (0.55, 0.55, 0.55),
            "BONE": (0.92, 0.90, 0.78), "MOUTH": (0.28, 0.10, 0.10), "EYE": (1.0, 0.75, 0.1)}
    for name, region, pts in all_cubes(overrides):
        # Ansicht: Kamera rechts (side): schaut entlang -x? -> Bildachse (z, -y); front: (x, -y) ; Tiefe = x bzw z
        P = pts.copy()
        if view == "side":
            sx, sy, depth = -P[:, 2], -P[:, 1], P[:, 0]     # Kopf links im Bild
        elif view == "front":
            sx, sy, depth = -P[:, 0], -P[:, 1], P[:, 2]
        elif view == "back":
            sx, sy, depth = P[:, 0], -P[:, 1], -P[:, 2]
        else:  # 3/4
            a = math.radians(35)
            xr = P[:, 0] * math.cos(a) + P[:, 2] * math.sin(a)
            zr = -P[:, 0] * math.sin(a) + P[:, 2] * math.cos(a)
            sx, sy, depth = -xr, -P[:, 1], zr
        for fi in faces_idx:
            q = np.array([[sx[i], sy[i]] for i in fi])
            dz = np.mean([depth[i] for i in fi])
            # Normale (2D Flaeche) zur Schattierung
            v1 = np.array([sx[fi[1]] - sx[fi[0]], sy[fi[1]] - sy[fi[0]]])
            v2 = np.array([sx[fi[3]] - sx[fi[0]], sy[fi[3]] - sy[fi[0]]])
            area = abs(v1[0] * v2[1] - v1[1] * v2[0])
            shade = 0.72 + 0.28 * (fi[0] % 3) / 2
            col = tuple(min(1, c * shade * 1.4) for c in base[region])
            polys.append((dz, q, col))
    polys.sort(key=lambda t: t[0])   # kleine Tiefe zuerst (hinten), grosse zuletzt (vorn)
    fig, ax = plt.subplots(figsize=(11, 8))
    for dz, q, col in polys:
        ax.add_patch(Polygon(q, closed=True, facecolor=col, edgecolor=(0, 0, 0, 0.35), linewidth=0.3))
    ax.axhline(-24, color="green", lw=0.8)
    ax.set_aspect("equal"); ax.autoscale_view()
    ax.set_xlim(-130, 70) if view == "side" else None
    ax.autoscale()
    ax.set_title(title or view)
    fig.savefig(path, dpi=80, bbox_inches="tight")
    plt.close(fig)

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/home/claude/work/prev"
    import os
    os.makedirs(out, exist_ok=True)
    preview(f"{out}/side.png", "side", title="Seite")
    preview(f"{out}/front.png", "front", title="Vorne")
    preview(f"{out}/back.png", "back", title="Hinten")
    preview(f"{out}/tq.png", "tq", title="3/4")

    # Java-Code erzeugen
    def f(v):
        s = f"{v:.3f}".rstrip("0").rstrip(".")
        if s in ("-0", ""):
            s = "0"
        return s + "F"
    lines = []
    for name in order:
        p = parts[name]
        parent = p["parent"] if p["parent"] else "root"
        var = name
        cb = "CubeListBuilder.create()"
        for c in p["cubes"]:
            u, v = c["uv"]
            x, y, z, w, h, d = c["box"]
            cb += f"\n\t\t\t.texOffs({u}, {v}).addBox({f(x)}, {f(y)}, {f(z)}, {f(w)}, {f(h)}, {f(d)})"
        px, py, pz = p["pivot"]
        rx, ry, rz = p["rot"]
        pose = (f"PartPose.offset({f(px)}, {f(py)}, {f(pz)})"
                if (rx, ry, rz) == (0, 0, 0) else
                f"PartPose.offsetAndRotation({f(px)}, {f(py)}, {f(pz)}, {f(rx)}, {f(ry)}, {f(rz)})")
        lines.append(f'PartDefinition {var} = {parent}.addOrReplaceChild("{name}", {cb},\n\t\t\t{pose});')
    open(f"{out}/model_parts.java.txt", "w").write("\n\n\t\t".join(lines))
    print("Teile:", len(order), " Java-Zeilen:", sum(l.count("\n") for l in lines))
