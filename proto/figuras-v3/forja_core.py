# -*- coding: utf-8 -*-
"""FORJA v7 - nucleo: helpers de pose, validacion y emision a JS."""
import math, json
D2R = math.pi / 180
T, AU, AF, LU, LF, G = 15.8, 8.8, 8.3, 11.4, 10.3, 57.0
SHW, HPW = 3.55, 2.35

MUS_ES = {
    "chest": "Pectoral", "delt": "Deltoides", "tri": "Triceps", "bi": "Biceps",
    "lats": "Dorsal ancho", "traps": "Trapecio", "lowback": "Zona lumbar",
    "abs": "Abdomen", "obli": "Oblicuos", "quads": "Cuadriceps",
    "hams": "Isquiotibiales", "glute": "Gluteos", "calf": "Gemelos",
    "tibia": "Tibial", "forearm": "Antebrazos", "adduct": "Aductores",
    "abduct": "Abductores",
}

EX = []


def E(id, name, group, prim, sec, gear=None, gp=None, pose=None,
      view="side", foot="plant", footF=None, shadow=(30, 11),
      floorN=None, floorF=None, note=""):
    """prim/sec = listas de claves de musculo."""
    e = dict(id=id, name=name, group=group, view=view, foot=foot,
             muscle=dict(prim=list(prim), sec=list(sec)),
             prim=", ".join(MUS_ES[m] for m in prim),
             sec=", ".join(MUS_ES[m] for m in sec) if sec else "-",
             gear=gear or [], pose=pose or {}, poseB=dict(pose or {}), note=note)
    if gp: e["gp"] = gp
    if footF: e["footF"] = footF
    if shadow: e["shadow"] = list(shadow)
    if floorN is not None: e["floorN"] = floorN
    if floorF is not None: e["floorF"] = floorF
    EX.append(e)
    return e


# ---------- replica exacta del motor JS ----------
def hUp(a): return (math.sin(a * D2R), -math.cos(a * D2R))
def hDn(a): return (math.sin(a * D2R), math.cos(a * D2R))
def add(a, b): return (a[0] + b[0], a[1] + b[1])
def sub(a, b): return (a[0] - b[0], a[1] - b[1])
def mul(a, k): return (a[0] * k, a[1] * k)
def hyp(a, b): return math.hypot(a[0] - b[0], a[1] - b[1])


def ik2(root, eff, l1, l2, pref):
    dx, dy = eff[0] - root[0], eff[1] - root[1]
    d = math.hypot(dx, dy)
    mx, mn = l1 + l2 - 1e-3, abs(l1 - l2) + 1e-3
    e = [eff[0], eff[1]]
    clipped = None
    if d > mx:
        e = [root[0] + dx / d * mx, root[1] + dy / d * mx]; clipped = "lejos"; d = mx
    elif d < mn:
        e = [root[0] + dx / d * mn, root[1] + dy / d * mn]; clipped = "cerca"; d = mn
    dx, dy = e[0] - root[0], e[1] - root[1]
    a = math.acos(max(-1, min(1, (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d))))
    b = math.atan2(dy, dx)
    c1 = (root[0] + l1 * math.cos(b + a), root[1] + l1 * math.sin(b + a))
    c2 = (root[0] + l1 * math.cos(b - a), root[1] + l1 * math.sin(b - a))
    m = ((root[0] + e[0]) / 2, (root[1] + e[1]) / 2)
    p = hDn(pref)
    d1 = (c1[0] - m[0]) * p[0] + (c1[1] - m[1]) * p[1]
    d2 = (c2[0] - m[0]) * p[0] + (c2[1] - m[1]) * p[1]
    return (c1 if d1 >= d2 else c2, tuple(e), clipped)


def armOf(p, s, root):
    if ("wr" + s) in p:
        return ik2(root, p["wr" + s], AU, AF, p.get("eb" + s, -60))
    sa = p.get("sh" + s, 4); fa = p.get("fa" + s, sa)
    el = add(root, mul(hDn(sa), AU))
    return (el, add(el, mul(hDn(fa), AF)), None)


def legOf(p, s, root):
    if ("ak" + s) in p:
        return ik2(root, p["ak" + s], LU, LF, p.get("kb" + s, 90))
    ha = p.get("hp" + s, 2); sn = p.get("sn" + s, ha)
    kn = add(root, mul(hDn(ha), LU))
    return (kn, add(kn, mul(hDn(sn), LF)), None)


def solve(p, front=False):
    hip = (p["px"], p["py"]); to = p.get("to", 0)
    up = hUp(to); rt = (-up[1], up[0])
    sh = add(hip, mul(up, T))
    shN = add(sh, mul(rt, SHW)) if front else sh
    shF = add(sh, mul(rt, -SHW)) if front else sh
    hpN = add(hip, mul(rt, HPW)) if front else add(hip, (0.3, 0))
    hpF = add(hip, mul(rt, -HPW)) if front else hip
    out = dict(hip=hip, sh=sh, shN=shN, shF=shF, hpN=hpN, hpF=hpF)
    out["armN"] = armOf(p, "N", shN)
    out["legN"] = legOf(p, "N", hpN)
    hasAF = ("shF" in p) or ("wrF" in p)
    hasLF = ("hpF" in p) or ("akF" in p)
    out["armF"] = armOf(p, "F", shF) if (hasAF or front) else None
    out["legF"] = legOf(p, "F", hpF) if (hasLF or front) else None
    return out


def apply_pb(PB):
    """PB[id] = (deltas, swap). poseB = pose + deltas.
    Si swap, la pose que ya estaba pasa a ser el FIN y los deltas el INICIO."""
    faltan = []
    for e in EX:
        item = PB.get(e["id"])
        if item is None:
            faltan.append(e["id"]); continue
        deltas, swap = item
        otra = dict(e["pose"]); otra.update(deltas)
        if swap:
            e["poseB"] = e["pose"]; e["pose"] = otra
        else:
            e["poseB"] = otra
    if faltan:
        print("SIN segunda pose (%d): %s" % (len(faltan), ", ".join(faltan)))
    return faltan


# ---------- validacion ----------
def check(e):
    front = e["view"] == "front"
    w = []
    for etiqueta, p in (("inicio", e["pose"]), ("fin", e["poseB"])):
        f, ww = check_pose(e, p, front)
        w += ["[%s] %s" % (etiqueta, x) for x in ww]
    return solve(e["pose"], front), w


def check_pose(e, p, front):
    f = solve(p, front)
    w = []
    def inb(pt, lo=2.0, hi=62.0):
        return lo <= pt[0] <= hi and lo <= pt[1] <= hi
    named = [("hombro", f["sh"]), ("cadera", f["hip"])]
    for side, ak, ar, lg in (("N", "N", f["armN"], f["legN"]), ("F", "F", f["armF"], f["legF"])):
        if ar:
            named += [("codo" + side, ar[0]), ("muneca" + side, ar[1])]
            if ar[2]: w.append("brazo%s efector fuera de alcance (%s)" % (side, ar[2]))
            if hyp(f["shN" if side == "N" else "shF"], ar[0]) < 3.4:
                w.append("codo%s pegado al hombro" % side)
            if hyp(ar[0], ar[1]) < 3.0:
                w.append("muneca%s pegada al codo" % side)
        if lg:
            named += [("rodilla" + side, lg[0]), ("tobillo" + side, lg[1])]
            if lg[2]: w.append("pierna%s efector fuera de alcance (%s)" % (side, lg[2]))
            if hyp(f["hpN" if side == "N" else "hpF"], lg[0]) < 4.0:
                w.append("rodilla%s pegada a la cadera" % side)
    for nm, pt in named:
        if not inb(pt):
            w.append("%s fuera del lienzo (%.1f,%.1f)" % (nm, pt[0], pt[1]))
    # pies: no atravesar el suelo
    for side, lg, fl in (("N", f["legN"], e.get("floorN")), ("F", f["legF"], e.get("floorF"))):
        if not lg: continue
        ftk = e.get("footF") if side == "F" else e["foot"]
        ftk = ftk or e["foot"]
        ground = fl if fl is not None else G
        if ftk in ("plant", "tiptoe") and lg[1][1] > ground - 1.2:
            w.append("tobillo%s hundido en el suelo (%.1f > %.1f)" % (side, lg[1][1], ground - 1.2))
        if ftk == "plant" and lg[1][1] < ground - 7.0:
            w.append("tobillo%s flotando (%.1f, suelo %.1f)" % (side, lg[1][1], ground))
    for side, ar, lg in (("N", f["armN"], f["legN"]), ("F", f["armF"], f["legF"])):
        if ar and ar[0][1] > G + 1.2:
            w.append("codo%s bajo el suelo (%.1f)" % (side, ar[0][1]))
        if lg and lg[0][1] > G + 1.2:
            w.append("rodilla%s bajo el suelo (%.1f)" % (side, lg[0][1]))
    # cabeza dentro del lienzo
    to = p.get("to", 0)
    up = hUp(to)
    head = add(add(f["sh"], mul(up, 0.4)), mul(hUp(to + p.get("hd", 0)), 4.35 * 0.93 + 3.3))
    if not inb(head, 1.0, 63.0):
        w.append("cabeza fuera del lienzo (%.1f,%.1f)" % head)
    return f, w


def report():
    bad = 0
    for e in EX:
        f, w = check(e)
        if w:
            bad += 1
            print("[%s] %s" % (e["id"], e["name"]))
            for x in w: print("    - " + x)
    print("=" * 50)
    print("total %d ejercicios, %d con avisos" % (len(EX), bad))
    return bad


def js_ex():
    out = []
    for e in EX:
        d = {k: v for k, v in e.items() if k != "note"}
        out.append(json.dumps(d, ensure_ascii=False, separators=(",", ":")))
    return "[\n" + ",\n".join(out) + "\n]"
