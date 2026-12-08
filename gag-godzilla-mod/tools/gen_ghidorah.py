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


REGIONS["WING"] = (256, 0, 256, 256)

# ---------------- Koerper ----------------
part("pelvis", None, (0, -24, 0), (0, 0, 0), [
    cube("SKIN", -11, -9, -9, 22, 18, 18),
    cube("SKIN", -9, -5, 7, 18, 12, 6),
])
part("torso", "pelvis", (0, -8, -1), (0.30, 0, 0), [
    cube("SKIN", -12, -14, -10, 24, 16, 20),
    cube("SKIN", -14, -36, -11, 28, 22, 22),
    cube("BELLY", -8, -34, -12.2, 16, 34, 1.2),
    cube("SKIN", -17, -37, -6, 6, 9, 12),
    cube("SKIN", 11, -37, -6, 6, 9, 12),
] + [cube("BONE", -1, -36 + i * 8, 10.5, 2, 5, 3) for i in range(4)])

# ---------------- Beine ----------------
def leg(side):
    s = -1 if side == "L" else 1
    part(f"thigh{side}", "pelvis", (s * 10, 6, 0), (-0.35, 0, 0), [
        cube("SKIN", -6.5, -3, -6.5, 13, 23, 13)])
    part(f"shin{side}", f"thigh{side}", (0, 21, 0), (0.70, 0, 0), [
        cube("SKIN", -5, 0, -5, 10, 23, 10)])
    fc = [cube("SKIN", -6, 0, -8, 12, 4, 14)]
    for tx in (-4, 0, 4):
        fc.append(cube("SKIN", tx - 1.8, 0.5, -13, 3.6, 3.5, 5))
        fc.append(cube("BONE", tx - 1, 1.5, -16.5, 2, 2, 3.5))
    part(f"foot{side}", f"shin{side}", (0, 22, 0), (-0.35, 0, 0), fc)
leg("L"); leg("R")

# ---------------- Hals + Kopf (3x) ----------------
def head(prefix, parent_pivot, parent_rot, nseg, curve, roll, yaw, seg_len, widths):
    parent = "torso"
    pivot = parent_pivot
    for i in range(nseg):
        w = widths[i]
        rot = (parent_rot if i == 0 else curve, 0, roll if i == 0 else 0)
        part(f"{prefix}n{i}", parent, pivot, rot, [
            cube("SKIN", -w / 2, -seg_len, -w / 2, w, seg_len + 2, w)])
        parent = f"{prefix}n{i}"
        pivot = (0, -seg_len, 0)
    hp = f"{prefix}head"
    hc = [
        cube("SKIN", -6, -8, -9, 12, 9, 12),          # Schaedel
        cube("SKIN", -4.5, -6, -22, 9, 6, 13),        # Schnauze
        cube("SKIN", -2.5, -8, -20, 5, 2, 9),         # Nasenruecken
        cube("EYE", -6.4, -6, -8, 1.2, 2.2, 3),
        cube("EYE", 5.2, -6, -8, 1.2, 2.2, 3),
        cube("MOUTH", -4, 0.8, -21, 8, 0.8, 19),
        cube("SKIN", -7, -4, -3, 3, 5, 8),            # Wangen / Kiefermuskel
        cube("SKIN", 4, -4, -3, 3, 5, 8),
    ]
    for k in range(6):
        hc.append(cube("BONE", -4.4, 1, -21 + k * 2.4, 1, 2.6, 1))
        hc.append(cube("BONE", 3.4, 1, -21 + k * 2.4, 1, 2.6, 1))
    part(hp, parent, (0, -seg_len + 1, 0), (0.30, yaw, 0), hc)
    jc = [cube("SKIN", -4, 0, -20, 8, 3.5, 19), cube("MOUTH", -3.6, -0.8, -19, 7.2, 0.8, 17)]
    for k in range(5):
        jc.append(cube("BONE", -3.7, -2.2, -19 + k * 2.6, 1, 2.2, 1))
        jc.append(cube("BONE", 2.7, -2.2, -19 + k * 2.6, 1, 2.2, 1))
    part(f"{prefix}jaw", hp, (0, 0, -1), (0, 0, 0), jc)
    # Hoerner-Krone: schwingen nach hinten
    for j, (hx, hy, ln, ry) in enumerate([(4, -8, 14, 0.15), (5.5, -6, 12, 0.55), (6, -3, 9, 0.9)]):
        for sd in (-1, 1):
            part(f"{prefix}horn{j}{'L' if sd < 0 else 'R'}", hp, (sd * hx, hy, 0), (0.45, sd * ry, 0), [
                cube("BONE", -1.4, -1.4, 0, 2.8, 2.8, ln)])
    part(f"{prefix}horn3", hp, (0, -8, -6), (0.35, 0, 0), [cube("BONE", -1.2, -1.2, 0, 2.4, 2.4, 10)])

head("C", (0, -33, -4), -0.45, 4, 0.30, 0.0, 0.0, 14, [10, 9, 8, 7])
head("L", (-9, -33, -5), -0.30, 4, 0.28, -0.55, -0.35, 13, [9, 8, 7, 6])
head("R", (9, -33, -5), -0.30, 4, 0.28, 0.55, 0.35, 13, [9, 8, 7, 6])

# ---------------- Fluegel ----------------
def wing(side):
    s = -1 if side == "L" else 1
    # Oberarm: schraeg nach aussen/oben
    part(f"wing{side}", "torso", (s * 15, -31, 8), (0, s * 0.35, -s * 0.55), [
        cube("SKIN", -(1 if s > 0 else 0) * 0 + (0 if s > 0 else -26), -4, -4, 26, 8, 8),
        cube("SKIN", (0 if s > 0 else -8), -6, -6, 8, 12, 12)])
    # Unterarm
    ox = s * 26
    part(f"wingfore{side}", f"wing{side}", (ox, 0, 0), (0, -s * 0.85, s * 0.30), [
        cube("SKIN", (0 if s > 0 else -36), -3, -3, 36, 6, 6)])
    # Finger + Membran
    lengths = [78, 84, 74, 58]
    angles = [-0.15, 0.30, 0.78, 1.25]
    for i, (ln, ang) in enumerate(zip(lengths, angles)):
        x0 = 0 if s > 0 else -ln
        part(f"wingf{side}{i}", f"wingfore{side}", (s * 36, 0, 0), (0, -s * ang, 0), [
            cube("SKIN", x0, -1.5, -1.5, ln, 3, 3),
            cube("WING", x0 + (0 if s > 0 else 3), -0.5, 1.5, ln - 3, 1, 28),
        ])
wing("L"); wing("R")

# ---------------- Zwei Schwaenze ----------------
dims = [(10, 8, 16), (9, 7, 16), (8, 6, 16), (7, 5, 16), (6, 4, 16), (4, 3, 14)]
trot = [0.05, 0.0, -0.05, -0.08, -0.08, -0.05]
for nm, sd in (("tailA", -1), ("tailB", 1)):
    for i, (w, h, l) in enumerate(dims):
        parent = "pelvis" if i == 0 else f"{nm}{i-1}"
        pivot = (sd * 4, 0, 11) if i == 0 else (0, 0, dims[i - 1][2])
        part(f"{nm}{i}", parent, pivot, (trot[i], sd * 0.32 if i == 0 else sd * 0.06, 0), [
            cube("SKIN", -w / 2, -h / 2, 0, w, h, l)] + ([cube("BONE", -1, -h / 2 - 3, 2, 2, 4, 3)] if i % 2 == 0 else []))
part("tailAtip", "tailA5", (0, 0, 14), (0, 0, 0), [cube("BONE", -1.5, -1.5, 0, 3, 3, 10)])
part("tailBtip", "tailB5", (0, 0, 14), (0, 0, 0), [cube("BONE", -1.5, -1.5, 0, 3, 3, 10)])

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
parts["pelvis"]["pivot"] = (0, 0, 0)
low0 = max(pts[:, 1].max() for n, r, pts in all_cubes() if n.startswith("foot"))
parts["pelvis"]["pivot"] = (0, 24 - low0, 0)
cubes_now = all_cubes()
allpts = np.vstack([p for n, r, p in cubes_now])
print("Pelvis Y:", round(24 - low0, 2))
print("Gesamthoehe px:", round(24 - allpts[:, 1].min(), 1))
print("X:", round(allpts[:, 0].min(), 1), round(allpts[:, 0].max(), 1), " Z:", round(allpts[:, 2].min(), 1), round(allpts[:, 2].max(), 1))
for pre in ("C", "L", "R"):
    pts = np.vstack([p for n, r, p in cubes_now if n == pre + "head" and r == "BONE"])
    print(pre, "Maulspitze x,h,z:", round(pts[:, 0].mean(), 1), round(24 - pts[:, 1].mean(), 1), round(pts[:, 2].min(), 1))
wp = np.vstack([p for n, r, p in cubes_now if n.startswith("wing")])
print("Fluegel x-Bereich:", round(wp[:, 0].min(), 1), round(wp[:, 0].max(), 1))

def preview(path, view="side", overrides=None, title=""):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from matplotlib.patches import Polygon
    faces_idx = [(0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5)]
    polys = []
    base = {"SKIN": (0.55, 0.42, 0.15), "PLATE": (0.62, 0.72, 0.80), "BELLY": (0.55, 0.55, 0.55),
            "WING": (0.45, 0.30, 0.15), "BONE": (0.92, 0.90, 0.78), "MOUTH": (0.28, 0.10, 0.10), "EYE": (1.0, 0.75, 0.1)}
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
    out = sys.argv[1] if len(sys.argv) > 1 else "/home/claude/work/prev_gh"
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
