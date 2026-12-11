# -*- coding: utf-8 -*-
"""Emite ForjaFigData.kt: las 150 figuras (inicio + fin) para la app Android.

Normaliza las dos posturas de cada ejercicio para que se puedan interpolar:
 - el mismo tipo de resolucion por miembro (si una usa IK, las dos usan IK)
 - todos los angulos explicitos (mano y pie incluidos)
 - los angulos de la postura final desenrollados respecto a la inicial
"""
import io, math, os, sys
import forja_core as F, g_pb
import g_pecho, g_espalda, g_piernas, g_gluteos, g_hombros, g_brazos, g_core

for m in (g_pecho, g_espalda, g_piernas, g_gluteos, g_hombros, g_brazos, g_core):
    m.build()
F.apply_pb(g_pb.PB)

D2R = math.pi / 180
FOOT = {"plant": 0, "tiptoe": 1, "free": 2}
GRIP = {"bar": 0, "rope": 1, "none": 2}


def ik2b(root, eff, l1, l2, pref):
    """Como forja_core.ik2 pero sin el margen de 1e-3: un miembro estirado
    del todo queda RECTO en vez de doblarse un pelo hacia un lado al azar.
    Es la version que se porta a Kotlin."""
    dx, dy = eff[0] - root[0], eff[1] - root[1]
    d = math.hypot(dx, dy)
    if d < 1e-6: dx, dy, d = 0.0, 1.0, 1.0
    mx, mn = l1 + l2, abs(l1 - l2)
    e = (eff[0], eff[1])
    if d > mx:
        e = (root[0] + dx / d * mx, root[1] + dy / d * mx); d = mx
    elif d < mn:
        e = (root[0] + dx / d * mn, root[1] + dy / d * mn); d = mn
    dx, dy = e[0] - root[0], e[1] - root[1]
    a = math.acos(max(-1.0, min(1.0, (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d))))
    b = math.atan2(dy, dx)
    c1 = (root[0] + l1 * math.cos(b + a), root[1] + l1 * math.sin(b + a))
    c2 = (root[0] + l1 * math.cos(b - a), root[1] + l1 * math.sin(b - a))
    m = ((root[0] + e[0]) / 2, (root[1] + e[1]) / 2)
    p = F.hDn(pref)
    d1 = (c1[0] - m[0]) * p[0] + (c1[1] - m[1]) * p[1]
    d2 = (c2[0] - m[0]) * p[0] + (c2[1] - m[1]) * p[1]
    return (c1 if d1 >= d2 else c2), e


def solve2(p, front):
    """forja_core.solve con ik2b."""
    hip = (p["px"], p["py"]); up = F.hUp(p.get("to", 0)); rt = (-up[1], up[0])
    sh = F.add(hip, F.mul(up, F.T))
    shN = F.add(sh, F.mul(rt, F.SHW)) if front else sh
    shF = F.add(sh, F.mul(rt, -F.SHW)) if front else sh
    hpN = F.add(hip, F.mul(rt, F.HPW)) if front else F.add(hip, (0.3, 0))
    hpF = F.add(hip, F.mul(rt, -F.HPW)) if front else hip

    def arm(s, root):
        if ("wr" + s) in p: return ik2b(root, p["wr" + s], F.AU, F.AF, p.get("eb" + s, -60))
        sa = p.get("sh" + s, 4); fa = p.get("fa" + s, sa)
        el = F.add(root, F.mul(F.hDn(sa), F.AU))
        return el, F.add(el, F.mul(F.hDn(fa), F.AF))

    def leg(s, root):
        if ("ak" + s) in p: return ik2b(root, p["ak" + s], F.LU, F.LF, p.get("kb" + s, 90))
        ha = p.get("hp" + s, 2); sn = p.get("sn" + s, ha)
        kn = F.add(root, F.mul(F.hDn(ha), F.LU))
        return kn, F.add(kn, F.mul(F.hDn(sn), F.LF))

    hasAF = ("shF" in p) or ("wrF" in p) or ("faF" in p)
    hasLF = ("hpF" in p) or ("akF" in p) or ("snF" in p)
    return dict(shN=shN, shF=shF, hpN=hpN, hpF=hpF,
                armN=arm("N", shN), legN=leg("N", hpN),
                armF=arm("F", shF) if (hasAF or front) else None,
                legF=leg("F", hpF) if (hasLF or front) else None)


def ang_dn(v):
    """Angulo en la convencion hDn: 0 = abajo, 90 = +x."""
    return math.degrees(math.atan2(v[0], v[1]))


def ang_xy(v):
    """Angulo atan2 normal (el que usan ft/hn)."""
    return math.degrees(math.atan2(v[1], v[0]))


def unwrap(a, b):
    while b - a > 180: b -= 360
    while b - a < -180: b += 360
    return b


def as_ik(root, limb):
    """(ex, ey, pref, recto) a partir de la articulacion ya resuelta."""
    j, e = limb
    m = ((root[0] + e[0]) / 2, (root[1] + e[1]) / 2)
    off = (j[0] - m[0], j[1] - m[1])
    return e[0], e[1], ang_dn(off), math.hypot(off[0], off[1]) < 0.3


def hand_ang(p, s, arm):
    if ("hn" + s) in p: return float(p["hn" + s])
    d = F.sub(arm[1], arm[0])
    return ang_xy(d)


def foot_ang(p, s, leg):
    if ("ft" + s) in p: return float(p["ft" + s])
    d = F.sub(leg[1], leg[0])
    n = math.hypot(d[0], d[1]) or 1
    d = (d[0] / n, d[1] / n)
    fd = (-d[1], d[0])
    if fd[1] < 0: fd = (-fd[0], -fd[1])
    return ang_xy(fd)


def slots(e, p, ikA, ikL):
    """20 numeros con la postura ya resuelta a la forma canonica."""
    front = e["view"] == "front"
    f = solve2(p, front)
    v = [0.0] * 20
    recto = {}
    v[0], v[1] = float(p["px"]), float(p["py"])
    v[2], v[3] = float(p.get("to", 0)), float(p.get("hd", 0))
    for s, base, arm in (("N", 4, f["armN"]), ("F", 7, f["armF"])):
        if arm is None: continue
        root = f["shN"] if s == "N" else f["shF"]
        if ikA[s]:
            v[base], v[base + 1], v[base + 2], recto[base] = as_ik(root, arm)
        else:
            sa = float(p.get("sh" + s, 4)); fa = float(p.get("fa" + s, sa))
            v[base], v[base + 1], v[base + 2] = sa, fa, 0.0
    for s, base, leg in (("N", 10, f["legN"]), ("F", 13, f["legF"])):
        if leg is None: continue
        root = f["hpN"] if s == "N" else f["hpF"]
        if ikL[s]:
            v[base], v[base + 1], v[base + 2], recto[base] = as_ik(root, leg)
        else:
            ha = float(p.get("hp" + s, 2)); sn = float(p.get("sn" + s, ha))
            v[base], v[base + 1], v[base + 2] = ha, sn, 0.0
    v[16] = hand_ang(p, "N", f["armN"])
    v[17] = hand_ang(p, "F", f["armF"]) if f["armF"] else 0.0
    v[18] = foot_ang(p, "N", f["legN"])
    v[19] = foot_ang(p, "F", f["legF"]) if f["legF"] else 0.0
    return v, recto


def fmt(x):
    x = round(float(x), 3)
    if x == int(x): return "%df" % int(x)
    return ("%.3f" % x).rstrip("0") + "f"


def build_ex(e):
    front = e["view"] == "front"
    A, B = e["pose"], e["poseB"]
    hasAF = front or any(("shF" in p or "wrF" in p or "faF" in p) for p in (A, B))
    hasLF = front or any(("hpF" in p or "akF" in p or "snF" in p) for p in (A, B))
    ikA = {"N": ("wrN" in A) or ("wrN" in B), "F": ("wrF" in A) or ("wrF" in B)}
    ikL = {"N": ("akN" in A) or ("akN" in B), "F": ("akF" in A) or ("akF" in B)}
    # si un miembro solo existe en una de las dos posturas, se completa
    for p in (A, B):
        if hasAF and not (("shF" in p) or ("wrF" in p) or ("faF" in p)): p["shF"] = p.get("shN", 4)
        if hasLF and not (("hpF" in p) or ("akF" in p) or ("snF" in p)): p["hpF"] = p.get("hpN", 2)
    a, ra = slots(e, A, ikA, ikL)
    b, rb = slots(e, B, ikA, ikL)
    # un miembro estirado no define hacia donde dobla: se copia de la otra
    # postura para que la interpolacion no doble la rodilla al lado erroneo
    for base in set(ra) | set(rb):
        if ra.get(base) and not rb.get(base): a[base + 2] = b[base + 2]
        elif rb.get(base) and not ra.get(base): b[base + 2] = a[base + 2]
    # desenrollado de angulos
    ang = [2, 3, 6, 9, 12, 15, 16, 17, 18, 19]
    if not ikA["N"]: ang += [4, 5]
    if not ikA["F"]: ang += [7, 8]
    if not ikL["N"]: ang += [10, 11]
    if not ikL["F"]: ang += [13, 14]
    for i in ang: b[i] = unwrap(a[i], b[i])
    mode = ((1 if ikA["N"] else 0) | (2 if ikA["F"] else 0) |
            (4 if ikL["N"] else 0) | (8 if ikL["F"] else 0) |
            (16 if hasAF else 0) | (32 if hasLF else 0) | (64 if front else 0))
    gp = e.get("gp") or {}
    gps = []
    for k in sorted(gp):
        val = gp[k]
        if isinstance(val, str): val = GRIP.get(val, 0)
        gps.append("%s=%s" % (k, round(float(val), 3)))
    sh = e.get("shadow") or (0, 0)
    same = all(abs(a[i] - b[i]) < 1e-6 for i in range(20))
    return dict(
        id=e["id"], mode=mode,
        foot=FOOT[e["foot"]], footF=FOOT.get(e.get("footF"), -1),
        floorN=e.get("floorN", -1.0), floorF=e.get("floorF", -1.0),
        shx=sh[0], shr=sh[1],
        gear="|".join(e["gear"]), gp=",".join(gps),
        prim="|".join(e["muscle"]["prim"]), sec="|".join(e["muscle"]["sec"]),
        a=a, b=b, same=same)


ALL = [build_ex(e) for e in F.EX]

# ---------- verificacion: la postura canonica dibuja lo mismo ----------
def resolve(d, v):
    """Replica del solver de Kotlin a partir de los 20 numeros."""
    mode = d["mode"]; front = bool(mode & 64)
    hip = (v[0], v[1]); up = F.hUp(v[2]); rt = (-up[1], up[0])
    sh = F.add(hip, F.mul(up, F.T))
    shN = F.add(sh, F.mul(rt, F.SHW)) if front else sh
    shF = F.add(sh, F.mul(rt, -F.SHW)) if front else sh
    hpN = F.add(hip, F.mul(rt, F.HPW)) if front else F.add(hip, (0.3, 0))
    hpF = F.add(hip, F.mul(rt, -F.HPW)) if front else hip
    def arm(base, root, ik):
        if ik: return ik2b(root, (v[base], v[base + 1]), F.AU, F.AF, v[base + 2])
        el = F.add(root, F.mul(F.hDn(v[base]), F.AU))
        return el, F.add(el, F.mul(F.hDn(v[base + 1]), F.AF))
    def leg(base, root, ik):
        if ik: return ik2b(root, (v[base], v[base + 1]), F.LU, F.LF, v[base + 2])
        kn = F.add(root, F.mul(F.hDn(v[base]), F.LU))
        return kn, F.add(kn, F.mul(F.hDn(v[base + 1]), F.LF))
    out = dict(armN=arm(4, shN, mode & 1), legN=leg(10, hpN, mode & 4))
    out["armF"] = arm(7, shF, mode & 2) if mode & 16 else None
    out["legF"] = leg(13, hpF, mode & 8) if mode & 32 else None
    return out


bad = 0
for d, e in zip(ALL, F.EX):
    front = e["view"] == "front"
    for lab, p, v in (("inicio", e["pose"], d["a"]), ("fin", e["poseB"], d["b"])):
        ref = solve2(p, front); got = resolve(d, v)
        for k in ("armN", "armF", "legN", "legF"):
            if ref[k] is None or got[k] is None:
                if (ref[k] is None) != (got[k] is None):
                    print("!! %s %s %s presencia" % (e["id"], lab, k)); bad += 1
                continue
            for i in (0, 1):
                if F.hyp(ref[k][i], got[k][i]) > 0.01:
                    print("!! %s %s %s[%d] %.3f" % (e["id"], lab, k, i, F.hyp(ref[k][i], got[k][i])))
                    bad += 1
print("verificacion de la forma canonica: %d fallos" % bad)
if bad: sys.exit(1)

# ---------- emision ----------
CHUNK = 19
out = []
out.append(u"""package com.jotam.mispasos.ui.gym

/* =============================================================
   FORJA - datos de las 150 figuras (v3.0)
   GENERADO por proto/figuras-v3/emit_kt.py  -  no editar a mano.

   Cada ejercicio guarda dos posturas de 20 numeros (inicio y fin).
   Ver ForjaFig.kt para el significado de cada hueco y de `mode`.
   ============================================================= */

private fun fx(
    id: String, mode: Int, foot: Int, footF: Int,
    floorN: Float, floorF: Float, shx: Float, shr: Float,
    gear: String, gp: String, prim: String, sec: String,
    a: FloatArray, b: FloatArray
): FEx = FEx(id, mode, foot, footF, floorN, floorF, shx, shr, gear, gp, prim, sec, a, b)
""")

names = []
for i in range(0, len(ALL), CHUNK):
    part = ALL[i:i + CHUNK]
    nm = "forjaPart%d" % (i // CHUNK + 1)
    names.append(nm)
    out.append(u"private fun %s(): List<FEx> = listOf(" % nm)
    for d in part:
        out.append(u'    fx("%s", %d, %d, %d, %s, %s, %s, %s,' % (
            d["id"], d["mode"], d["foot"], d["footF"],
            fmt(d["floorN"]), fmt(d["floorF"]), fmt(d["shx"]), fmt(d["shr"])))
        out.append(u'        "%s", "%s", "%s", "%s",' % (d["gear"], d["gp"], d["prim"], d["sec"]))
        out.append(u'        floatArrayOf(%s),' % ", ".join(fmt(x) for x in d["a"]))
        out.append(u'        floatArrayOf(%s)),' % ", ".join(fmt(x) for x in d["b"]))
    out[-1] = out[-1][:-1] + u")"
    out.append(u"")

out.append(u"internal val FORJA_FIGS: Map<String, FEx> by lazy {")
out.append(u"    val l = ArrayList<FEx>(%d)" % len(ALL))
for nm in names:
    out.append(u"    l.addAll(%s())" % nm)
out.append(u"    l.associateBy { it.id }")
out.append(u"}")
out.append(u"")

DEST = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                    "..", "..", "app", "src", "main", "java", "com",
                    "jotam", "mispasos", "ui", "gym", "ForjaFigData.kt")
DEST = os.path.normpath(DEST)
io.open(DEST, "w", encoding="utf-8", newline="\n").write(u"\n".join(out))
print("escrito %s  (%d ejercicios, %d funciones, %.1f KB)" %
      (DEST, len(ALL), len(names), os.path.getsize(DEST) / 1024.0))
iso = [d["id"] for d in ALL if d["same"]]
print("isometricos (una sola postura): %s" % ", ".join(iso))
