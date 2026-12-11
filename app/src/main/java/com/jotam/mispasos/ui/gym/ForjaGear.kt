package com.jotam.mispasos.ui.gym

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/* =============================================================
   FORJA — equipo de gimnasio (v3.0)
   Cada pieza se dibuja en la capa 0 (DETRAS de la figura: bancos,
   torres, suelo) o en la capa 1 (DELANTE: barras, mancuernas,
   almohadillas que tapan al muñeco).
   ============================================================= */

private fun fRr(x: Float, y: Float, w: Float, h: Float, rIn: Float): Path {
    val r = min(rIn, min(abs(w) / 2f, abs(h) / 2f))
    val p = Path()
    p.moveTo(x + r, y)
    p.lineTo(x + w - r, y)
    p.quadraticBezierTo(x + w, y, x + w, y + r)
    p.lineTo(x + w, y + h - r)
    p.quadraticBezierTo(x + w, y + h, x + w - r, y + h)
    p.lineTo(x + r, y + h)
    p.quadraticBezierTo(x, y + h, x, y + h - r)
    p.lineTo(x, y + r)
    p.quadraticBezierTo(x, y, x + r, y)
    p.close()
    return p
}

private fun DrawScope.fPadRect(x: Float, y: Float, w: Float, h: Float, r: Float, C: FPal) {
    val p = fRr(x, y, w, h, r)
    drawPath(p, C.pad)
    drawPath(p, C.padE, style = Stroke(0.28f))
}

private fun DrawScope.fMetalRect(x: Float, y: Float, w: Float, h: Float, r: Float, C: FPal) {
    val p = fRr(x, y, w, h, r)
    val hh = if (abs(h) < 0.05f) 0.05f else h
    drawPath(p, Brush.linearGradient(listOf(C.metalL, C.metalD), Offset(x, y), Offset(x, y + hh)))
    drawPath(p, C.metalD, style = Stroke(0.24f))
}

private fun DrawScope.fPadBar(p0: Offset, p1: Offset, w: Float, C: FPal) {
    drawLine(C.padE, p0, p1, w + 0.5f, StrokeCap.Round)
    drawLine(C.pad, p0, p1, w, StrokeCap.Round)
}

private fun DrawScope.fMetalBar(p0: Offset, p1: Offset, w: Float, C: FPal) {
    drawLine(C.metalD, p0, p1, w + 0.35f, StrokeCap.Round)
    drawLine(C.metal, p0, p1, w, StrokeCap.Round)
}

private fun DrawScope.fCableLine(p0: Offset, p1: Offset, C: FPal) {
    drawLine(C.cable, p0, p1, 0.55f, StrokeCap.Round)
}

private fun DrawScope.fPulley(c: Offset, C: FPal) {
    drawCircle(C.metal, 1.35f, c)
    drawCircle(C.metalD, 1.35f, c, style = Stroke(0.28f))
    drawCircle(C.metalD, 0.45f, c)
}

private fun DrawScope.fPlate(c: Offset, r: Float, C: FPal) {
    drawCircle(
        Brush.linearGradient(C.plate, Offset(c.x, c.y - r), Offset(c.x, c.y + r)), r, c
    )
    drawCircle(C.plateRim, r, c, style = Stroke(0.4f))
    drawCircle(C.plateRim, r * 0.58f, c, style = Stroke(0.26f))
    drawCircle(C.collar, 1.0f, c)
    drawCircle(C.barTip, 0.5f, c)
}

private fun DrawScope.fFist(c: Offset, C: FPal) {
    drawCircle(C.fist, 1.38f, c)
    drawCircle(C.outline, 1.38f, c, style = Stroke(0.3f))
}

private fun DrawScope.fRoller(c: Offset, C: FPal, r: Float = 2.15f) {
    drawCircle(C.rollerE, r, c)
    drawCircle(C.roller, r * 0.72f, c)
    drawCircle(C.metalD, r, c, style = Stroke(0.22f))
}

private fun DrawScope.fTower(x: Float, y0: Float, y1: Float, C: FPal) {
    fMetalRect(x - 2.6f, y0, 5.2f, y1 - y0, 0.5f, C)
    var y = y0 + 2.0f
    while (y < y1 - 0.6f) {
        drawLine(C.metalD, Offset(x - 2.0f, y), Offset(x + 2.0f, y), 0.2f)
        y += 2.0f
    }
}

private fun DrawScope.fDumbbell(c: Offset, C: FPal, vert: Boolean, r: Float = 1.75f, half: Float = 2.4f) {
    val a = if (vert) Offset(c.x, c.y - half) else Offset(c.x - half, c.y)
    val b = if (vert) Offset(c.x, c.y + half) else Offset(c.x + half, c.y)
    drawLine(C.barMetal, a, b, 0.9f, StrokeCap.Round)
    fPlate(a, r, C)
    fPlate(b, r, C)
    fFist(c, C)
}

private fun DrawScope.fKettle(c: Offset, C: FPal) {
    val arc = Path()
    arc.arcTo(
        androidx.compose.ui.geometry.Rect(c.x - 1.5f, c.y + 0.2f - 1.5f, c.x + 1.5f, c.y + 0.2f + 1.5f),
        207f, 126f, true
    )
    drawPath(arc, C.metalD, style = Stroke(0.7f))
    val cc = Offset(c.x, c.y + 2.6f)
    drawCircle(
        Brush.linearGradient(C.plate, Offset(c.x, c.y + 0.5f), Offset(c.x, c.y + 4.7f)), 2.15f, cc
    )
    drawCircle(C.plateRim, 2.15f, cc, style = Stroke(0.3f))
    fFist(c, C)
}

private fun fTorsoAxis(f: FFig): Pair<Offset, Offset> {
    val d = f.sh - f.hip
    val l = hypot(d.x, d.y).let { if (it < 1e-6f) 1f else it }
    val n = Offset(d.x / l, d.y / l)
    return n to Offset(-n.y, n.x)
}

private fun DrawScope.fLegsDown(x0: Float, x1: Float, ytop: Float, C: FPal) {
    fMetalRect(x0 - 0.7f, ytop, 1.5f, FG - ytop, 0.3f, C)
    fMetalRect(x1 - 0.8f, ytop, 1.5f, FG - ytop, 0.3f, C)
    fMetalRect(x0 - 2.2f, FG - 1.3f, 4.6f, 1.5f, 0.5f, C)
    fMetalRect(x1 - 2.3f, FG - 1.3f, 4.6f, 1.5f, 0.5f, C)
}

private fun DrawScope.fBenchPad(
    f: FFig, C: FPal, back: Float, fwd: Float, off: Float, w: Float
): Pair<Offset, Offset> {
    val (d, n) = fTorsoAxis(f)
    val b = n * -off
    val p0 = f.hip + b - d * back
    val p1 = f.sh + b + d * fwd
    fPadBar(p0, p1, w, C)
    return p0 to p1
}

/* ---------------- reparto por nombre ---------------- */

internal fun DrawScope.fGear(ex: FEx, f: FFig, C: FPal, layer: Int) {
    for (g in ex.gear) {
        if (fGearA(g, ex, f, C, layer)) continue
        if (fGearB(g, ex, f, C, layer)) continue
        fGearC(g, ex, f, C, layer)
    }
}

/** Pesos que van en la mano y bancos. */
private fun DrawScope.fGearA(g: String, ex: FEx, f: FFig, C: FPal, layer: Int): Boolean {
    val w = f.armN.e
    when (g) {
        "plate" -> if (layer == 1) {
            fPlate(Offset(w.x + ex.gp("dx", 0.9f), w.y + ex.gp("dy", -0.15f)), ex.gp("r", 3.35f), C)
            fFist(w, C)
        }
        "plate2" -> if (layer == 1) {
            f.armF?.let {
                fPlate(Offset(it.e.x + ex.gp("dx", 0.9f), it.e.y + ex.gp("dy", -0.15f)), ex.gp("r", 3.35f), C)
                fFist(it.e, C)
            }
            fPlate(Offset(w.x + ex.gp("dx", 0.9f), w.y + ex.gp("dy", -0.15f)), ex.gp("r", 3.35f), C)
            fFist(w, C)
        }
        "barback" -> if (layer == 0) {
            val c = f.sh + f.up * ex.gp("up", 1.4f) + Offset(ex.gp("dx", -0.8f), 0f)
            fMetalBar(Offset(c.x - 5.6f, c.y), Offset(c.x + 5.6f, c.y), 1.0f, C)
            fPlate(Offset(c.x - 5.3f, c.y), 2.5f, C)
            fPlate(Offset(c.x + 5.3f, c.y), 2.5f, C)
        }
        "barfront" -> if (layer == 1) {
            val c = f.sh + f.up * ex.gp("up", 0.6f) + Offset(ex.gp("dx", 2.4f), 0f)
            fMetalBar(Offset(c.x - 5.6f, c.y), Offset(c.x + 5.6f, c.y), 1.0f, C)
            fPlate(Offset(c.x - 5.3f, c.y), 2.5f, C)
            fPlate(Offset(c.x + 5.3f, c.y), 2.5f, C)
        }
        "db" -> if (layer == 1) fDumbbell(w, C, ex.gp("vert", 1f) != 0f, ex.gp("r", 1.75f))
        "db2" -> if (layer == 1) {
            val v = ex.gp("vert", 1f) != 0f
            f.armF?.let { fDumbbell(it.e, C, v, ex.gp("r", 1.75f)) }
            fDumbbell(w, C, v, ex.gp("r", 1.75f))
        }
        "dbfront" -> if (layer == 1) {
            val v = ex.gp("vert", 1f) != 0f
            f.armF?.let { fDumbbell(it.e, C, v, ex.gp("r", 1.75f)) }
            fDumbbell(w, C, v, ex.gp("r", 1.75f))
        }
        "kb" -> if (layer == 1) fKettle(w, C)
        "fists" -> {}
        "plateheld" -> if (layer == 1) {
            val c = Offset(w.x + ex.gp("dx", 1.4f), w.y + ex.gp("dy", 0f))
            val rx = ex.gp("r", 1.05f)
            val ry = ex.gp("ry", 3.6f)
            val tl = Offset(c.x - rx, c.y - ry)
            val sz = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f)
            drawOval(
                Brush.linearGradient(C.plate, Offset(c.x - 1f, c.y - 3.6f), Offset(c.x + 1f, c.y + 3.6f)),
                tl, sz
            )
            drawOval(C.plateRim, tl, sz, style = Stroke(0.32f))
            fFist(w, C)
            f.armF?.let { fFist(it.e, C) }
        }
        "trapbar" -> if (layer == 1) {
            fMetalBar(Offset(w.x - 3.6f, w.y - 0.2f), Offset(w.x + 3.6f, w.y - 0.2f), 0.7f, C)
            fPlate(Offset(w.x - 3.9f, FG - 3.6f), 3.4f, C)
            fPlate(Offset(w.x + 3.9f, FG - 3.6f), 3.4f, C)
            fMetalBar(Offset(w.x - 3.6f, w.y - 0.2f), Offset(w.x - 3.9f, FG - 3.6f), 0.6f, C)
            fMetalBar(Offset(w.x + 3.6f, w.y - 0.2f), Offset(w.x + 3.9f, FG - 3.6f), 0.6f, C)
            fFist(w, C)
        }
        "landmine" -> if (layer == 1) {
            val a = Offset(ex.gp("ax", 8f), FG - 1.2f)
            fMetalBar(a, Offset(w.x + 1.2f, w.y - 0.6f), 0.8f, C)
            fMetalRect(a.x - 2.2f, FG - 2.0f, 4.4f, 2.2f, 0.5f, C)
            fPlate(Offset(w.x + 2.4f, w.y - 1.0f), 2.3f, C)
            fFist(w, C)
        }
        "bbfront" -> if (layer == 1) {
            val w2 = f.armF?.e ?: w
            val y = (w.y + w2.y) / 2f
            val cx = (w.x + w2.x) / 2f
            fMetalBar(Offset(cx - 13f, y), Offset(cx + 13f, y), 1.0f, C)
            fPlate(Offset(cx - 12.6f, y), ex.gp("r", 3.9f), C)
            fPlate(Offset(cx + 12.6f, y), ex.gp("r", 3.9f), C)
            fFist(w, C)
            fFist(w2, C)
        }
        "dbmid" -> if (layer == 1) {
            val b = f.armF?.e ?: w
            fDumbbell(Offset((w.x + b.x) / 2f, (w.y + b.y) / 2f), C, true, ex.gp("r", 2.0f), 2.8f)
            fFist(w, C)
            fFist(b, C)
        }
        "benchflat" -> if (layer == 0) {
            val b = fBenchPad(f, C, ex.gp("back", 2.5f), ex.gp("fwd", 4.5f), ex.gp("off", 3.5f), 4.4f)
            fLegsDown(b.first.x, b.second.x, max(b.first.y, b.second.y) + 1.6f, C)
        }
        "benchback" -> if (layer == 0) {
            fBenchPad(f, C, ex.gp("back", 1.0f), ex.gp("fwd", 3.0f), ex.gp("off", 3.4f), 4.2f)
            fPadRect(f.hip.x - 6.2f, f.hip.y + 2.2f, ex.gp("sw", 10.5f), 3.4f, 1.2f, C)
            fMetalRect(f.hip.x - 2.4f, f.hip.y + 5.2f, 2.2f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 7.0f, FG - 1.4f, 15.5f, 1.6f, 0.6f, C)
        }
        "seatpad" -> if (layer == 0) {
            fPadRect(f.hip.x - ex.gp("sx", 6.6f), f.hip.y + 2.0f, ex.gp("sw", 10.2f), 3.4f, 1.2f, C)
            fMetalRect(f.hip.x - 2.6f, f.hip.y + 5.2f, 2.4f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 7.5f, FG - 1.4f, 17f, 1.6f, 0.6f, C)
        }
        "seatback" -> if (layer == 0) {
            fPadRect(f.hip.x - ex.gp("sx", 6.6f), f.hip.y + 2.0f, ex.gp("sw", 10.2f), 3.4f, 1.2f, C)
            fPadBar(Offset(f.hip.x - 2.0f, f.hip.y + 0.6f), Offset(f.sh.x - 2.2f, f.sh.y + 0.6f), 3.6f, C)
            fMetalRect(f.hip.x - 2.6f, f.hip.y + 5.2f, 2.4f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 7.5f, FG - 1.4f, 17f, 1.6f, 0.6f, C)
        }
        "preacher" -> if (layer == 0) {
            fPadRect(f.hip.x - 6.0f, f.hip.y + 2.0f, 10.0f, 3.4f, 1.2f, C)
            fMetalRect(f.hip.x - 2.6f, f.hip.y + 5.4f, 2.4f, FG - (f.hip.y + 5.4f), 0.5f, C)
            fMetalRect(f.hip.x - 7.0f, FG - 1.4f, 17f, 1.6f, 0.6f, C)
            fPadBar(
                Offset(f.shN.x + 1.4f, f.shN.y + 2.6f),
                Offset(f.armN.j.x + 2.2f, f.armN.j.y + 1.4f), 4.0f, C
            )
        }
        "hipbench" -> if (layer == 0) {
            val (d, n) = fTorsoAxis(f)
            val b = n * -3.6f
            fPadBar(f.sh + b - d * 3.0f, f.sh + b + d * 3.4f, 4.2f, C)
            fMetalRect(f.sh.x - 1.0f, f.sh.y + 4.2f, 2.0f, FG - (f.sh.y + 4.2f), 0.4f, C)
        }
        "benchbox" -> if (layer == 0) {
            val by = ex.gp("by", 44f)
            val x0 = ex.gp("bx", 14f)
            val bw = ex.gp("bw", 26f)
            fPadRect(x0, by, bw, 3.2f, 1.2f, C)
            fMetalRect(x0 + 1.2f, by + 3.2f, 1.6f, FG - by - 3.2f, 0.3f, C)
            fMetalRect(x0 + bw - 2.8f, by + 3.2f, 1.6f, FG - by - 3.2f, 0.3f, C)
            fMetalRect(x0 - 0.6f, FG - 1.4f, 5.2f, 1.6f, 0.5f, C)
            fMetalRect(x0 + bw - 4.6f, FG - 1.4f, 5.2f, 1.6f, 0.5f, C)
        }
        "highbench" -> if (layer == 0) {
            val by = ex.gp("by", 41f)
            val x0 = ex.gp("bx", 12f)
            val bw = ex.gp("bw", 30f)
            fPadRect(x0, by, bw, 3.4f, 1.2f, C)
            fMetalRect(x0 + 2f, by + 3.4f, 1.8f, FG - by - 3.4f, 0.3f, C)
            fMetalRect(x0 + bw - 3.8f, by + 3.4f, 1.8f, FG - by - 3.4f, 0.3f, C)
        }
        "step" -> if (layer == 0) {
            val ax = ex.gp("x", f.legN.e.x)
            val top = ex.gp("top", 55.3f)
            fMetalRect(ax - 3.8f, top, 8.4f, FG - top + 0.6f, 0.5f, C)
        }
        "box" -> if (layer == 0) {
            val top = ex.gp("top", 48.5f)
            val x = ex.gp("x", f.legN.e.x)
            fMetalRect(x - 5.0f, top, 11.5f, FG - top, 0.6f, C)
        }
        "mat" -> if (layer == 0) fPadRect(ex.gp("x0", 10f), FG - 1.5f, ex.gp("w", 44f), 1.7f, 0.7f, C)
        "wall" -> if (layer == 0) {
            val y0 = ex.gp("y0", 14f)
            fMetalRect(ex.gp("x", 6f) - 2.2f, y0, 2.6f, FG - y0, 0.3f, C)
        }
        else -> return false
    }
    return true
}

/** Máquinas de pierna y tronco. */
private fun DrawScope.fGearB(g: String, ex: FEx, f: FFig, C: FPal, layer: Int): Boolean {
    when (g) {
        "legext" -> if (layer == 1) {
            val knee = f.legN.j
            val ak = f.legN.e
            val d = ak - knee
            val l = hypot(d.x, d.y).let { if (it < 1e-6f) 1f else it }
            var perp = Offset(d.y / l, -d.x / l)
            if (perp.x < 0f) perp = -perp
            val roller = ak + perp * 1.7f
            fMetalBar(knee, roller, 1.3f, C)
            drawCircle(C.metal, 1.0f, knee)
            drawCircle(C.metalD, 1.0f, knee, style = Stroke(0.25f))
            fRoller(roller, C)
        }
        "legcurlm" -> if (layer == 1) {
            val hip = f.hip
            val knee = f.legN.j
            val ak = f.legN.e
            fPadRect(hip.x + 3.4f, hip.y - 3.0f, max(2f, knee.x - hip.x - 1.0f), 2.5f, 0.9f, C)
            fMetalBar(Offset(knee.x - 1.0f, hip.y - 3.0f), Offset(knee.x - 1.0f, hip.y - 6.8f), 0.9f, C)
            val d = ak - knee
            val l = hypot(d.x, d.y).let { if (it < 1e-6f) 1f else it }
            var perp = Offset(-d.y / l, d.x / l)
            if (perp.x > 0f) perp = -perp
            val roller = ak + perp * 1.6f
            fMetalBar(knee, roller, 1.2f, C)
            fRoller(roller, C)
        }
        "proncurl" -> if (layer == 1) {
            val knee = f.legN.j
            val ak = f.legN.e
            val d = ak - knee
            val l = hypot(d.x, d.y).let { if (it < 1e-6f) 1f else it }
            var perp = Offset(-d.y / l, d.x / l)
            if (perp.y > 0f) perp = -perp
            val roller = ak + perp * 1.8f
            fMetalBar(knee, roller, 1.2f, C)
            fRoller(roller, C)
        }
        "calfseat" -> if (layer == 1) {
            val k = f.legN.j
            fPadRect(k.x - 3.2f, k.y - 4.6f, 7.0f, 2.6f, 0.9f, C)
            fMetalBar(Offset(k.x + 0.3f, k.y - 4.6f), Offset(k.x + 0.3f, k.y - 9.0f), 1.0f, C)
            fPlate(Offset(k.x + 0.3f, k.y - 10.6f), 2.6f, C)
        }
        "legpressm" -> if (layer == 0) {
            fPadRect(f.hip.x - 2.4f, f.hip.y - 1.0f, 7.0f, 7.0f, 1.0f, C)
            val (d, n) = fTorsoAxis(f)
            fPadBar(f.hip + n * -3.4f, f.sh + n * -3.4f + d * 3.2f, 4.4f, C)
            fMetalRect(f.hip.x - 4.0f, FG - 2.0f, 26f, 2.2f, 0.6f, C)
        } else {
            val ak = f.legN.e
            val kn = f.legN.j
            val dv = ak - kn
            val l = hypot(dv.x, dv.y).let { if (it < 1e-6f) 1f else it }
            val d = Offset(dv.x / l, dv.y / l)
            val plt = ak + d * 2.0f
            withTransform({
                translate(plt.x, plt.y)
                rotate(atan2(d.y, d.x) / 0.017453292f, Offset.Zero)
            }) { fMetalRect(-0.9f, -6.5f, 1.8f, 13f, 0.4f, C) }
            fPlate(plt + d * 2.6f, 3.0f, C)
        }
        "hackm" -> if (layer == 0) {
            val (d, n) = fTorsoAxis(f)
            fPadBar(f.hip + n * -3.6f, f.sh + n * -3.6f + d * 3.0f, 4.6f, C)
            fMetalRect(ex.gp("rx", 13f), 10f, 2.0f, FG - 10f, 0.4f, C)
            fMetalRect(f.hip.x - 9f, FG - 1.6f, 26f, 1.8f, 0.5f, C)
        } else {
            fPadBar(Offset(f.shN.x - 2.0f, f.shN.y - 2.6f), Offset(f.shN.x + 4.4f, f.shN.y - 2.6f), 3.4f, C)
        }
        "smith" -> if (layer == 0) {
            val x0 = ex.gp("x0", 15f)
            val x1 = ex.gp("x1", 44f)
            fMetalRect(x0, 6f, 1.6f, FG - 6f, 0.3f, C)
            fMetalRect(x1, 6f, 1.6f, FG - 6f, 0.3f, C)
            fMetalRect(x0 - 2.4f, FG - 1.6f, 7f, 1.8f, 0.5f, C)
            fMetalRect(x1 - 2.4f, FG - 1.6f, 7f, 1.8f, 0.5f, C)
        }
        "abdm" -> if (layer == 0) {
            fPadRect(f.hip.x - 5.4f, f.hip.y + 2.0f, 10.8f, 3.4f, 1.2f, C)
            fPadBar(Offset(f.hip.x, f.hip.y + 0.6f), Offset(f.sh.x, f.sh.y + 0.8f), 3.8f, C)
            fMetalRect(f.hip.x - 1.2f, f.hip.y + 5.2f, 2.4f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 8f, FG - 1.4f, 17f, 1.6f, 0.6f, C)
        } else {
            val a = f.legN.j
            val b = f.legF?.j ?: a
            if (ex.gp("inner", 0f) != 0f) {
                fPadRect(a.x - 4.0f, a.y - 2.2f, 3.0f, 5.4f, 1.0f, C)
                fPadRect(b.x + 1.0f, b.y - 2.2f, 3.0f, 5.4f, 1.0f, C)
            } else {
                fPadRect(a.x + 1.0f, a.y - 2.2f, 3.0f, 5.4f, 1.0f, C)
                fPadRect(b.x - 4.0f, b.y - 2.2f, 3.0f, 5.4f, 1.0f, C)
            }
        }
        "kickbackm" -> if (layer == 0) {
            fPadBar(Offset(f.sh.x + 2.6f, f.sh.y - 1.0f), Offset(f.sh.x + 2.6f, f.hip.y + 1.0f), 4.0f, C)
            fMetalRect(f.sh.x + 4.0f, 6f, 1.8f, FG - 6f, 0.4f, C)
            fMetalRect(f.hip.x - 8f, FG - 1.4f, 20f, 1.6f, 0.6f, C)
        } else {
            val k = f.legN.j
            fPadRect(k.x - 1.0f, k.y - 3.4f, 4.6f, 2.6f, 0.9f, C)
        }
        "backextm" -> if (layer == 0) {
            fPadRect(f.hip.x - 2.6f, f.hip.y + 1.6f, 6.4f, 3.2f, 1.1f, C)
            fMetalRect(f.hip.x - 1.0f, f.hip.y + 4.6f, 2.2f, FG - (f.hip.y + 4.6f), 0.5f, C)
            fMetalRect(f.hip.x - 8f, FG - 1.4f, 20f, 1.6f, 0.6f, C)
            val ak = f.legN.e
            fRoller(Offset(ak.x - 2.0f, ak.y - 1.4f), C, 1.6f)
            fRoller(Offset(ak.x - 2.0f, ak.y + 2.0f), C, 1.6f)
        }
        "glutemach" -> if (layer == 0) {
            fPadBar(Offset(f.sh.x - 1.4f, f.sh.y - 1.2f), Offset(f.sh.x - 1.4f, f.sh.y + 4.0f), 4.2f, C)
            fMetalRect(f.hip.x - 10f, FG - 1.4f, 24f, 1.6f, 0.6f, C)
        }
        "assist" -> if (layer == 0) {
            val k = f.legN.j
            fPadRect(k.x - 3.6f, k.y + 0.6f, 8.0f, 2.6f, 1.0f, C)
            fMetalRect(k.x - 1.0f, k.y + 3.2f, 2.0f, FG - (k.y + 3.2f), 0.4f, C)
        }
        "thighpad" -> if (layer == 1) {
            val h = f.hip
            val k = f.legN.j
            fPadRect(h.x + 3.2f, h.y - 3.2f, max(3f, k.x - h.x - 1.4f), 2.6f, 0.9f, C)
            fMetalBar(Offset(k.x - 1.4f, h.y - 3.2f), Offset(k.x - 1.4f, h.y - 7.4f), 0.9f, C)
        }
        "kneeband" -> if (layer == 1) {
            val a = f.legN.j
            val b = f.legF?.j ?: a
            val m = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
            val p = Path()
            p.moveTo(a.x - 1.6f, a.y)
            p.quadraticBezierTo(m.x, m.y + 1.0f, b.x + 1.6f, b.y)
            drawPath(p, C.bandC, style = Stroke(1.4f, cap = StrokeCap.Round))
        }
        "ankhold" -> if (layer == 1) {
            val a = f.legN.e
            fRoller(Offset(a.x - 0.4f, a.y - 2.2f), C, 1.7f)
            fMetalRect(a.x - 3.0f, a.y + 1.0f, 7.0f, 2.0f, 0.5f, C)
        }
        "footplate" -> if (layer == 0) {
            val a = f.legN.e
            fMetalRect(a.x + 1.6f, a.y - 4.0f, 2.2f, 9.0f, 0.4f, C)
        }
        "beltw" -> if (layer == 1) {
            val h = f.hip
            val y = ex.gp("wy", FG - 4.2f)
            fPadBar(Offset(h.x - 2.4f, h.y + 0.4f), Offset(h.x + 2.4f, h.y + 0.4f), 1.6f, C)
            fCableLine(Offset(h.x + 0.4f, h.y + 1.2f), Offset(h.x + 0.4f, y - 3.0f), C)
            fPlate(Offset(h.x + 0.4f, y), 3.0f, C)
        }
        "backplate" -> if (layer == 1) {
            val (_, n) = fTorsoAxis(f)
            val c = Offset((f.hip.x + f.sh.x) / 2f, (f.hip.y + f.sh.y) / 2f) + n * -3.4f
            withTransform({ translate(c.x, c.y); rotate(ex.gp("rot", 0.5f) / 0.017453292f, Offset.Zero) }) {
                fMetalRect(-3.4f, -1.1f, 6.8f, 2.2f, 0.5f, C)
            }
        }
        "rackposts" -> if (layer == 0) {
            val w = f.armN.e
            fMetalRect(w.x - 8.4f, w.y - 2f, 1.8f, FG - w.y + 2f, 0.3f, C)
            fMetalRect(w.x + 6.6f, w.y - 2f, 1.8f, FG - w.y + 2f, 0.3f, C)
        }
        else -> return false
    }
    return true
}

/** Poleas, cables y máquinas de tren superior. */
private fun DrawScope.fGearC(g: String, ex: FEx, f: FFig, C: FPal, layer: Int) {
    val w = f.armN.e
    when (g) {
        "cable" -> {
            val cx = ex.gp("cx", 9f)
            val cy = ex.gp("cy", 14f)
            if (layer == 0) {
                if (ex.gp("h", 1f) != 0f) fTower(cx, ex.gp("sy", 30f), FG - 1.0f, C)
                if (ex.gp("post", 1f) != 0f) {
                    val ty = ex.gp("ty", 10f)
                    fMetalRect(cx - 3.4f, ty, 1.6f, FG - ty, 0.3f, C)
                }
                fPulley(Offset(cx, cy), C)
            } else {
                fCableLine(Offset(cx, cy), Offset(w.x + ex.gp("hx", 0f), w.y + ex.gp("hy", 0f)), C)
                when (ex.gp("grip", 0f)) {
                    0f -> fMetalBar(Offset(w.x - 0.6f, w.y - 2.6f), Offset(w.x - 0.6f, w.y + 2.6f), 0.8f, C)
                    1f -> {
                        fCableLine(w, Offset(w.x + 1.0f, w.y + 2.8f), C)
                        fCableLine(w, Offset(w.x - 0.6f, w.y + 2.8f), C)
                    }
                }
                fFist(w, C)
                f.armF?.let { fFist(it.e, C) }
            }
        }
        "pulldown" -> {
            val cx = ex.gp("cx", 30f)
            val cy = ex.gp("cy", 9f)
            val px = ex.gp("px", 12f)
            if (layer == 0) {
                fMetalRect(px - 1.0f, cy - 1.5f, 2.0f, FG - cy, 0.3f, C)
                fMetalBar(Offset(px, cy - 1.0f), Offset(cx, cy - 1.0f), 0.9f, C)
                fTower(px + 0.2f, 28f, FG - 1.0f, C)
                fPulley(Offset(cx, cy), C)
            } else {
                fCableLine(Offset(cx, cy), Offset(w.x, w.y - 0.4f), C)
                val bw = ex.gp("bw", 4.6f)
                fMetalBar(Offset(w.x - bw, w.y - 0.4f), Offset(w.x + bw, w.y - 0.4f), 0.85f, C)
                fFist(w, C)
            }
        }
        "pullbar" -> {
            val y = ex.gp("y", w.y)
            val hw = ex.gp("hw", 11f)
            if (layer == 0) {
                val floor = ex.gp("floor", 0f) != 0f
                val h = if (floor) FG - y else 10f
                fMetalBar(Offset(w.x - hw, y), Offset(w.x + hw, y), 1.0f, C)
                fMetalRect(w.x - hw - 1.5f, y, 1.6f, h, 0.3f, C)
                fMetalRect(w.x + hw, y, 1.6f, h, 0.3f, C)
                if (floor) {
                    fMetalRect(w.x - hw - 3.0f, FG - 1.4f, 4.6f, 1.6f, 0.5f, C)
                    fMetalRect(w.x + hw - 1.5f, FG - 1.4f, 4.6f, 1.6f, 0.5f, C)
                }
            } else {
                fFist(w, C)
                f.armF?.let { fFist(it.e, C) }
            }
        }
        "dipbars" -> if (layer == 0) {
            fMetalBar(Offset(w.x - 5.5f, w.y + 0.3f), Offset(w.x + 5.0f, w.y + 0.3f), 1.0f, C)
            fMetalRect(w.x - 6.6f, w.y + 0.3f, 1.6f, FG - w.y - 0.3f, 0.3f, C)
            fMetalRect(w.x - 8.6f, FG - 1.4f, 20f, 1.6f, 0.5f, C)
        } else fFist(w, C)
        "machinepress" -> if (layer == 0) {
            fPadRect(f.hip.x - 6.0f, f.hip.y + 2.0f, 10.5f, 3.4f, 1.2f, C)
            fPadBar(Offset(f.hip.x - 2.2f, f.hip.y + 0.4f), Offset(f.sh.x - 2.4f, f.sh.y + 0.6f), 3.8f, C)
            fMetalRect(f.hip.x - 2.8f, f.hip.y + 5.2f, 2.4f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 8f, FG - 1.4f, 18f, 1.6f, 0.6f, C)
            fTower(f.hip.x - 7.6f, ex.gp("sy", 30f), FG - 1.6f, C)
        } else {
            fMetalBar(Offset(w.x + 0.2f, w.y - 2.4f), Offset(w.x + 0.2f, w.y + 2.4f), 1.0f, C)
            fMetalBar(Offset(w.x + 0.2f, w.y), Offset(w.x + 4.6f, w.y + ex.gp("ay", 3.0f)), 0.9f, C)
            fFist(w, C)
        }
        "machinerow" -> if (layer == 0) {
            fPadRect(f.hip.x - 6.0f, f.hip.y + 2.0f, 10.5f, 3.4f, 1.2f, C)
            fPadBar(Offset(f.sh.x + 2.8f, f.sh.y - 0.6f), Offset(f.sh.x + 2.8f, f.hip.y + 1.0f), 3.8f, C)
            fMetalRect(f.hip.x - 2.8f, f.hip.y + 5.2f, 2.4f, FG - (f.hip.y + 5.2f), 0.5f, C)
            fMetalRect(f.hip.x - 8f, FG - 1.4f, 22f, 1.6f, 0.6f, C)
            fTower(f.hip.x + 12.5f, ex.gp("sy", 28f), FG - 1.6f, C)
        } else {
            fMetalBar(w, Offset(w.x + 9.5f, w.y), 0.8f, C)
            fMetalBar(Offset(w.x - 0.4f, w.y - 2.2f), Offset(w.x - 0.4f, w.y + 2.2f), 0.9f, C)
            fFist(w, C)
        }
        "cable2" -> {
            val y = ex.gp("cy", 12f)
            val x0 = ex.gp("x0", 7f)
            val x1 = ex.gp("x1", 57f)
            if (layer == 0) {
                fMetalRect(x0 - 1.0f, y - 2f, 2.0f, FG - y + 2f, 0.3f, C)
                fMetalRect(x1 - 1.0f, y - 2f, 2.0f, FG - y + 2f, 0.3f, C)
                fPulley(Offset(x0 + 0.1f, y), C)
                fPulley(Offset(x1 - 0.1f, y), C)
            } else {
                val b = f.armF?.e ?: w
                fCableLine(Offset(x1, y), w, C)
                fCableLine(Offset(x0, y), b, C)
                fFist(w, C)
                fFist(b, C)
            }
        }
        "band" -> if (layer == 1) {
            val b = f.armF?.e ?: w
            val p = Path()
            p.moveTo(w.x, w.y)
            p.quadraticBezierTo((w.x + b.x) / 2f, (w.y + b.y) / 2f + ex.gp("sag", 1.2f), b.x, b.y)
            drawPath(p, C.bandC, style = Stroke(0.9f, cap = StrokeCap.Round))
            fFist(w, C)
            fFist(b, C)
        }
        "wheel" -> if (layer == 1) {
            val c = Offset(w.x, w.y + 1.4f)
            drawCircle(Brush.linearGradient(C.plate, Offset(w.x, w.y - 1f), Offset(w.x, w.y + 3.8f)), 2.4f, c)
            drawCircle(C.plateRim, 2.4f, c, style = Stroke(0.35f))
            fMetalBar(Offset(w.x - 2.4f, w.y + 1.4f), Offset(w.x + 2.4f, w.y + 1.4f), 0.7f, C)
            fFist(w, C)
        }
        "sled" -> if (layer == 0) {
            fMetalRect(w.x + 1.0f, w.y - 1.0f, 1.8f, FG - w.y + 1.0f, 0.4f, C)
            fMetalRect(w.x - 1.5f, FG - 2.2f, 10f, 2.4f, 0.5f, C)
            fPlate(Offset(w.x + 2.0f, FG - 8.5f), 3.4f, C)
        }
        "deltpads" -> if (layer == 1) {
            val a = f.armN.j
            val b = f.armF?.j ?: a
            val ty = ex.gp("ty", 8f)
            fPadRect(a.x - 0.6f, a.y - 2.4f, 3.2f, 5.0f, 1.0f, C)
            fPadRect(b.x - 2.6f, b.y - 2.4f, 3.2f, 5.0f, 1.0f, C)
            fMetalBar(Offset(a.x + 1.0f, a.y - 2.4f), Offset(a.x + 1.0f, ty), 1.0f, C)
            fMetalBar(Offset(b.x - 1.0f, b.y - 2.4f), Offset(b.x - 1.0f, ty), 1.0f, C)
            fFist(f.armN.e, C)
            f.armF?.let { fFist(it.e, C) }
        }
        "armpad" -> if (layer == 1) {
            val el = f.armN.j
            fPadRect(w.x - 0.6f, w.y - 1.2f, 2.8f, max(3f, el.y - w.y + 3.0f), 1.0f, C)
            fMetalBar(Offset(w.x + 0.8f, w.y - 1.2f), Offset(w.x + 0.8f, ex.gp("ty", 10f)), 1.0f, C)
            fFist(w, C)
        }
        "cablerowm" -> {
            val cx = ex.gp("cx", 52f)
            val cy = ex.gp("cy", 46f)
            if (layer == 0) {
                fPadRect(f.hip.x - 4.6f, f.hip.y + 2.0f, 9.4f, 2.8f, 1.0f, C)
                fMetalRect(f.hip.x - 8f, FG - 1.6f, ex.gp("rw", 44f), 1.8f, 0.5f, C)
                fMetalRect(cx + 1.0f, cy - 6f, 2.0f, FG - cy + 6f, 0.3f, C)
                fPulley(Offset(cx, cy), C)
            } else {
                fCableLine(Offset(cx, cy), w, C)
                fMetalBar(Offset(w.x - 0.5f, w.y - 1.9f), Offset(w.x - 0.5f, w.y + 1.9f), 0.9f, C)
                fFist(w, C)
            }
        }
        "machinelever" -> if (layer == 1) {
            val pv = Offset(ex.gp("px", 26f), ex.gp("py", 12f))
            fMetalBar(pv, w, 1.1f, C)
            drawCircle(C.metal, 1.3f, pv)
            drawCircle(C.metalD, 1.3f, pv, style = Stroke(0.26f))
            fMetalBar(Offset(w.x - 0.4f, w.y - 2.2f), Offset(w.x - 0.4f, w.y + 2.2f), 0.9f, C)
            fFist(w, C)
        }
        "ropeatt" -> if (layer == 1) {
            fCableLine(Offset(w.x, w.y - 0.2f), Offset(w.x + 0.9f, w.y + 3.0f), C)
            fCableLine(Offset(w.x, w.y - 0.2f), Offset(w.x - 0.7f, w.y + 3.0f), C)
            fFist(w, C)
        }
    }
}
