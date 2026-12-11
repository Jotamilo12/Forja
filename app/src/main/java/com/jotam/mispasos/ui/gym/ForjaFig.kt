package com.jotam.mispasos.ui.gym

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/* =============================================================
   FORJA — figuras de ejercicio v3.0
   Lienzo 64x64, suelo G=57, la figura mira hacia +x.
   Angulos hDn: 0 = abajo, 90 = adelante (+x), 180 = arriba.

   Cada ejercicio (FEx) guarda DOS posturas de 20 numeros — como
   empieza y como termina el movimiento — y la animacion interpola
   entre ellas. Los puntos fijos al entorno (manos en la barra,
   pies en el suelo) se definen con cinematica inversa, asi que se
   quedan clavados mientras el resto del cuerpo se mueve.

   Huecos de una postura:
     0 px   1 py   2 to (inclinacion del torso)   3 hd (giro cabeza)
     4..6   brazo cercano   7..9   brazo lejano
    10..12  pierna cercana 13..15  pierna lejana
       IK  -> efector x, efector y, preferencia de codo/rodilla
       FK  -> angulo del brazo/muslo, angulo del antebrazo/pierna, -
    16 mano cercana  17 mano lejana  18 pie cercano  19 pie lejano
       (direccion en grados atan2)

   `mode` es una mascara: 1 brazoN IK, 2 brazoF IK, 4 piernaN IK,
   8 piernaF IK, 16 hay brazo lejano, 32 hay pierna lejana,
   64 vista frontal.
   ============================================================= */

internal const val FG = 57f          // suelo
private const val FT_ = 15.8f        // torso
private const val FAU = 8.8f         // brazo
private const val FAF = 8.3f         // antebrazo
private const val FLU = 11.4f        // muslo
private const val FLF = 10.3f        // pierna
private const val FSHW = 3.55f       // medio ancho de hombros (vista frontal)
private const val FHPW = 2.35f       // medio ancho de cadera (vista frontal)
private const val D2R = 0.017453292f

internal class FEx(
    val id: String,
    val mode: Int,
    val foot: Int,
    val footF: Int,
    val floorN: Float,
    val floorF: Float,
    val shx: Float,
    val shr: Float,
    private val gearS: String,
    private val gpS: String,
    private val primS: String,
    private val secS: String,
    val a: FloatArray,
    val b: FloatArray
) {
    val front: Boolean get() = (mode and 64) != 0
    val gear: List<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (gearS.isEmpty()) emptyList() else gearS.split('|')
    }
    private val gpMap: Map<String, Float> by lazy(LazyThreadSafetyMode.NONE) {
        if (gpS.isEmpty()) emptyMap() else gpS.split(',').associate {
            val i = it.indexOf('=')
            it.substring(0, i) to it.substring(i + 1).toFloat()
        }
    }
    val prim: Set<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (primS.isEmpty()) emptySet() else primS.split('|').toSet()
    }
    val sec: Set<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (secS.isEmpty()) emptySet() else secS.split('|').toSet()
    }
    val grips: Boolean by lazy(LazyThreadSafetyMode.NONE) { gear.any { it in FGRIP_GEAR } }
    /** isometrico: las dos posturas son la misma, no hay recorrido */
    val still: Boolean by lazy(LazyThreadSafetyMode.NONE) { a.contentEquals(b) }

    fun gp(k: String, d: Float): Float = gpMap[k] ?: d
    fun st(region: String): Int = when {
        prim.contains(region) -> 1
        sec.contains(region) -> 2
        else -> 0
    }
}

internal fun forjaFigFor(exercise: String): FEx? = FORJA_FIGS[exercise]

/* ---------------- resolucion de la postura ---------------- */

internal class FLimb(val j: Offset, val e: Offset)

internal class FFig(
    val hip: Offset, val to: Float, val hd: Float, val sh: Offset,
    val up: Offset, val rt: Offset,
    val shN: Offset, val shF: Offset, val hpN: Offset, val hpF: Offset,
    val armN: FLimb, val armF: FLimb?, val legN: FLimb, val legF: FLimb?,
    val hnN: Offset, val hnF: Offset, val ftN: Offset, val ftF: Offset,
    val front: Boolean
)

private fun fUp(deg: Float) = Offset(sin(deg * D2R), -cos(deg * D2R))
private fun fDn(deg: Float) = Offset(sin(deg * D2R), cos(deg * D2R))
private fun fXy(deg: Float) = Offset(cos(deg * D2R), sin(deg * D2R))
private fun fMid(a: Offset, b: Offset) = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
private fun fNorm(v: Offset): Offset {
    val d = hypot(v.x, v.y)
    return if (d < 1e-6f) Offset(0f, 1f) else Offset(v.x / d, v.y / d)
}

/** Cinematica inversa de 2 huesos. `pref` marca hacia donde sale el codo
 *  o la rodilla, en los mismos grados que fDn. Con el miembro estirado del
 *  todo la articulacion queda RECTA (no se dobla hacia un lado al azar). */
private fun fIk2(root: Offset, eff: Offset, l1: Float, l2: Float, pref: Float): FLimb {
    var dx = eff.x - root.x
    var dy = eff.y - root.y
    var d = hypot(dx, dy)
    if (d < 1e-6f) { dx = 0f; dy = 1f; d = 1f }
    val mx = l1 + l2
    val mn = abs(l1 - l2)
    var e = eff
    if (d > mx) { e = Offset(root.x + dx / d * mx, root.y + dy / d * mx); d = mx }
    else if (d < mn) { e = Offset(root.x + dx / d * mn, root.y + dy / d * mn); d = mn }
    dx = e.x - root.x
    dy = e.y - root.y
    val a = acos(((l1 * l1 + d * d - l2 * l2) / (2f * l1 * d)).coerceIn(-1f, 1f))
    val b = atan2(dy, dx)
    val c1 = Offset(root.x + l1 * cos(b + a), root.y + l1 * sin(b + a))
    val c2 = Offset(root.x + l1 * cos(b - a), root.y + l1 * sin(b - a))
    val m = fMid(root, e)
    val p = fDn(pref)
    val d1 = (c1.x - m.x) * p.x + (c1.y - m.y) * p.y
    val d2 = (c2.x - m.x) * p.x + (c2.y - m.y) * p.y
    return FLimb(if (d1 >= d2) c1 else c2, e)
}

private fun fChain(v: FloatArray, i: Int, root: Offset, ik: Boolean, l1: Float, l2: Float): FLimb {
    if (ik) return fIk2(root, Offset(v[i], v[i + 1]), l1, l2, v[i + 2])
    val j = root + fDn(v[i]) * l1
    return FLimb(j, j + fDn(v[i + 1]) * l2)
}

internal fun fSolve(v: FloatArray, mode: Int): FFig {
    val front = (mode and 64) != 0
    val hip = Offset(v[0], v[1])
    val up = fUp(v[2])
    val rt = Offset(-up.y, up.x)
    val sh = hip + up * FT_
    val shN = if (front) sh + rt * FSHW else sh
    val shF = if (front) sh - rt * FSHW else sh
    val hpN = if (front) hip + rt * FHPW else hip + Offset(0.3f, 0f)
    val hpF = if (front) hip - rt * FHPW else hip
    val armN = fChain(v, 4, shN, mode and 1 != 0, FAU, FAF)
    val armF = if (mode and 16 != 0) fChain(v, 7, shF, mode and 2 != 0, FAU, FAF) else null
    val legN = fChain(v, 10, hpN, mode and 4 != 0, FLU, FLF)
    val legF = if (mode and 32 != 0) fChain(v, 13, hpF, mode and 8 != 0, FLU, FLF) else null
    return FFig(
        hip, v[2], v[3], sh, up, rt, shN, shF, hpN, hpF,
        armN, armF, legN, legF,
        fXy(v[16]), fXy(v[17]), fXy(v[18]), fXy(v[19]), front
    )
}

// se dibuja siempre en el hilo de UI: un solo buffer basta
private val fPoseBuf = FloatArray(20)

internal fun fLerpPose(a: FloatArray, b: FloatArray, t: Float): FloatArray {
    for (i in 0 until 20) fPoseBuf[i] = a[i] + (b[i] - a[i]) * t
    return fPoseBuf
}

/* ---------------- paleta ---------------- */

internal class FPal(dark: Boolean) {
    val body = if (dark) Color(0xFFD5DCE5) else Color(0xFFDFE5EC)
    val bodyG = Brush.linearGradient(
        colors = if (dark) listOf(Color(0xFFE6EBF2), Color(0xFFA9B4C3))
        else listOf(Color(0xFFE8EDF3), Color(0xFFB3BECC)),
        start = Offset(12f, 6f), end = Offset(46f, 60f)
    )
    val farG = Brush.linearGradient(
        colors = if (dark) listOf(Color(0xFF9AA5B4), Color(0xFF6E7887))
        else listOf(Color(0xFFAFB9C7), Color(0xFF8B95A3)),
        start = Offset(12f, 6f), end = Offset(46f, 60f)
    )
    val far = if (dark) Color(0xFF848E9C) else Color(0xFF9DA7B5)
    val outline = if (dark) Color(0x73080C14) else Color(0x80263040)
    val outlineFar = if (dark) Color(0x8C080C14) else Color(0x8C263040)
    val piece = if (dark) listOf(Color(0xFFF0F4F8), Color(0xFFB9C3D0))
    else listOf(Color(0xFFF3F6FA), Color(0xFFC0C9D5))
    val pieceEdge = if (dark) Color(0x661E2838) else Color(0x61344054)
    val prim = if (dark) listOf(Color(0xFFFD441D), Color(0xFF921804))
    else listOf(Color(0xFFEF3C16), Color(0xFF871406))
    val primEdge = if (dark) Color(0x8C6E1206) else Color(0x80821809)
    val sec = if (dark) listOf(Color(0xFFF5A38F), Color(0xFFCE5F49))
    else listOf(Color(0xFFF5A896), Color(0xFFD2604A))
    val secEdge = if (dark) Color(0x73963420) else Color(0x6BA53C26)
    val cut = if (dark) Color(0x9E18202E) else Color(0x8C303C50)
    val cutHi = if (dark) Color(0x66FFFFFF) else Color(0x8CFFFFFF)
    val plate = if (dark) listOf(Color(0xFF565E6A), Color(0xFF3A414C))
    else listOf(Color(0xFFD6DCE4), Color(0xFFAEB7C2))
    val plateRim = if (dark) Color(0xFF6C7482) else Color(0xFF8E97A3)
    val collar = if (dark) Color(0xFF98A1AC) else Color(0xFF828B98)
    val barTip = if (dark) Color(0xFF78818D) else Color(0xFF6F7885)
    val fist = if (dark) Color(0xFFDEE4EC) else Color(0xFFE8EDF3)
    val barMetal = if (dark) Color(0xFF8A93A0) else Color(0xFF8E97A3)
    val roller = if (dark) Color(0xFF7A828F) else Color(0xFFB7C0CB)
    val rollerE = if (dark) Color(0xFF3A414C) else Color(0xFF8E97A3)
    val pad = if (dark) Color(0xFF4A515C) else Color(0xFF565E6A)
    val padE = if (dark) Color(0x9906090E) else Color(0x8C1E2632)
    val metal = if (dark) Color(0xFF79828F) else Color(0xFFAEB7C2)
    val metalL = if (dark) Color(0xFF9AA3AF) else Color(0xFFCDD4DD)
    val metalD = if (dark) Color(0xFF565E6A) else Color(0xFF8E97A3)
    val cable = if (dark) Color(0xFFA7B0BC) else Color(0xFF7E8794)
    val bandC = if (dark) Color(0xFF7E8B9C) else Color(0xFF98A2AE)
    val shadow = if (dark) Color(0x6B000000) else Color(0x3312161E)
    val grid = if (dark) Color(0x14AABEE6) else Color(0x1C647491)

    fun mus(st: Int): List<Color> = when (st) {
        1 -> prim
        2 -> sec
        else -> piece
    }

    fun musEdge(st: Int): Color = when (st) {
        1 -> primEdge
        2 -> secEdge
        else -> pieceEdge
    }

    companion object {
        // la paleta no cambia entre fotogramas: se reutiliza para no
        // crear cuarenta colores y dos degradados en cada frame
        private val cache = arrayOfNulls<FPal>(2)
        fun of(dark: Boolean): FPal {
            val i = if (dark) 1 else 0
            return cache[i] ?: FPal(dark).also { cache[i] = it }
        }
    }
}

/* ---------------- perfiles de grosor y contornos ---------------- */

/** Punto de una cadena: posicion, medio grosor y avance (0..1). */
private class FPt(val x: Float, val y: Float, val w: Float, val u: Float)

/** keys = pares (avance, medio grosor) planos */
private fun fProf(keys: FloatArray, u: Float): Float {
    if (u <= keys[0]) return keys[1]
    var i = 2
    while (i < keys.size) {
        if (u <= keys[i]) {
            val u0 = keys[i - 2]; val w0 = keys[i - 1]
            val f = (u - u0) / (keys[i] - u0)
            return w0 + (keys[i + 1] - w0) * f
        }
        i += 2
    }
    return keys[keys.size - 1]
}

private fun fChainPts(joints: List<Offset>, wkeys: FloatArray, n: Int): List<FPt> {
    val segs = FloatArray(joints.size - 1)
    var tot = 0f
    for (i in 1 until joints.size) {
        val l = (joints[i] - joints[i - 1]).getDistance()
        segs[i - 1] = l; tot += l
    }
    if (tot <= 0f) return emptyList()
    val raw = ArrayList<FPt>(n + 1)
    for (s in 0..n) {
        var target = s.toFloat() / n * tot
        var i = 0
        while (i < segs.size - 1 && target > segs[i]) { target -= segs[i]; i++ }
        val f = if (segs[i] > 0f) target / segs[i] else 0f
        val a = joints[i]; val b = joints[i + 1]
        raw.add(FPt(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f, 0f, s.toFloat() / n))
    }
    val out = ArrayList<FPt>(n + 1)
    for (s in 0..n) {
        val p = raw[s]
        if (s == 0 || s == n) out.add(FPt(p.x, p.y, fProf(wkeys, p.u), p.u))
        else {
            val o = raw[s - 1]; val q = raw[s + 1]
            out.add(
                FPt(
                    o.x * 0.25f + p.x * 0.5f + q.x * 0.25f,
                    o.y * 0.25f + p.y * 0.5f + q.y * 0.25f,
                    fProf(wkeys, p.u), p.u
                )
            )
        }
    }
    return out
}

/** Contorno cerrado alrededor de una cadena. wl/wr permiten grosores
 *  distintos a cada lado (el torso: pecho delante, espalda detras). */
private fun fOutline(pts: List<FPt>, wl: FloatArray? = null, wr: FloatArray? = null): Path {
    val n = pts.size
    val lx = FloatArray(n); val ly = FloatArray(n)
    val rx = FloatArray(n); val ry = FloatArray(n)
    val tx = FloatArray(n); val ty = FloatArray(n)
    for (i in 0 until n) {
        val p = pts[i]
        val q = pts[min(i + 1, n - 1)]
        val o = pts[max(i - 1, 0)]
        var ax = q.x - o.x; var ay = q.y - o.y
        val al = hypot(ax, ay).let { if (it < 1e-6f) 1f else it }
        ax /= al; ay /= al
        tx[i] = ax; ty[i] = ay
        val a = wl?.get(i) ?: p.w
        val b = wr?.get(i) ?: p.w
        lx[i] = p.x + (-ay) * a; ly[i] = p.y + ax * a
        rx[i] = p.x - (-ay) * b; ry[i] = p.y - ax * b
    }
    val path = Path()
    path.moveTo(lx[0], ly[0])
    for (i in 1 until n) {
        path.quadraticBezierTo(lx[i - 1], ly[i - 1], (lx[i - 1] + lx[i]) / 2f, (ly[i - 1] + ly[i]) / 2f)
    }
    path.lineTo(lx[n - 1], ly[n - 1])
    val e = pts[n - 1]
    val we = wl?.get(n - 1) ?: e.w
    path.quadraticBezierTo(e.x + tx[n - 1] * we * 1.25f, e.y + ty[n - 1] * we * 1.25f, rx[n - 1], ry[n - 1])
    for (i in n - 2 downTo 0) {
        path.quadraticBezierTo(rx[i + 1], ry[i + 1], (rx[i + 1] + rx[i]) / 2f, (ry[i + 1] + ry[i]) / 2f)
    }
    path.lineTo(rx[0], ry[0])
    val s = pts[0]
    val ws = wl?.get(0) ?: s.w
    path.quadraticBezierTo(s.x - tx[0] * ws * 1.25f, s.y - ty[0] * ws * 1.25f, lx[0], ly[0])
    path.close()
    return path
}

private val FLEGW = floatArrayOf(0f, 3.15f, 0.16f, 3.5f, 0.34f, 3.15f, 0.465f, 2.1f, 0.53f, 2.1f, 0.63f, 2.9f, 0.8f, 2.05f, 1f, 1.12f)
private val FARMW = floatArrayOf(0f, 2.18f, 0.14f, 2.14f, 0.3f, 2.3f, 0.46f, 1.63f, 0.54f, 1.53f, 0.66f, 1.93f, 0.86f, 1.35f, 1f, 0.95f)
private val FTWF = floatArrayOf(0f, 2.26f, 0.15f, 2.38f, 0.45f, 2.18f, 0.68f, 3.3f, 0.86f, 3.15f, 1f, 2.18f)
private val FTWB = floatArrayOf(0f, 3.3f, 0.07f, 3.62f, 0.2f, 2.82f, 0.4f, 2.38f, 0.62f, 2.78f, 0.83f, 3.1f, 1f, 2.28f)
private val FTWFR = floatArrayOf(0f, 3.45f, 0.14f, 3.05f, 0.38f, 2.72f, 0.58f, 3.35f, 0.8f, 4.05f, 0.93f, 3.75f, 1f, 2.5f)

private fun DrawScope.fLimb(joints: List<Offset>, wk: FloatArray, fill: Brush, stroke: Color): List<FPt> {
    val pts = fChainPts(joints, wk, 22)
    if (pts.isEmpty()) return pts
    val p = fOutline(pts)
    drawPath(p, fill)
    drawPath(p, stroke, style = Stroke(0.3f))
    return pts
}

/** Torso: eje recto de cadera a hombro con perfil distinto delante y detras. */
private class FTorso(val pts: List<FPt>, val wl: FloatArray, val wr: FloatArray)

private fun fTorsoPts(hip: Offset, to: Float, front: Boolean): FTorso {
    val up = fUp(to)
    val n = 24
    val pts = ArrayList<FPt>(n + 1)
    val wl = FloatArray(n + 1)
    val wr = FloatArray(n + 1)
    for (s in 0..n) {
        val u = s.toFloat() / n
        pts.add(FPt(hip.x + up.x * FT_ * u, hip.y + up.y * FT_ * u, 0f, u))
        if (front) { val w = fProf(FTWFR, u); wl[s] = w; wr[s] = w }
        else { wl[s] = fProf(FTWF, u); wr[s] = fProf(FTWB, u) }
    }
    return FTorso(pts, wl, wr)
}

/** Punto del borde de una cadena en el avance u (frac = -1..1 del grosor). */
private fun fEdge(pts: List<FPt>, u: Float, frac: Float): Offset {
    var bi = 0; var bd = 1e9f
    for (i in pts.indices) { val d = abs(pts[i].u - u); if (d < bd) { bd = d; bi = i } }
    val p = pts[bi]
    val q = pts[min(bi + 1, pts.size - 1)]
    val o = pts[max(bi - 1, 0)]
    var tx = q.x - o.x; var ty = q.y - o.y
    val tl = hypot(tx, ty).let { if (it < 1e-6f) 1f else it }
    tx /= tl; ty /= tl
    return Offset(p.x + (-ty) * p.w * frac, p.y + tx * p.w * frac)
}

private fun fEdgeT(t: FTorso, u: Float, frac: Float): Offset {
    var bi = 0; var bd = 1e9f
    for (i in t.pts.indices) { val d = abs(t.pts[i].u - u); if (d < bd) { bd = d; bi = i } }
    val p = t.pts[bi]
    val q = t.pts[min(bi + 1, t.pts.size - 1)]
    val o = t.pts[max(bi - 1, 0)]
    var tx = q.x - o.x; var ty = q.y - o.y
    val tl = hypot(tx, ty).let { if (it < 1e-6f) 1f else it }
    tx /= tl; ty /= tl
    val w = if (frac > 0f) t.wl[bi] else t.wr[bi]
    return Offset(p.x + (-ty) * w * frac, p.y + tx * w * frac)
}

private fun fAxis(pts: List<FPt>, u0: Float, u1: Float, frac: Float): List<Offset> {
    val out = ArrayList<Offset>()
    val n = pts.size
    for (i in 0 until n) {
        val p = pts[i]
        if (p.u < u0 || p.u > u1) continue
        val q = pts[min(i + 1, n - 1)]
        val o = pts[max(i - 1, 0)]
        var tx = q.x - o.x; var ty = q.y - o.y
        val tl = hypot(tx, ty).let { if (it < 1e-6f) 1f else it }
        tx /= tl; ty /= tl
        out.add(Offset(p.x + (-ty) * p.w * frac, p.y + tx * p.w * frac))
    }
    return out
}

private fun fAxisT(t: FTorso, u0: Float, u1: Float, frac: Float): List<Offset> {
    val out = ArrayList<Offset>()
    val n = t.pts.size
    for (i in 0 until n) {
        val p = t.pts[i]
        if (p.u < u0 || p.u > u1) continue
        val q = t.pts[min(i + 1, n - 1)]
        val o = t.pts[max(i - 1, 0)]
        var tx = q.x - o.x; var ty = q.y - o.y
        val tl = hypot(tx, ty).let { if (it < 1e-6f) 1f else it }
        tx /= tl; ty /= tl
        val w = if (frac > 0f) t.wl[i] else t.wr[i]
        out.add(Offset(p.x + (-ty) * w * frac, p.y + tx * w * frac))
    }
    return out
}

/** Pieza de musculo: relleno degradado + borde, del color segun `st`. */
private fun DrawScope.fPiece(pts: List<FPt>, C: FPal, st: Int) {
    if (pts.size < 2) return
    val a = pts[0]; val b = pts[pts.size - 1]
    val p = fOutline(pts)
    drawPath(
        p,
        Brush.linearGradient(C.mus(st), start = Offset(a.x, a.y), end = Offset(b.x, b.y))
    )
    drawPath(p, C.musEdge(st), style = Stroke(0.22f))
}

private fun DrawScope.fSpindle(base: List<FPt>, u0: Float, u1: Float, frac: Float, wk: FloatArray, C: FPal, st: Int) {
    val ax = fAxis(base, u0, u1, frac)
    if (ax.size < 2) return
    fPiece(fChainPts(ax, wk, 14), C, st)
}

private fun DrawScope.fSpindleT(t: FTorso, u0: Float, u1: Float, frac: Float, wk: FloatArray, C: FPal, st: Int) {
    val ax = fAxisT(t, u0, u1, frac)
    if (ax.size < 2) return
    fPiece(fChainPts(ax, wk, 14), C, st)
}

/** Surco: la linea que separa dos musculos, con brillo encima. */
private fun DrawScope.fCut(p0: Offset, pc: Offset, p1: Offset, C: FPal, w: Float, a: Float) {
    val hi = Path()
    hi.moveTo(p0.x, p0.y - 0.22f)
    hi.quadraticBezierTo(pc.x, pc.y - 0.22f, p1.x, p1.y - 0.22f)
    drawPath(hi, C.cutHi, alpha = a * 0.85f, style = Stroke(w, cap = StrokeCap.Round))
    val lo = Path()
    lo.moveTo(p0.x, p0.y)
    lo.quadraticBezierTo(pc.x, pc.y, p1.x, p1.y)
    drawPath(lo, C.cut, alpha = a, style = Stroke(w, cap = StrokeCap.Round))
}

/* ---------------- cabeza, pies y manos ---------------- */

private fun DrawScope.fHead(sh: Offset, to: Float, hd: Float, C: FPal, front: Boolean) {
    val up = fUp(to)
    val base = Offset(sh.x + up.x * 0.4f, sh.y + up.y * 0.4f)
    withTransform({ translate(base.x, base.y); rotate(to + hd, Offset.Zero) }) {
        val jaw = Path()
        if (front) {
            jaw.moveTo(-1.5f, 1.3f); jaw.lineTo(-1.4f, -2.05f)
            jaw.lineTo(1.4f, -2.05f); jaw.lineTo(1.5f, 1.3f)
        } else {
            jaw.moveTo(-1.35f, 1.3f)
            jaw.quadraticBezierTo(-1.55f, -0.7f, -1.15f, -2.1f)
            jaw.lineTo(1.45f, -1.95f)
            jaw.quadraticBezierTo(1.3f, 0.2f, 1.6f, 1.45f)
        }
        jaw.close()
        drawPath(jaw, C.body)
        withTransform({ translate(0f, -4.35f); scale(0.93f, 0.93f, Offset.Zero) }) {
            val sk = Path()
            if (front) {
                sk.moveTo(-2.6f, -0.4f)
                sk.quadraticBezierTo(-2.85f, -2.5f, -1.0f, -3.25f)
                sk.quadraticBezierTo(0f, -3.6f, 1.0f, -3.25f)
                sk.quadraticBezierTo(2.85f, -2.5f, 2.6f, -0.4f)
                sk.quadraticBezierTo(2.45f, 1.4f, 1.55f, 2.15f)
                sk.quadraticBezierTo(0.6f, 2.7f, -0.55f, 2.5f)
                sk.quadraticBezierTo(-1.95f, 2.1f, -2.35f, 0.9f)
                sk.quadraticBezierTo(-2.55f, 0.25f, -2.6f, -0.4f)
            } else {
                sk.moveTo(-2.35f, -0.55f)
                sk.quadraticBezierTo(-2.6f, -2.4f, -0.95f, -3.2f)
                sk.quadraticBezierTo(0.7f, -3.9f, 2.1f, -2.98f)
                sk.quadraticBezierTo(2.98f, -2.28f, 2.94f, -1.35f)
                sk.quadraticBezierTo(2.92f, -0.86f, 3.12f, -0.54f)
                sk.quadraticBezierTo(3.32f, -0.26f, 3.02f, 0.12f)
                sk.quadraticBezierTo(2.83f, 0.42f, 2.77f, 0.85f)
                sk.quadraticBezierTo(2.73f, 1.4f, 2.2f, 1.94f)
                sk.quadraticBezierTo(1.55f, 2.5f, 0.5f, 2.62f)
                sk.quadraticBezierTo(-0.85f, 2.64f, -1.75f, 1.96f)
                sk.quadraticBezierTo(-2.3f, 1.35f, -2.35f, -0.55f)
            }
            sk.close()
            drawPath(sk, C.body)
            drawPath(sk, C.outline, style = Stroke(0.26f))
        }
    }
}

private fun DrawScope.fFootPlant(ak: Offset, C: FPal, fill: Brush, edge: Color, y: Float) {
    val ax = ak.x; val ay = ak.y
    val heel = ax - 1.55f; val toe = ax + 3.5f
    val p = Path()
    p.moveTo(ax - 0.55f, ay - 0.15f)
    p.quadraticBezierTo(heel - 0.35f, y - 1.1f, heel + 0.25f, y - 0.05f)
    p.quadraticBezierTo(heel + 0.55f, y + 0.05f, heel + 1.15f, y)
    p.lineTo(toe - 1.0f, y)
    p.quadraticBezierTo(toe + 0.05f, y + 0.02f, toe - 0.12f, y - 0.6f)
    p.quadraticBezierTo(toe - 0.62f, y - 0.9f, ax + 1.5f, y - 1.12f)
    p.quadraticBezierTo(ax + 0.55f, y - 1.5f, ax + 0.35f, ay + 0.4f)
    p.quadraticBezierTo(ax + 0.12f, ay - 0.3f, ax - 0.55f, ay - 0.15f)
    p.close()
    drawPath(p, fill)
    drawPath(p, edge, style = Stroke(0.28f))
}

private fun DrawScope.fFootFree(ak: Offset, dir: Offset, C: FPal, fill: Color, edge: Color) {
    val d = fNorm(dir)
    val heel = ak - d * 1.35f
    val toe = ak + d * 3.7f
    drawLine(edge, heel, toe, strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(fill, heel, toe, strokeWidth = 1.95f, cap = StrokeCap.Round)
}

private fun DrawScope.fFootTiptoe(ak: Offset, C: FPal, fill: Brush, edge: Color, top: Float) {
    val hx = ak.x - 1.9f; val hy = ak.y - 0.2f
    val bx = ak.x + 1.4f; val tx = ak.x + 3.2f
    val p = Path()
    p.moveTo(hx - 0.3f, hy - 1.0f)
    p.quadraticBezierTo(ak.x + 0.6f, ak.y + 0.1f, bx, top - 1.05f)
    p.lineTo(tx, top - 0.55f)
    p.quadraticBezierTo(tx + 0.6f, top, tx - 0.35f, top)
    p.lineTo(bx - 0.1f, top)
    p.lineTo(hx + 0.35f, hy + 0.2f)
    p.quadraticBezierTo(hx - 0.7f, hy + 0.1f, hx - 0.3f, hy - 1.0f)
    p.close()
    drawPath(p, fill)
    drawPath(p, edge, style = Stroke(0.28f))
}

private fun DrawScope.fFootFront(ak: Offset, C: FPal, fill: Brush, edge: Color, y: Float) {
    val x = ak.x
    val p = Path()
    p.moveTo(x - 1.5f, ak.y - 0.6f)
    p.quadraticBezierTo(x - 2.0f, y - 0.6f, x - 1.9f, y)
    p.lineTo(x + 1.9f, y)
    p.quadraticBezierTo(x + 2.0f, y - 0.6f, x + 1.5f, ak.y - 0.6f)
    p.close()
    drawPath(p, fill)
    drawPath(p, edge, style = Stroke(0.28f))
}

private fun DrawScope.fFoot(
    kind: Int, ak: Offset, dir: Offset, C: FPal,
    fill: Brush, flat: Color, edge: Color, front: Boolean, y: Float
) {
    when {
        kind == 2 -> fFootFree(ak, dir, C, flat, edge)
        kind == 1 -> fFootTiptoe(ak, C, fill, edge, if (y < 0f) 55.3f else y)
        front -> fFootFront(ak, C, fill, edge, if (y < 0f) FG else y)
        else -> fFootPlant(ak, C, fill, edge, if (y < 0f) FG else y)
    }
}

/** Equipo que se agarra con la mano: la figura cierra el puño. */
private val FGRIP_GEAR = setOf(
    "plate", "plate2", "db", "db2", "kb", "plateheld", "trapbar", "landmine",
    "cable", "cable2", "pulldown", "pullbar", "dipbars", "machinepress", "machinerow",
    "pecdeckm", "band", "wheel", "ropeatt", "armpad", "machinelever", "cablerowm",
    "dbmid", "bbfront", "dbfront", "deltpads", "barback", "barfront", "sled",
    "legpressm", "hackm"
)

private fun DrawScope.fHand(wr: Offset, dir: Offset, C: FPal, fill: Brush, edge: Color, closed: Boolean) {
    val d = fNorm(dir)
    val p = Offset(-d.y, d.x)
    if (closed) {
        val c = wr + d * 0.5f
        drawCircle(fill, 1.44f, c)
        drawCircle(edge, 1.44f, c, style = Stroke(0.28f))
        drawLine(C.outline, c + p * 1.0f, c - p * 1.0f, strokeWidth = 0.16f, cap = StrokeCap.Round, alpha = 0.45f)
        return
    }
    val base = wr - d * 0.45f
    val a = base + p * 1.08f
    val b = base - p * 1.08f
    val tip = wr + d * 2.45f
    val c1 = wr + d * 2.05f + p * 1.22f
    val c2 = wr + d * 2.05f - p * 1.22f
    val path = Path()
    path.moveTo(a.x, a.y)
    path.quadraticBezierTo(c1.x, c1.y, tip.x, tip.y)
    path.quadraticBezierTo(c2.x, c2.y, b.x, b.y)
    path.close()
    drawPath(path, fill)
    drawPath(path, edge, style = Stroke(0.28f))
    drawLine(C.outline, wr + d * 1.35f + p * 0.42f, wr + d * 2.15f + p * 0.34f, 0.14f, StrokeCap.Round, alpha = 0.4f)
    drawLine(C.outline, wr + d * 1.35f - p * 0.42f, wr + d * 2.15f - p * 0.34f, 0.14f, StrokeCap.Round, alpha = 0.4f)
}

/* ---------------- la figura ---------------- */

private fun DrawScope.fDeltCap(root: Offset, elbow: Offset, C: FPal, st: Int) {
    val ang = atan2(elbow.y - root.y, elbow.x - root.x)
    val a0 = ang + 3.14159f * 0.62f
    val p = Path()
    p.arcToRad(
        Rect(root.x - 2.5f, root.y - 2.5f, root.x + 2.5f, root.y + 2.5f),
        a0, -1.24f * 3.14159f + 2f * 3.14159f, true
    )
    val tip = Offset(root.x + cos(ang) * 3.28f, root.y + sin(ang) * 3.28f)
    p.quadraticBezierTo(root.x + cos(ang - 0.5f) * 3.0f, root.y + sin(ang - 0.5f) * 3.0f, tip.x, tip.y)
    p.quadraticBezierTo(
        root.x + cos(ang + 0.5f) * 3.0f, root.y + sin(ang + 0.5f) * 3.0f,
        root.x + cos(a0) * 2.5f, root.y + sin(a0) * 2.5f
    )
    p.close()
    drawPath(
        p, Brush.linearGradient(
            C.mus(st), start = Offset(root.x, root.y - 2.5f), end = Offset(root.x, root.y + 3.2f)
        )
    )
    drawPath(p, C.musEdge(st), style = Stroke(0.22f))
}

private fun DrawScope.fArmMuscles(pts: List<FPt>, C: FPal, ex: FEx) {
    if (pts.isEmpty()) return
    clipPath(fOutline(pts)) {
        fSpindle(pts, 0.14f, 0.47f, -0.34f, floatArrayOf(0f, 0.65f, 0.4f, 1.3f, 0.8f, 0.85f, 1f, 0.4f), C, ex.st("bi"))
        fSpindle(pts, 0.10f, 0.50f, 0.36f, floatArrayOf(0f, 0.75f, 0.35f, 1.4f, 0.8f, 0.8f, 1f, 0.38f), C, ex.st("tri"))
        fSpindle(pts, 0.53f, 0.94f, -0.28f, floatArrayOf(0f, 0.55f, 0.35f, 1.1f, 1f, 0.38f), C, ex.st("forearm"))
        fSpindle(pts, 0.55f, 0.9f, 0.32f, floatArrayOf(0f, 0.5f, 0.4f, 0.95f, 1f, 0.33f), C, ex.st("forearm"))
    }
}

/** Surco entre dos tabletas del abdomen (vista lateral). */
private fun DrawScope.fAbCut(
    tp: FTorso, u0: Float, u1: Float, um: Float,
    f0: Float, f1: Float, f2: Float, fm: Float, C: FPal
) {
    val a = fEdgeT(tp, u0, f0)
    val b = fEdgeT(tp, u1, f1)
    val c = fEdgeT(tp, u1, f2)
    fCut(a, Offset((b.x + a.x) / 2f, fEdgeT(tp, um, fm).y + 0.1f), c, C, 0.18f, 0.4f)
}

private fun DrawScope.fFarLimbs(ex: FEx, C: FPal, f: FFig) {
    val fill = C.farG
    val ol = C.outlineFar
    f.legF?.let {
        fLimb(listOf(f.hpF, it.j, it.e), FLEGW, fill, ol)
        val k = if (ex.footF >= 0) ex.footF else ex.foot
        fFoot(k, it.e, f.ftF, C, fill, C.far, ol, f.front, ex.floorF)
    }
    f.armF?.let {
        fLimb(listOf(f.shF, it.j, it.e), FARMW, fill, ol)
        fHand(it.e, f.hnF, C, fill, ol, ex.grips)
        drawCircle(fill, 2.35f, f.shF)
        drawCircle(ol, 2.35f, f.shF, style = Stroke(0.26f))
    }
}

private fun DrawScope.fFigSide(ex: FEx, C: FPal, f: FFig) {
    val bodyF = C.bodyG
    val outl = C.outline
    fFarLimbs(ex, C, f)
    val tp = fTorsoPts(f.hip, f.to, false)
    val tPath = fOutline(tp.pts, tp.wl, tp.wr)
    drawPath(tPath, bodyF)
    drawPath(tPath, outl, style = Stroke(0.3f))
    clipPath(tPath) {
        fSpindleT(tp, 0.16f, 0.54f, -0.52f, floatArrayOf(0f, 0.55f, 0.5f, 0.78f, 1f, 0.42f), C, ex.st("lowback"))
        // dorsal ancho: pieza en abanico del hombro a la cintura
        val dA = fEdgeT(tp, 0.85f, -0.6f)
        val dB = fEdgeT(tp, 0.64f, -0.95f)
        val dC = fEdgeT(tp, 0.5f, -0.45f)
        val dD = fEdgeT(tp, 0.58f, 0.05f)
        val dE = fEdgeT(tp, 0.78f, 0.1f)
        val stLat = ex.st("lats")
        val lat = Path()
        lat.moveTo(dA.x, dA.y)
        lat.quadraticBezierTo(dB.x, dB.y, dC.x, dC.y)
        lat.quadraticBezierTo((dC.x + dD.x) / 2f, (dC.y + dD.y) / 2f + 0.3f, dD.x, dD.y)
        lat.quadraticBezierTo(dE.x, dE.y, dA.x, dA.y)
        lat.close()
        drawPath(lat, Brush.linearGradient(C.mus(stLat), start = dA, end = dC))
        drawPath(lat, C.musEdge(stLat), style = Stroke(0.22f))
        fSpindleT(tp, 0.2f, 0.57f, 0.14f, floatArrayOf(0f, 0.95f, 0.5f, 1.2f, 1f, 0.7f), C, ex.st("abs"))
        fSpindleT(tp, 0.2f, 0.59f, 0.64f, floatArrayOf(0f, 0.7f, 0.5f, 0.98f, 1f, 0.55f), C, ex.st("obli"))
        fSpindleT(tp, 0.6f, 0.84f, 0.55f, floatArrayOf(0f, 0.5f, 0.45f, 1.18f, 1f, 0.42f), C, ex.st("chest"))
        fSpindleT(tp, 0.86f, 1.0f, -0.38f, floatArrayOf(0f, 0.4f, 0.5f, 0.95f, 1f, 0.3f), C, ex.st("traps"))
        fAbCut(tp, 0.30f, 0.29f, 0.295f, 0.9f, 0.55f, 0.42f, 0.7f, C)
        fAbCut(tp, 0.42f, 0.41f, 0.415f, 0.92f, 0.55f, 0.44f, 0.72f, C)
        fAbCut(tp, 0.54f, 0.53f, 0.535f, 0.94f, 0.58f, 0.46f, 0.75f, C)
    }
    val ptsLegN = fLimb(listOf(f.hpN, f.legN.j, f.legN.e), FLEGW, bodyF, outl)
    fFoot(ex.foot, f.legN.e, f.ftN, C, bodyF, C.body, outl, false, ex.floorN)
    if (ptsLegN.isNotEmpty()) {
        clipPath(fOutline(ptsLegN)) {
            fSpindle(ptsLegN, 0.05f, 0.49f, -0.36f, floatArrayOf(0f, 1.2f, 0.3f, 2.05f, 0.72f, 1.75f, 0.87f, 1.3f, 1f, 0.6f), C, ex.st("quads"))
            fSpindle(ptsLegN, 0.04f, 0.505f, 0.40f, floatArrayOf(0f, 1.4f, 0.35f, 2.0f, 0.75f, 1.4f, 1f, 0.55f), C, ex.st("hams"))
            fSpindle(ptsLegN, 0.535f, 0.80f, 0.32f, floatArrayOf(0f, 0.85f, 0.3f, 1.7f, 0.65f, 1.3f, 1f, 0.45f), C, ex.st("calf"))
            fSpindle(ptsLegN, 0.55f, 0.96f, -0.3f, floatArrayOf(0f, 0.65f, 0.4f, 1.0f, 1f, 0.4f), C, ex.st("tibia"))
            fCut(fEdge(ptsLegN, 0.71f, 0.52f), fEdge(ptsLegN, 0.77f, 0.55f), fEdge(ptsLegN, 0.83f, 0.36f), C, 0.16f, 0.3f)
            fCut(fEdge(ptsLegN, 0.40f, -0.5f), fEdge(ptsLegN, 0.455f, -0.85f), fEdge(ptsLegN, 0.505f, -0.3f), C, 0.18f, 0.35f)
        }
        // gluteo: sube del isquiotibial alto por la cadera
        val gluAx = ArrayList<Offset>()
        gluAx.add(fEdge(ptsLegN, 0.12f, 0.9f))
        gluAx.add(fEdge(ptsLegN, 0.05f, 0.62f))
        gluAx.addAll(fAxisT(tp, 0.0f, 0.17f, -0.68f))
        if (gluAx.size >= 2) {
            fPiece(fChainPts(gluAx, floatArrayOf(0f, 0.55f, 0.35f, 2.0f, 0.6f, 2.15f, 1f, 0.5f), 14), C, ex.st("glute"))
        }
    }
    fHead(f.sh, f.to, f.hd, C, false)
    fArmMuscles(fLimb(listOf(f.shN, f.armN.j, f.armN.e), FARMW, bodyF, outl), C, ex)
    fHand(f.armN.e, f.hnN, C, bodyF, outl, ex.grips)
    fDeltCap(f.shN, f.armN.j, C, ex.st("delt"))
}

private fun DrawScope.fFrontLeg(pts: List<FPt>, C: FPal, ex: FEx) {
    if (pts.isEmpty()) return
    clipPath(fOutline(pts)) {
        fSpindle(pts, 0.05f, 0.5f, -0.22f, floatArrayOf(0f, 1.15f, 0.32f, 1.95f, 0.75f, 1.5f, 1f, 0.55f), C, ex.st("quads"))
        fSpindle(pts, 0.06f, 0.42f, 0.62f, floatArrayOf(0f, 0.8f, 0.4f, 1.35f, 1f, 0.45f), C, ex.st("adduct"))
        fSpindle(pts, 0.05f, 0.4f, -0.72f, floatArrayOf(0f, 0.7f, 0.4f, 1.2f, 1f, 0.4f), C, ex.st("abduct"))
        fSpindle(pts, 0.55f, 0.82f, 0.3f, floatArrayOf(0f, 0.8f, 0.32f, 1.6f, 0.7f, 1.2f, 1f, 0.45f), C, ex.st("calf"))
        fSpindle(pts, 0.55f, 0.82f, -0.3f, floatArrayOf(0f, 0.75f, 0.32f, 1.5f, 0.7f, 1.1f, 1f, 0.42f), C, ex.st("calf"))
    }
}

private fun DrawScope.fFigFront(ex: FEx, C: FPal, f: FFig) {
    val bodyF = C.bodyG
    val outl = C.outline
    val far = C.farG
    val ofar = C.outlineFar
    f.armF?.let {
        fArmMuscles(fLimb(listOf(f.shF, it.j, it.e), FARMW, far, ofar), C, ex)
        fHand(it.e, f.hnF, C, far, ofar, ex.grips)
        fDeltCap(f.shF, it.j, C, ex.st("delt"))
    }
    f.legF?.let {
        val ptsLF = fLimb(listOf(f.hpF, it.j, it.e), FLEGW, far, ofar)
        val k = if (ex.footF >= 0) ex.footF else ex.foot
        fFoot(k, it.e, f.ftF, C, far, C.far, ofar, true, ex.floorF)
        fFrontLeg(ptsLF, C, ex)
    }
    val tp = fTorsoPts(f.hip, f.to, true)
    val tPath = fOutline(tp.pts, tp.wl, tp.wr)
    drawPath(tPath, bodyF)
    drawPath(tPath, outl, style = Stroke(0.3f))
    clipPath(tPath) {
        val stL = ex.st("lats")
        fSpindleT(tp, 0.38f, 0.76f, 0.86f, floatArrayOf(0f, 0.5f, 0.45f, 1.25f, 1f, 0.4f), C, stL)
        fSpindleT(tp, 0.38f, 0.76f, -0.86f, floatArrayOf(0f, 0.5f, 0.45f, 1.25f, 1f, 0.4f), C, stL)
        val stO = ex.st("obli")
        fSpindleT(tp, 0.16f, 0.5f, 0.7f, floatArrayOf(0f, 0.55f, 0.5f, 1.05f, 1f, 0.42f), C, stO)
        fSpindleT(tp, 0.16f, 0.5f, -0.7f, floatArrayOf(0f, 0.55f, 0.5f, 1.05f, 1f, 0.42f), C, stO)
        val stA = ex.st("abs")
        fSpindleT(tp, 0.14f, 0.58f, 0.3f, floatArrayOf(0f, 0.7f, 0.5f, 0.95f, 1f, 0.6f), C, stA)
        fSpindleT(tp, 0.14f, 0.58f, -0.3f, floatArrayOf(0f, 0.7f, 0.5f, 0.95f, 1f, 0.6f), C, stA)
        val stC = ex.st("chest")
        fSpindleT(tp, 0.6f, 0.87f, 0.52f, floatArrayOf(0f, 0.6f, 0.45f, 1.5f, 1f, 0.5f), C, stC)
        fSpindleT(tp, 0.6f, 0.87f, -0.52f, floatArrayOf(0f, 0.6f, 0.45f, 1.5f, 1f, 0.5f), C, stC)
        val stT = ex.st("traps")
        fSpindleT(tp, 0.88f, 1.0f, 0.42f, floatArrayOf(0f, 0.45f, 0.5f, 1.0f, 1f, 0.3f), C, stT)
        fSpindleT(tp, 0.88f, 1.0f, -0.42f, floatArrayOf(0f, 0.45f, 0.5f, 1.0f, 1f, 0.3f), C, stT)
        for (u in floatArrayOf(0.30f, 0.42f, 0.54f)) {
            fCut(fEdgeT(tp, u, 0.62f), fEdgeT(tp, u, 0f), fEdgeT(tp, u, -0.62f), C, 0.17f, 0.35f)
        }
        fCut(fEdgeT(tp, 0.58f, 0.06f), fEdgeT(tp, 0.36f, 0.06f), fEdgeT(tp, 0.16f, 0.06f), C, 0.15f, 0.3f)
    }
    val ptsLN = fLimb(listOf(f.hpN, f.legN.j, f.legN.e), FLEGW, bodyF, outl)
    fFoot(ex.foot, f.legN.e, f.ftN, C, bodyF, C.body, outl, true, ex.floorN)
    fFrontLeg(ptsLN, C, ex)
    // entrepierna
    val dn = -f.up
    val cro = f.hip + dn * 0.3f
    fCut(cro - f.rt * 2.45f + dn * 3.3f, cro, cro + f.rt * 2.45f + dn * 3.3f, C, 0.26f, 0.6f)
    fHead(f.sh, f.to, f.hd, C, true)
    fArmMuscles(fLimb(listOf(f.shN, f.armN.j, f.armN.e), FARMW, bodyF, outl), C, ex)
    fHand(f.armN.e, f.hnN, C, bodyF, outl, ex.grips)
    fDeltCap(f.shN, f.armN.j, C, ex.st("delt"))
}

/* ---------------- fotograma completo ---------------- */

private fun DrawScope.fFigure(ex: FEx, C: FPal, f: FFig) {
    if (ex.front) fFigFront(ex, C, f) else fFigSide(ex, C, f)
}

/**
 * Un fotograma del ejercicio: t=0 es como empieza, t=1 como termina.
 * Con `detail` añade la cuadrícula, la postura final en fantasma y la
 * flecha del recorrido (solo en la vista grande).
 */
internal fun DrawScope.drawForjaFrame(
    ex: FEx,
    t: Float,
    dark: Boolean,
    detail: Boolean = false,
    gridColor: Color = Color.Unspecified
) {
    val C = FPal.of(dark)
    if (detail && gridColor != Color.Unspecified) {
        var g = 8f
        while (g < 64f) {
            drawLine(gridColor, Offset(g, 0f), Offset(g, 64f), strokeWidth = 0.18f)
            drawLine(gridColor, Offset(0f, g), Offset(64f, g), strokeWidth = 0.18f)
            g += 8f
        }
    }
    drawLine(C.grid, Offset(4f, FG), Offset(60f, FG), strokeWidth = 0.4f)
    if (ex.shr > 0f) {
        withTransform({
            translate(0f, FG + 0.6f)
            scale(1f, 0.16f, Offset.Zero)
            translate(0f, -(FG + 0.6f))
        }) {
            drawCircle(
                Brush.radialGradient(
                    listOf(C.shadow, Color.Transparent),
                    center = Offset(ex.shx, FG + 0.4f), radius = ex.shr
                ),
                ex.shr, Offset(ex.shx, FG + 0.6f)
            )
        }
    }
    if (detail && !ex.still) {
        val gf = fSolve(ex.b, ex.mode)
        drawIntoCanvas { canvas ->
            val paint = Paint().apply { alpha = 0.22f }
            canvas.saveLayer(Rect(0f, 0f, 64f, 64f), paint)
            fFigure(ex, C, gf)
            canvas.restore()
        }
    }
    val f = fSolve(fLerpPose(ex.a, ex.b, t), ex.mode)
    fGear(ex, f, C, 0)
    fFigure(ex, C, f)
    fGear(ex, f, C, 1)
    if (detail && !ex.still) fArrow(ex, C)
}

/** Flecha de doble punta con el recorrido del punto que más se mueve. */
private fun DrawScope.fArrow(ex: FEx, C: FPal) {
    val a = fSolve(ex.a, ex.mode)
    val b = fSolve(ex.b, ex.mode)
    val cand = listOf(
        a.armN.e to b.armN.e,
        a.legN.e to b.legN.e,
        a.hip to b.hip,
        a.sh to b.sh
    )
    var best = cand[0]
    var bd = 0f
    for (c in cand) {
        val d = (c.second - c.first).getDistance()
        if (d > bd) { bd = d; best = c }
    }
    if (bd < 4f) return
    val d = fNorm(best.second - best.first)
    val n = Offset(-d.y, d.x)
    val p0 = best.first + d * 1.4f + n * 3.2f
    val p1 = best.second - d * 1.4f + n * 3.2f
    val col = Color(0xFF48E060)
    drawLine(col, p0, p1, strokeWidth = 1.0f, cap = StrokeCap.Round)
    for ((tip, dir) in listOf(p0 to -d, p1 to d)) {
        val h = Path()
        val back = tip - dir * 2.0f
        h.moveTo(tip.x, tip.y)
        h.lineTo(back.x + n.x * 1.05f, back.y + n.y * 1.05f)
        h.lineTo(back.x - n.x * 1.05f, back.y - n.y * 1.05f)
        h.close()
        drawPath(h, col)
    }
}

/**
 * Encuadre de la zona que trabaja: caja de las partes del cuerpo con
 * músculo primario, en las dos posturas. Devuelve (escala, centro) o
 * null si acercarse no aporta nada.
 */
internal fun forjaFocusBox(ex: FEx): Pair<Float, Offset>? {
    val torso = setOf("chest", "abs", "obli", "lats", "traps", "lowback")
    val arm = setOf("bi", "tri", "forearm")
    val leg = setOf("quads", "hams", "calf", "tibia", "adduct", "abduct")
    var x0 = Float.MAX_VALUE; var y0 = Float.MAX_VALUE
    var x1 = -Float.MAX_VALUE; var y1 = -Float.MAX_VALUE
    var found = false
    fun put(p: Offset, r: Float) {
        x0 = min(x0, p.x - r); y0 = min(y0, p.y - r)
        x1 = max(x1, p.x + r); y1 = max(y1, p.y + r)
        found = true
    }
    for (v in listOf(ex.a, ex.b)) {
        val f = fSolve(v, ex.mode)
        if (ex.prim.any { it in torso }) { put(f.hip, 3.4f); put(f.sh, 3.4f) }
        if (ex.prim.any { it in arm }) {
            put(f.shN, 2.4f); put(f.armN.j, 2.4f); put(f.armN.e, 2.4f)
            f.armF?.let { put(it.j, 2.4f); put(it.e, 2.4f) }
        }
        if (ex.prim.any { it in leg }) {
            put(f.hpN, 3.4f); put(f.legN.j, 3.4f); put(f.legN.e, 3.4f)
            f.legF?.let { put(it.j, 3.4f); put(it.e, 3.4f) }
        }
        if (ex.prim.contains("delt")) {
            put(f.shN, 3.2f); put(f.armN.j, 3.2f)
            f.armF?.let { put(it.j, 3.2f) }
        }
        if (ex.prim.contains("glute")) { put(f.hpN, 4f); put(f.legN.j, 3f) }
    }
    if (!found) return null
    val m = 7f
    val s = min(64f / (x1 - x0 + 2 * m), 64f / (y1 - y0 + 2 * m)).coerceAtMost(2.2f)
    if (s < 1.25f) return null
    return s to Offset((x0 + x1) / 2f, (y0 + y1) / 2f)
}

private fun Path.arcToRad(rect: Rect, start: Float, sweep: Float, forceMove: Boolean) {
    arcTo(rect, start / D2R, sweep / D2R, forceMove)
}
