package com.jotam.mispasos.ui.gym

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.withSaveLayer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * =============================== FORJA v2.31 ===============================
 * Animaciones de ejercicio DISEÑADAS UNA POR UNA (estilo app de gimnasio):
 * 130 ejercicios (los 100 más populares + 30 elegidos) tienen su escena propia con
 * poses de esqueleto escritas a mano (FK con huesos rígidos; manos/pies
 * anclados al equipo se resuelven con IK de 2 huesos). El muñeco es un
 * cuerpo gris claro con volumen (luz interior, extremidad lejana oscura,
 * shorts, zapatillas, cabeza lisa) y el músculo que trabaja se enciende
 * con el color del grupo muscular. El equipo se dibuja por escena: bancos,
 * torres de polea con cable siempre tenso, barras con disco, mancuernas,
 * máquinas con palancas y rodillos.
 * Lienzo lógico: 64×64 (igual que los pictos estáticos).
 */

// ---------- paleta ----------
private val HBody = Color(0xFFD7DCE2)
private val HBodyE = Color(0xFF5E6672)
private val HBodyHi = Color(0xFFECEFF3)
private val HFar = Color(0xFF7C8591)
private val HFarE = Color(0xFF4E5560)
private val HShort = Color(0xFF383F4E)
private val HShortE = Color(0xFF1D212B)
private val HShortF = Color(0xFF2D333F)
private val HShoe = Color(0xFF282C34)
private val HShoeE = Color(0xFF14171D)
private val HShoeF = Color(0xFF21242B)
private val HGear = Color(0xFF343943)
private val HGearE = Color(0xFF161920)
private val HMov = Color(0xFF58606E)
private val HMovE = Color(0xFF242831)
private val HCable = Color(0xFF9EA6B1)
private val HArrow = Color(0xFF48E060)
private val HShadow = Color(0x46000000)
private val HFloor = Color(0xFF3A3F4A)

// ---------- huesos (unidades de lienzo 64) ----------
private const val H_TORSO = 17f
private const val H_NECK = 2.1f
private const val H_HEAD_RX = 3.4f
private const val H_HEAD_RY = 3.9f
private const val H_ARM_U = 8.5f
private const val H_ARM_F = 8.0f
private const val H_FIST = 1.9f
private const val H_LEG_U = 10.5f
private const val H_LEG_F = 9.5f
private const val H_FOOT = 4.7f
private const val H_SH_W = 5.2f
private const val H_HIP_W = 3.0f
private const val H_W_TORSO0 = 7.7f
private const val H_W_TORSO1 = 6.9f
private const val H_W_ARM_U0 = 3.3f
private const val H_W_ARM_U1 = 2.8f
private const val H_W_ARM_F0 = 2.8f
private const val H_W_ARM_F1 = 2.2f
private const val H_W_LEG_U0 = 4.9f
private const val H_W_LEG_U1 = 3.8f
private const val H_W_LEG_F0 = 3.6f
private const val H_W_LEG_F1 = 2.4f
private const val H_W_NECK = 2.6f
private const val H_W_SHOE = 2.7f
private const val H_R_DELT = 3.0f
private const val H_R_HIP = 3.2f

// ---------- geometría ----------
private fun hDir(deg: Float): Offset {  // 0 = abajo, 90 = +x (delante), 180 = arriba
    val r = Math.toRadians(deg.toDouble())
    return Offset(sin(r).toFloat(), cos(r).toFloat())
}

private fun hUp(deg: Float): Offset {   // 0 = arriba, + = se inclina hacia +x
    val r = Math.toRadians(deg.toDouble())
    return Offset(sin(r).toFloat(), -cos(r).toFloat())
}

private fun hRot90(v: Offset) = Offset(-v.y, v.x)
private fun hNorm(v: Offset): Offset {
    val d = hypot(v.x, v.y)
    return if (d > 1e-6f) Offset(v.x / d, v.y / d) else Offset(0f, -1f)
}

private fun hLerp(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun hLerp(a: Offset, b: Offset, t: Float) =
    Offset(hLerp(a.x, b.x, t), hLerp(a.y, b.y, t))

/**
 * IK de 2 huesos. `pref` dice hacia dónde debe caer el codo/rodilla en
 * grados de pantalla (90 = +x delante, -90 = atrás, 0 = abajo, 180 =
 * arriba). Los huesos son RÍGIDOS: si el efector no se alcanza, se acerca
 * (nunca se estira un hueso).
 */
private fun hIk2(root: Offset, effIn: Offset, l1: Float, l2: Float, pref: Float): Pair<Offset, Offset> {
    var eff = effIn
    var d = hypot(eff.x - root.x, eff.y - root.y)
    if (d < 1e-5f) return Offset(root.x, root.y + l1) to Offset(root.x, root.y + l1 + l2)
    val mx = l1 + l2 - 0.15f
    if (d > mx) { eff = root + hNorm(eff - root) * mx; d = mx }
    val mn = kotlin.math.abs(l1 - l2) + 0.2f
    if (d < mn) { eff = root + hNorm(eff - root) * mn; d = mn }
    val a = (l1 * l1 - l2 * l2 + d * d) / (2f * d)
    val h2 = l1 * l1 - a * a
    val h = if (h2 > 0f) sqrt(h2) else 0f
    val u = hNorm(eff - root)
    val pn = hRot90(u)
    val mid = root + u * a
    val pv = hDir(pref)
    val s = if (pn.x * pv.x + pn.y * pv.y >= 0f) 1f else -1f
    return mid + pn * (h * s) to eff
}

// ---------- pose ----------
/**
 * Una pose del esqueleto. Todos los ángulos son ABSOLUTOS en pantalla
 * (hDir): 0 = abajo, 90 = delante (+x), 180 = arriba. `to` inclina el
 * torso (0 = erguido, + = hacia delante); `tb` dobla el segmento torácico
 * extra (encorvarse); `hd` gira la cabeza respecto al eje; `nk` encoge el
 * cuello (encogimientos); `tsc` escorza el torso (agacharse en vista
 * frontal). Miembros: o efector fijo (`wr`/`ak` + preferencia de codo
 * `eb`/rodilla `kb`) o ángulos FK (`sh`/`fa`, `hp`/`sn`). `ft` es el
 * ángulo del pie (0 = punta adelante horizontal).
 */
internal data class HPose(
    val px: Float, val py: Float, val to: Float,
    val tb: Float = 0f, val hd: Float = 0f, val nk: Float = 1f, val tsc: Float = 1f,
    val wrN: Offset? = null, val ebN: Float = -60f, val shN: Float? = null, val faN: Float? = null,
    val wrF: Offset? = null, val ebF: Float = -60f, val shF: Float? = null, val faF: Float? = null,
    val akN: Offset? = null, val kbN: Float = 90f, val hpN: Float? = null, val snN: Float? = null,
    val ftN: Float? = null,
    val akF: Offset? = null, val kbF: Float = 90f, val hpF: Float? = null, val snF: Float? = null,
    val ftF: Float? = null
)

private fun hLerpN(a: Float?, b: Float?, t: Float): Float? {
    val x = a ?: b ?: return null
    val y = b ?: a ?: return null
    return hLerp(x, y, t)
}

private fun hLerpN(a: Offset?, b: Offset?, t: Float): Offset? {
    val x = a ?: b ?: return null
    val y = b ?: a ?: return null
    return hLerp(x, y, t)
}

private fun hLerpPose(a: HPose, b: HPose, t: Float) = HPose(
    px = hLerp(a.px, b.px, t), py = hLerp(a.py, b.py, t), to = hLerp(a.to, b.to, t),
    tb = hLerp(a.tb, b.tb, t), hd = hLerp(a.hd, b.hd, t), nk = hLerp(a.nk, b.nk, t),
    tsc = hLerp(a.tsc, b.tsc, t),
    wrN = hLerpN(a.wrN, b.wrN, t), ebN = hLerp(a.ebN, b.ebN, t),
    shN = hLerpN(a.shN, b.shN, t), faN = hLerpN(a.faN, b.faN, t),
    wrF = hLerpN(a.wrF, b.wrF, t), ebF = hLerp(a.ebF, b.ebF, t),
    shF = hLerpN(a.shF, b.shF, t), faF = hLerpN(a.faF, b.faF, t),
    akN = hLerpN(a.akN, b.akN, t), kbN = hLerp(a.kbN, b.kbN, t),
    hpN = hLerpN(a.hpN, b.hpN, t), snN = hLerpN(a.snN, b.snN, t),
    ftN = hLerpN(a.ftN, b.ftN, t),
    akF = hLerpN(a.akF, b.akF, t), kbF = hLerp(a.kbF, b.kbF, t),
    hpF = hLerpN(a.hpF, b.hpF, t), snF = hLerpN(a.snF, b.snF, t),
    ftF = hLerpN(a.ftF, b.ftF, t)
)

// ---------- esqueleto resuelto ----------
internal class HLimb(val root: Offset, val mid: Offset, val eff: Offset)

internal class HFig(
    val front_: Boolean,
    val pel: Offset, val mid: Offset, val sh: Offset,
    val neckA: Offset, val neckB: Offset,
    val headC: Offset, val headA: Float,
    val front: Offset,
    val armN: HLimb, val armF: HLimb,
    val legN: HLimb, val legF: HLimb,
    val ftdN: Offset, val ftdF: Offset
)

private fun hSolve(p: HPose, frontView: Boolean): HFig {
    val pel = Offset(p.px, p.py)
    val mid = pel + hUp(p.to) * (H_TORSO * 0.45f * p.tsc)
    val sh = mid + hUp(p.to + p.tb) * (H_TORSO * 0.55f * p.tsc)
    val nb = sh + hUp(p.to + p.tb + p.hd) * (H_NECK * p.nk)
    val headC = nb + hUp(p.to + p.tb + p.hd) * (H_HEAD_RY * 0.78f)
    val front = hRot90(hUp(p.to + p.tb))
    val axisDn = hNorm(pel - sh)

    fun arm(near: Boolean): HLimb {
        val wr = if (near) p.wrN else p.wrF
        val eb = if (near) p.ebN else p.ebF
        val sa = if (near) p.shN else p.shF
        val fa = if (near) p.faN else p.faF
        val shp = if (frontView) {
            val side = if (near) 1f else -1f
            sh + Offset(side * H_SH_W, 0.9f)
        } else sh + axisDn * 1.4f + front * 0.3f
        if (wr != null) {
            val (el, w2) = hIk2(shp, wr, H_ARM_U, H_ARM_F, eb)
            return HLimb(shp, el, w2)
        }
        val s0 = sa ?: 4f
        val f0 = fa ?: s0
        return if (frontView) {
            val side = if (near) 1f else -1f
            fun dv(ang: Float): Offset {
                val r = Math.toRadians(ang.toDouble())
                return Offset(side * sin(r).toFloat(), cos(r).toFloat())
            }
            val el = shp + dv(s0) * H_ARM_U
            HLimb(shp, el, el + dv(f0) * H_ARM_F)
        } else {
            val el = shp + hDir(s0) * H_ARM_U
            HLimb(shp, el, el + hDir(f0) * H_ARM_F)
        }
    }

    fun leg(near: Boolean): Pair<HLimb, Offset> {
        val ak = if (near) p.akN else p.akF
        val kb = if (near) p.kbN else p.kbF
        val hp = if (near) p.hpN else p.hpF
        val sn = if (near) p.snN else p.snF
        val ft = if (near) p.ftN else p.ftF
        val hpp = if (frontView) {
            val side = if (near) 1f else -1f
            pel + Offset(side * H_HIP_W, 0.4f)
        } else pel
        val limb = if (ak != null) {
            val (kn, a2) = hIk2(hpp, ak, H_LEG_U, H_LEG_F, kb)
            HLimb(hpp, kn, a2)
        } else {
            val h0 = hp ?: 2f
            val s0 = sn ?: h0
            if (frontView) {
                val side = if (near) 1f else -1f
                fun dv(ang: Float): Offset {
                    val r = Math.toRadians(ang.toDouble())
                    return Offset(side * sin(r).toFloat(), cos(r).toFloat())
                }
                val kn = hpp + dv(h0) * H_LEG_U
                HLimb(hpp, kn, kn + dv(s0) * H_LEG_F)
            } else {
                val kn = hpp + hDir(h0) * H_LEG_U
                HLimb(hpp, kn, kn + hDir(s0) * H_LEG_F)
            }
        }
        val fd = if (ft != null) {
            val r = Math.toRadians(ft.toDouble())
            Offset(cos(r).toFloat(), sin(r).toFloat())
        } else if (frontView) {
            Offset(0.35f * (if (near) 1f else -1f), 0.94f)
        } else {
            var f = hRot90(hNorm(limb.eff - limb.mid))
            if (f.y > 0f) f = Offset(-f.x, -f.y)
            f
        }
        return limb to fd
    }

    val (legN, ftdN) = leg(true)
    val (legF, ftdF) = leg(false)
    return HFig(
        front_ = frontView, pel = pel, mid = mid, sh = sh,
        neckA = sh, neckB = nb, headC = headC, headA = p.to + p.tb + p.hd,
        front = front, armN = arm(true), armF = arm(false),
        legN = legN, legF = legF, ftdN = ftdN, ftdF = ftdF
    )
}

// ---------- dibujo del cuerpo ----------
private fun DrawScope.hTaper(p0: Offset, p1: Offset, w0: Float, w1: Float, c: Color) {
    val d = p1 - p0
    val len = d.getDistance()
    if (len < 0.01f) {
        drawCircle(c, maxOf(w0, w1) / 2f, p0)
        return
    }
    val n = Offset(-d.y / len, d.x / len)
    val path = Path().apply {
        moveTo(p0.x + n.x * w0 / 2f, p0.y + n.y * w0 / 2f)
        lineTo(p1.x + n.x * w1 / 2f, p1.y + n.y * w1 / 2f)
        lineTo(p1.x - n.x * w1 / 2f, p1.y - n.y * w1 / 2f)
        lineTo(p0.x - n.x * w0 / 2f, p0.y - n.y * w0 / 2f)
        close()
    }
    drawPath(path, c)
    drawCircle(c, w0 / 2f, p0)
    drawCircle(c, w1 / 2f, p1)
}

/** Cadena de 3 puntos con contorno (edge) y relleno. */
private fun DrawScope.hChain(
    a: Offset, b: Offset, c: Offset,
    w0: Float, w1: Float, w2: Float,
    fill: Color, edge: Color, eg: Float = 1.7f
) {
    hTaper(a, b, w0 + eg, w1 + eg, edge)
    hTaper(b, c, w1 + eg, w2 + eg, edge)
    hTaper(a, b, w0, w1, fill)
    hTaper(b, c, w1, w2, fill)
}

private fun DrawScope.hEllipseRot(c: Offset, rx: Float, ry: Float, deg: Float, col: Color) {
    withTransform({ rotate(deg, c) }) {
        drawOval(col, Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
    }
}

private fun DrawScope.hArm(limb: HLimb, fill: Color, edge: Color, fist: Boolean = true) {
    hChain(limb.root, limb.mid, limb.eff,
        H_W_ARM_U0, (H_W_ARM_U1 + H_W_ARM_F0) / 2f, H_W_ARM_F1, fill, edge)
    if (fist) {
        drawCircle(edge, H_FIST + 0.8f, limb.eff)
        drawCircle(fill, H_FIST, limb.eff)
    }
}

private fun DrawScope.hLeg(
    limb: HLimb, ftd: Offset,
    fill: Color, edge: Color, shoe: Color, shoeE: Color,
    shortC: Color?, shortE: Color?
) {
    hChain(limb.root, limb.mid, limb.eff,
        H_W_LEG_U0, (H_W_LEG_U1 + H_W_LEG_F0) / 2f, H_W_LEG_F1, fill, edge)
    val toe = limb.eff + ftd * H_FOOT
    val heel = limb.eff - ftd * 1.0f
    hTaper(heel, toe, H_W_SHOE + 1.5f, H_W_SHOE + 1.5f, shoeE)
    hTaper(heel, toe, H_W_SHOE, H_W_SHOE, shoe)
    if (shortC != null && shortE != null) {
        val sEnd = hLerp(limb.root, limb.mid, 0.45f)
        hTaper(limb.root, sEnd, H_W_LEG_U0 + 2.2f, H_W_LEG_U0 + 1.4f, shortE)
        hTaper(limb.root, sEnd, H_W_LEG_U0 + 1.1f, H_W_LEG_U0 + 0.4f, shortC)
    }
}

private fun DrawScope.hTorso(f: HFig, fill: Color, edge: Color) {
    hChain(f.sh, f.mid, f.pel,
        H_W_TORSO0, (H_W_TORSO0 + H_W_TORSO1) / 2f, H_W_TORSO1, fill, edge)
    drawCircle(fill, H_R_HIP, f.pel)
    val hi0 = hLerp(f.sh, f.mid, 0.1f) + Offset(-0.7f, -0.5f)
    val hi1 = hLerp(f.mid, f.pel, 0.5f) + Offset(-0.7f, -0.5f)
    hTaper(hi0, hi1, H_W_TORSO0 * 0.42f, H_W_TORSO1 * 0.4f, HBodyHi)
}

private fun DrawScope.hHead(f: HFig, fill: Color, edge: Color) {
    hTaper(f.neckA, f.neckB, H_W_NECK + 1.6f, H_W_NECK + 1.6f, edge)
    hTaper(f.neckA, f.neckB, H_W_NECK, H_W_NECK, fill)
    hEllipseRot(f.headC, H_HEAD_RX + 0.8f, H_HEAD_RY + 0.8f, f.headA, edge)
    hEllipseRot(f.headC, H_HEAD_RX, H_HEAD_RY, f.headA, fill)
    hEllipseRot(f.headC + Offset(-0.8f, -1.0f), H_HEAD_RX * 0.5f, H_HEAD_RY * 0.5f, f.headA, HBodyHi)
}

// ---------- músculo activo ----------
/** Parche encendido: cápsula (cap=true) o elipse rotada (cap=false). */
internal class HPatch(
    val cap: Boolean, val p0: Offset, val p1: Offset,
    val w0: Float, val w1: Float, val deg: Float = 0f
)

private fun capP(p0: Offset, p1: Offset, w0: Float, w1: Float) = HPatch(true, p0, p1, w0, w1)
private fun ellP(c: Offset, rx: Float, ry: Float, deg: Float) = HPatch(false, c, c, rx, ry, deg)

private fun hMusclePatches(f: HFig, kind: String): List<HPatch> {
    val out = ArrayList<HPatch>(3)
    val sides = if (f.front_) listOf(f.armN, f.armF) else listOf(f.armN)
    val legSides = if (f.front_) listOf(f.legN, f.legF) else listOf(f.legN)
    when (kind) {
        "chest" -> if (f.front_) {
            out += ellP(hLerp(f.sh, f.mid, 0.3f) + Offset(2.4f, 0f), 2.5f, 2.0f, 0f)
            out += ellP(hLerp(f.sh, f.mid, 0.3f) + Offset(-2.4f, 0f), 2.5f, 2.0f, 0f)
        } else {
            val c = hLerp(f.sh, f.mid, 0.32f) + f.front * 2.1f
            out += ellP(c, 3.1f, 2.4f, f.headA + 90f)
        }
        "back", "lats" -> if (f.front_) {
            out += capP(hLerp(f.sh, f.mid, 0.25f) + Offset(3.1f, 0f), f.mid + Offset(1.7f, 1.5f), 2.4f, 1.7f)
            out += capP(hLerp(f.sh, f.mid, 0.25f) + Offset(-3.1f, 0f), f.mid + Offset(-1.7f, 1.5f), 2.4f, 1.7f)
        } else {
            out += capP(
                hLerp(f.sh, f.mid, 0.12f) - f.front * 2.3f,
                hLerp(f.mid, f.pel, 0.25f) - f.front * 1.7f, 2.8f, 2.2f
            )
        }
        "traps" -> if (f.front_) {
            out += capP(f.neckA + Offset(1.4f, -0.7f), f.neckA + Offset(4.0f, 1.4f), 1.7f, 2.3f)
            out += capP(f.neckA + Offset(-1.4f, -0.7f), f.neckA + Offset(-4.0f, 1.4f), 1.7f, 2.3f)
        } else {
            out += ellP(f.neckA - f.front * 1.2f + Offset(0f, -0.4f), 2.6f, 1.9f, f.headA)
        }
        "abs" -> if (f.front_) {
            out += capP(f.mid + Offset(0f, -1.5f), hLerp(f.mid, f.pel, 0.8f), 2.6f, 2.2f)
        } else {
            out += capP(
                hLerp(f.sh, f.mid, 0.75f) + f.front * 1.9f,
                hLerp(f.mid, f.pel, 0.75f) + f.front * 1.6f, 2.5f, 2.1f
            )
        }
        "obl" -> if (f.front_) {
            out += capP(f.mid + Offset(2.6f, -0.5f), hLerp(f.mid, f.pel, 0.7f) + Offset(2.2f, 0f), 1.6f, 1.4f)
            out += capP(f.mid + Offset(-2.6f, -0.5f), hLerp(f.mid, f.pel, 0.7f) + Offset(-2.2f, 0f), 1.6f, 1.4f)
        } else {
            out += capP(f.mid + f.front * 1.3f, hLerp(f.mid, f.pel, 0.85f) + f.front * 1.0f, 2.2f, 1.9f)
        }
        "glute" -> out += ellP(f.pel - f.front * 2.2f + Offset(0f, -0.3f), 2.6f, 2.3f, 0f)
        "lowback" -> out += capP(
            hLerp(f.mid, f.pel, 0.15f) - f.front * 1.9f,
            hLerp(f.mid, f.pel, 0.8f) - f.front * 1.6f, 2.3f, 2.0f
        )
        "glute_front" -> {
            out += ellP(f.pel + Offset(3.0f, 0.3f), 2.0f, 2.4f, 0f)
            out += ellP(f.pel + Offset(-3.0f, 0.3f), 2.0f, 2.4f, 0f)
        }
        "delt" -> sides.forEach { out += ellP(it.root, H_R_DELT * 0.98f, H_R_DELT * 0.98f, 0f) }
        "delt_n" -> out += ellP(f.armN.root, H_R_DELT * 0.98f, H_R_DELT * 0.98f, 0f)
        "rear_delt" -> sides.forEach {
            val c = if (f.front_) it.root else it.root - f.front * 1.2f
            out += ellP(c, H_R_DELT * 0.9f, H_R_DELT * 0.9f, 0f)
        }
        "bi", "tri" -> sides.forEach { limb ->
            val off = if (kind == "bi") 0.9f else -0.9f
            val n = hRot90(hNorm(limb.mid - limb.root))
            out += capP(
                hLerp(limb.root, limb.mid, 0.22f) - n * off,
                hLerp(limb.root, limb.mid, 0.8f) - n * off, 2.2f, 1.9f
            )
        }
        "forearm" -> {
            out += capP(hLerp(f.armN.mid, f.armN.eff, 0.2f), hLerp(f.armN.mid, f.armN.eff, 0.8f), 2.1f, 1.7f)
        }
        "quads" -> legSides.forEach { limb ->
            out += capP(hLerp(limb.root, limb.mid, 0.42f), hLerp(limb.root, limb.mid, 0.9f), 2.9f, 2.2f)
        }
        "hams" -> {
            val limb = f.legN
            val n = hRot90(hNorm(limb.mid - limb.root))
            out += capP(
                hLerp(limb.root, limb.mid, 0.45f) + n * 0.8f,
                hLerp(limb.root, limb.mid, 0.92f) + n * 0.6f, 2.6f, 2.0f
            )
        }
        "calf" -> {
            out += capP(hLerp(f.legN.mid, f.legN.eff, 0.2f), hLerp(f.legN.mid, f.legN.eff, 0.68f), 2.6f, 1.8f)
        }
    }
    return out
}

private fun DrawScope.hDrawPatches(patches: List<HPatch>, col: Color) {
    patches.forEach { p ->
        if (p.cap) hTaper(p.p0, p.p1, p.w0, p.w1, col)
        else hEllipseRot(p.p0, p.w0, p.w1, p.deg, col)
    }
}

/** El músculo del torso se pinta ANTES de piernas/brazos; el resto encima. */
private val TORSO_MUS = setOf("back", "lats", "abs", "obl", "chest", "traps", "lowback")
private val LEG_MUS = setOf("quads", "hams", "calf")
private val ARM_MUS = setOf("bi", "tri", "forearm")
private val SH_MUS = setOf("delt", "delt_n", "rear_delt")

internal fun DrawScope.hDrawFig(f: HFig, mus: String, mcol: Color) {
    if (!f.front_) {
        hArm(f.armF, HFar, HFarE)
        hLeg(f.legF, f.ftdF, HFar, HFarE, HShoeF, HShoeE, HShortF, HShortE)
        hTorso(f, HBody, HBodyE)
        if (mus in TORSO_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        hLeg(f.legN, f.ftdN, HBody, HBodyE, HShoe, HShoeE, HShort, HShortE)
        drawCircle(HShortE, H_R_HIP + 1.5f, f.pel)
        drawCircle(HShort, H_R_HIP + 0.7f, f.pel)
        if (mus == "glute" || mus in LEG_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        hHead(f, HBody, HBodyE)
        drawCircle(HBodyE, H_R_DELT + 0.8f, f.armN.root)
        drawCircle(HBody, H_R_DELT, f.armN.root)
        if (mus in SH_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        hArm(f.armN, HBody, HBodyE)
        if (mus in ARM_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
    } else {
        hLeg(f.legN, f.ftdN, HBody, HBodyE, HShoe, HShoeE, HShort, HShortE)
        hLeg(f.legF, f.ftdF, HBody, HBodyE, HShoe, HShoeE, HShort, HShortE)
        drawCircle(HShortE, H_R_HIP + 1.5f, f.pel)
        drawCircle(HShort, H_R_HIP + 0.7f, f.pel)
        if (mus == "glute_front") hDrawPatches(hMusclePatches(f, mus), mcol)
        hTorso(f, HBody, HBodyE)
        if (mus in TORSO_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        if (mus in LEG_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        hHead(f, HBody, HBodyE)
        listOf(f.armN.root, f.armF.root).forEach {
            drawCircle(HBodyE, H_R_DELT + 0.8f, it)
            drawCircle(HBody, H_R_DELT, it)
        }
        if (mus in SH_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
        hArm(f.armN, HBody, HBodyE)
        hArm(f.armF, HBody, HBodyE)
        if (mus in ARM_MUS) hDrawPatches(hMusclePatches(f, mus), mcol)
    }
}

// ---------- props (equipo fijo) ----------
internal fun DrawScope.hFloor(y: Float, x0: Float = 4f, x1: Float = 60f) {
    drawLine(HFloor, Offset(x0, y), Offset(x1, y), strokeWidth = 1.1f, cap = StrokeCap.Round)
}

private fun DrawScope.hLineE(a: Offset, b: Offset, w: Float, c: Color) {
    drawLine(c, a, b, strokeWidth = w, cap = StrokeCap.Round)
}

internal fun DrawScope.hBench(cx: Float, ty: Float, half: Float = 13f, deg: Float = 0f) {
    val r = Math.toRadians(deg.toDouble())
    val u = Offset(cos(r).toFloat(), sin(r).toFloat())
    val a = Offset(cx, ty) - u * half
    val b = Offset(cx, ty) + u * half
    hTaper(a, b, 4.6f, 4.6f, HGearE); hTaper(a, b, 3.4f, 3.4f, HGear)
    listOf(hLerp(a, b, 0.16f), hLerp(a, b, 0.84f)).forEach { p ->
        hLineE(p, Offset(p.x, p.y + 8f), 2.6f, HGearE)
        hLineE(p, Offset(p.x, p.y + 8f), 1.6f, HGear)
    }
}

internal fun DrawScope.hInclineBench(cx: Float, ySeat: Float, backDeg: Float = 42f) {
    val sa = Offset(cx - 1f, ySeat); val sb = Offset(cx + 6f, ySeat)
    hTaper(sa, sb, 4.4f, 4.4f, HGearE); hTaper(sa, sb, 3.2f, 3.2f, HGear)
    val u = hUp(-backDeg)
    val bb = sa + u * 15f
    hTaper(sa, bb, 4.4f, 4.4f, HGearE); hTaper(sa, bb, 3.2f, 3.2f, HGear)
    listOf(sa + Offset(1.5f, 0f), sb + Offset(-1f, 0f)).forEach { p ->
        hLineE(p, Offset(p.x, p.y + 9f), 2.4f, HGearE)
        hLineE(p, Offset(p.x, p.y + 9f), 1.5f, HGear)
    }
}

internal fun DrawScope.hTower(x: Float, yTop: Float, yBot: Float) {
    hLineE(Offset(x, yTop), Offset(x, yBot), 3.6f, HGearE)
    hLineE(Offset(x, yTop), Offset(x, yBot), 2.4f, HGear)
}

internal fun DrawScope.hPulley(c: Offset) {
    drawCircle(HGearE, 1.7f + 0.6f, c); drawCircle(HMov, 1.7f, c)
    drawCircle(HGearE, 0.55f, c)
}

internal fun DrawScope.hCable(pts: List<Offset>) {
    for (i in 0 until pts.size - 1)
        drawLine(HCable, pts[i], pts[i + 1], strokeWidth = 0.9f, cap = StrokeCap.Round)
}

internal fun DrawScope.hPullupBar(y: Float, x0: Float = 14f, x1: Float = 52f) {
    hLineE(Offset(x0, y), Offset(x0, y + 4f), 2.2f, HGearE)
    hLineE(Offset(x1, y), Offset(x1, y + 4f), 2.2f, HGearE)
    hLineE(Offset(x0 - 2f, y), Offset(x1 + 2f, y), 2.4f, HGearE)
    hLineE(Offset(x0 - 2f, y), Offset(x1 + 2f, y), 1.4f, HMov)
}

internal fun DrawScope.hFrame(x0: Float = 17.5f, x1: Float = 44.5f, yTop: Float = 7.2f, yBot: Float = 57f) {
    listOf(x0, x1).forEach { px ->
        hLineE(Offset(px, yTop + 0.8f), Offset(px, yBot), 2.8f, HGearE)
        hLineE(Offset(px, yTop + 0.8f), Offset(px, yBot), 1.8f, HGear)
    }
    hLineE(Offset(x0 - 2f, yTop), Offset(x1 + 2f, yTop), 2.6f, HGearE)
    hLineE(Offset(x0 - 2f, yTop), Offset(x1 + 2f, yTop), 1.6f, HGear)
}

internal fun DrawScope.hBox(x0: Float, y0: Float, x1: Float, y1: Float) {
    drawRoundRect(HGearE, Offset(x0 - 0.7f, y0 - 0.7f), Size(x1 - x0 + 1.4f, y1 - y0 + 1.4f), CornerRadius(1f, 1f))
    drawRoundRect(HGear, Offset(x0, y0), Size(x1 - x0, y1 - y0), CornerRadius(0.6f, 0.6f))
}

internal fun DrawScope.hRail(x: Float, y0: Float = 9f, y1: Float = 50f) {
    hLineE(Offset(x, y0), Offset(x, y1), 2.0f, HGearE)
    hLineE(Offset(x, y0), Offset(x, y1), 1.0f, HGear)
}

internal fun DrawScope.hBackPost(x: Float, y0: Float, y1: Float) {
    hLineE(Offset(x, y0), Offset(x, y1), 4.0f, HGearE)
    hLineE(Offset(x, y0), Offset(x, y1), 2.8f, HGear)
}

internal fun DrawScope.hSeat(cx: Float, y: Float, half: Float = 6f) {
    hTaper(Offset(cx - half, y), Offset(cx + half, y), 4.2f, 4.2f, HGearE)
    hTaper(Offset(cx - half, y), Offset(cx + half, y), 3.0f, 3.0f, HGear)
    hLineE(Offset(cx, y + 1.5f), Offset(cx, 56.5f), 2.2f, HGearE)
}

internal fun DrawScope.hCap2(a: Offset, b: Offset, w: Float, fill: Color, edge: Color, eg: Float = 1.2f) {
    hTaper(a, b, w + eg, w + eg, edge)
    hTaper(a, b, w, w, fill)
}

// ---------- carga móvil ----------
internal fun DrawScope.hBarEnd(c: Offset, r: Float = 3.1f) {
    drawCircle(HMovE, r + 0.8f, c); drawCircle(HMov, r, c)
    drawCircle(Color(0xFF49505C), r * 0.55f, c)
    drawCircle(HMovE, 1.05f, c)
}

internal fun DrawScope.hDbSide(c: Offset, deg: Float = 0f, mr: Float = 2.0f) {
    val r = Math.toRadians(deg.toDouble())
    val u = Offset(cos(r).toFloat(), sin(r).toFloat())
    val a = c - u * 2.6f
    val b = c + u * 2.6f
    drawLine(HMovE, a, b, strokeWidth = 1.3f, cap = StrokeCap.Round)
    listOf(a, b).forEach {
        drawCircle(HMovE, mr + 0.6f, it); drawCircle(HMov, mr, it)
    }
}

internal fun DrawScope.hBarFront(c: Offset, half: Float = 13f, w: Float = 1.5f) {
    drawLine(HMovE, Offset(c.x - half, c.y), Offset(c.x + half, c.y), strokeWidth = w + 1.2f, cap = StrokeCap.Round)
    drawLine(HMov, Offset(c.x - half, c.y), Offset(c.x + half, c.y), strokeWidth = w, cap = StrokeCap.Round)
}

internal fun DrawScope.hRope(wr: Offset) {
    listOf(-1.6f, 1.6f).forEach { dx ->
        val e = wr + Offset(dx, 2.6f)
        drawLine(HMovE, wr, e, strokeWidth = 1.1f, cap = StrokeCap.Round)
        drawCircle(HMovE, 0.9f + 0.5f, e); drawCircle(HMov, 0.9f, e)
    }
}

internal fun DrawScope.hHandle(wr: Offset, half: Float = 2.5f) {
    drawLine(HMovE, wr + Offset(-half, 0f), wr + Offset(half, 0f), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(HMov, wr + Offset(-half + 0.2f, 0f), wr + Offset(half - 0.2f, 0f), strokeWidth = 0.9f, cap = StrokeCap.Round)
}

internal fun DrawScope.hHandleV(wr: Offset, half: Float = 2.2f) {
    drawLine(HMovE, wr + Offset(0f, -half), wr + Offset(0f, half), strokeWidth = 1.6f, cap = StrokeCap.Round)
    drawLine(HMov, wr + Offset(0f, -half + 0.2f), wr + Offset(0f, half - 0.2f), strokeWidth = 1.0f, cap = StrokeCap.Round)
}

internal fun DrawScope.hRoller(p: Offset, alongDeg: Float) {
    val n = hRot90(hDir(alongDeg))
    val a = p - n * 2.6f
    val b = p + n * 2.6f
    hTaper(a, b, 3.0f, 3.0f, HMovE); hTaper(a, b, 2.1f, 2.1f, HMov)
}

internal fun DrawScope.hWheel(c: Offset) {
    drawCircle(HMovE, 3.0f + 0.8f, c); drawCircle(HMov, 3.0f, c)
    drawCircle(HGearE, 1.0f, c)
    drawLine(HMovE, c + Offset(-2.6f, 0f), c + Offset(2.6f, 0f), strokeWidth = 1.0f, cap = StrokeCap.Round)
}

internal fun DrawScope.hFists(f: HFig, near: Boolean = true, far: Boolean = false) {
    if (far) {
        val col = if (f.front_) HBody else HFar
        val ce = if (f.front_) HBodyE else HFarE
        drawCircle(ce, H_FIST + 0.8f, f.armF.eff)
        drawCircle(col, H_FIST, f.armF.eff)
    }
    if (near) {
        drawCircle(HBodyE, H_FIST + 0.8f, f.armN.eff)
        drawCircle(HBody, H_FIST, f.armN.eff)
    }
}

// ---------- flecha del recorrido ----------
private fun DrawScope.hArrowPath(pa: Offset, pb: Offset, curve: Float) {
    val n = hRot90(hNorm(pb - pa))
    val m = hLerp(pa, pb, 0.5f) + n * curve
    val pts = ArrayList<Offset>(11)
    for (i in 0..10) {
        val t = i / 10f
        pts += hLerp(hLerp(pa, m, t), hLerp(m, pb, t), t)
    }
    val c = HArrow.copy(alpha = 0.85f)
    for (i in 0 until pts.size - 1)
        drawLine(c, pts[i], pts[i + 1], strokeWidth = 1.1f, cap = StrokeCap.Round)
    val u = hNorm(pts[10] - pts[9])
    val n2 = hRot90(u)
    val tip = pts[10]
    val path = Path().apply {
        moveTo(tip.x + u.x * 2.1f, tip.y + u.y * 2.1f)
        lineTo(tip.x + n2.x * 1.3f - u.x * 0.4f, tip.y + n2.y * 1.3f - u.y * 0.4f)
        lineTo(tip.x - n2.x * 1.3f - u.x * 0.4f, tip.y - n2.y * 1.3f - u.y * 0.4f)
        close()
    }
    drawPath(path, c)
}

private fun hEff(f: HFig, name: String): Offset = when (name) {
    "wrN" -> f.armN.eff
    "akN" -> f.legN.eff
    "akF" -> f.legF.eff
    "head" -> f.headC
    else -> f.pel
}

// ---------- escena ----------
/**
 * Escena de un ejercicio: vista, músculo, dos poses clave, props fijos
 * (bg), carga móvil pegada al esqueleto (gear), flecha del recorrido y
 * sombra de contacto. `arc` marca efectores cuya distancia a la raíz debe
 * interpolar radialmente (brazos casi rectos que barren un arco).
 */
internal data class HScene(
    val front: Boolean, val mus: String,
    val a: HPose, val b: HPose,
    val bg: DrawScope.() -> Unit,
    val gear: DrawScope.(HFig, Float) -> Unit,
    val arrow: Pair<String, Float>? = null,
    val arc: List<String> = emptyList(),
    val shadow: FloatArray? = null
)

private fun hArcFix(sc: HScene, pose: HPose, t: Float): HPose {
    val fa = hSolve(sc.a, sc.front)
    val fb = hSolve(sc.b, sc.front)
    val f0 = hSolve(pose, sc.front)
    var out = pose
    sc.arc.forEach { eff ->
        val arm = eff.startsWith("wr")
        val near = eff.endsWith("N")
        val root = if (arm) (if (near) f0.armN.root else f0.armF.root)
        else (if (near) f0.legN.root else f0.legF.root)
        val la = if (arm) (if (near) fa.armN else fa.armF) else (if (near) fa.legN else fa.legF)
        val lb = if (arm) (if (near) fb.armN else fb.armF) else (if (near) fb.legN else fb.legF)
        val ra = (la.eff - la.root).getDistance()
        val rb = (lb.eff - lb.root).getDistance()
        val cur = when (eff) {
            "wrN" -> out.wrN; "wrF" -> out.wrF; "akN" -> out.akN; else -> out.akF
        } ?: return@forEach
        val np = root + hNorm(cur - root) * hLerp(ra, rb, t)
        out = when (eff) {
            "wrN" -> out.copy(wrN = np); "wrF" -> out.copy(wrF = np)
            "akN" -> out.copy(akN = np); else -> out.copy(akF = np)
        }
    }
    return out
}

/**
 * Dibuja un fotograma de la escena en el lienzo lógico 64×64.
 * `t` es la fase 0..1 de la repetición (el reloj ya trae el suavizado).
 * En la vista grande (`detail`) añade cuadrícula, la pose final en
 * fantasma y la flecha verde del recorrido.
 */
internal fun DrawScope.drawHevyFrame(
    sc: HScene, t: Float, group: String,
    detail: Boolean = false, gridColor: Color = Color.Unspecified
) {
    if (detail && gridColor != Color.Unspecified) {
        var g = 8f
        while (g < 64f) {
            drawLine(gridColor, Offset(g, 0f), Offset(g, 64f), strokeWidth = 0.5f)
            drawLine(gridColor, Offset(0f, g), Offset(64f, g), strokeWidth = 0.5f)
            g += 8f
        }
    }
    sc.bg(this)
    sc.shadow?.let { sd ->
        drawOval(HShadow, Offset(sd[0] - sd[2], sd[1] - sd[3]), Size(sd[2] * 2f, sd[3] * 2f))
    }
    var pose = hLerpPose(sc.a, sc.b, t)
    if (sc.arc.isNotEmpty()) pose = hArcFix(sc, pose, t)
    val fig = hSolve(pose, sc.front)
    val mcol = com.jotam.mispasos.data.ExerciseCatalog.groupColor(group)
    if (detail) {
        val fb = hSolve(sc.b, sc.front)
        drawContext.canvas.withSaveLayer(
            Rect(-12f, -12f, 76f, 76f),
            Paint().apply { alpha = 0.15f }
        ) {
            hDrawFig(fb, sc.mus, mcol)
        }
    }
    hDrawFig(fig, sc.mus, mcol)
    sc.gear(this, fig, t)
    if (detail && sc.arrow != null) {
        val fa = hSolve(sc.a, sc.front)
        val fb = hSolve(sc.b, sc.front)
        val pa = hEff(fa, sc.arrow.first)
        val pb = hEff(fb, sc.arrow.first)
        if ((pb - pa).getDistance() > 2.2f) hArrowPath(pa, pb, sc.arrow.second)
    }
}

/**
 * Encuadre de la zona que trabaja: caja de los parches de músculo en las
 * dos poses. Devuelve (escala, centro) o null si acercarse no aporta.
 */
internal fun hevyFocusBox(sc: HScene): Pair<Float, Offset>? {
    var x0 = Float.MAX_VALUE; var y0 = Float.MAX_VALUE
    var x1 = -Float.MAX_VALUE; var y1 = -Float.MAX_VALUE
    var found = false
    listOf(sc.a, sc.b).forEach { pose ->
        val f = hSolve(pose, sc.front)
        hMusclePatches(f, sc.mus).forEach { p ->
            val w = maxOf(p.w0, p.w1) / (if (p.cap) 2f else 1f)
            listOf(p.p0, p.p1).forEach { q ->
                x0 = minOf(x0, q.x - w); y0 = minOf(y0, q.y - w)
                x1 = maxOf(x1, q.x + w); y1 = maxOf(y1, q.y + w)
                found = true
            }
        }
    }
    if (!found) return null
    val m = 7f
    val s = minOf(64f / (x1 - x0 + 2 * m), 64f / (y1 - y0 + 2 * m)).coerceAtMost(2.2f)
    if (s < 1.25f) return null
    return s to Offset((x0 + x1) / 2f, (y0 + y1) / 2f)
}

// helpers de pose usados por varias escenas
private fun hBackBarWr(px: Float, py: Float, to: Float): Offset {
    val sh = Offset(px, py) + hUp(to) * H_TORSO
    val nb = sh + hUp(to) * H_NECK
    val fr = hRot90(hUp(to))
    return nb - fr * 1.6f + Offset(0f, 0.6f)
}

private fun hFrontBarWr(px: Float, py: Float, to: Float): Offset {
    val sh = Offset(px, py) + hUp(to) * H_TORSO
    val nb = sh + hUp(to) * H_NECK
    val fr = hRot90(hUp(to))
    return nb + fr * 1.9f + Offset(0f, 0.7f)
}

// ============================ ESCENAS: PECHO ============================
private fun hscBench(): HScene {
    val ben = 41.5f
    return HScene(false, "chest",
        HPose(px = 31f, py = 38f, to = -90f, hd = 4f,
            wrN = Offset(19.5f, 33.6f), ebN = 35f, wrF = Offset(19.5f, 33.6f), ebF = 35f,
            akN = Offset(40.5f, 53.2f), kbN = 120f, ftN = 62f,
            akF = Offset(43f, 52.8f), kbF = 120f, ftF = 62f),
        HPose(px = 31f, py = 38f, to = -90f, hd = 4f,
            wrN = Offset(15.5f, 21.8f), ebN = 35f, wrF = Offset(15.5f, 21.8f), ebF = 35f,
            akN = Offset(40.5f, 53.2f), kbN = 120f, ftN = 62f,
            akF = Offset(43f, 52.8f), kbF = 120f, ftF = 62f),
        bg = { hFloor(57f); hBench(24f, ben, 15f) },
        gear = { f, _ -> hBarEnd(f.armN.eff, 3.1f); hFists(f) },
        arrow = "wrN" to 0f, shadow = floatArrayOf(28f, 57f, 17f, 1.7f))
}

private fun hscIncline(): HScene = HScene(false, "chest",
    HPose(px = 30.5f, py = 43f, to = -36f, hd = 14f,
        wrN = Offset(23f, 27.5f), ebN = 35f, wrF = Offset(23f, 27.5f), ebF = 35f,
        akN = Offset(39f, 53.6f), ftN = 0f, akF = Offset(42f, 53.2f), ftF = 0f),
    HPose(px = 30.5f, py = 43f, to = -36f, hd = 14f,
        wrN = Offset(21.3f, 13.5f), ebN = 35f, wrF = Offset(21.3f, 13.5f), ebF = 35f,
        akN = Offset(39f, 53.6f), ftN = 0f, akF = Offset(42f, 53.2f), ftF = 0f),
    bg = { hFloor(57f); hInclineBench(31f, 44f, 38f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.1f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(31f, 57f, 13f, 1.6f))

private fun hscDbpress(): HScene = HScene(false, "chest",
    HPose(px = 31f, py = 38f, to = -90f, hd = 4f,
        wrN = Offset(20.5f, 36f), ebN = 35f, wrF = Offset(19.3f, 37f), ebF = 35f,
        akN = Offset(40.5f, 53.2f), kbN = 120f, ftN = 62f,
        akF = Offset(43f, 52.8f), kbF = 120f, ftF = 62f),
    HPose(px = 31f, py = 38f, to = -90f, hd = 4f,
        wrN = Offset(15.8f, 22.3f), ebN = 35f, wrF = Offset(14.5f, 23.3f), ebF = 35f,
        akN = Offset(40.5f, 53.2f), kbN = 120f, ftN = 62f,
        akF = Offset(43f, 52.8f), kbF = 120f, ftF = 62f),
    bg = { hFloor(57f); hBench(24f, 41.5f, 15f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2.2f); hBarEnd(f.armN.eff, 2.2f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(28f, 57f, 17f, 1.7f))

private fun hscMachinepress(): HScene = HScene(false, "chest",
    HPose(px = 24.5f, py = 42f, to = -8f,
        wrN = Offset(28.5f, 27.8f), ebN = 25f, wrF = Offset(27.8f, 28.5f), ebF = 25f,
        akN = Offset(35.5f, 53.6f), ftN = 0f, akF = Offset(33f, 53.4f), ftF = 0f),
    HPose(px = 24.5f, py = 42f, to = -8f,
        wrN = Offset(38.5f, 26.8f), ebN = 25f, wrF = Offset(37.8f, 27.5f), ebF = 25f,
        akN = Offset(35.5f, 53.6f), ftN = 0f, akF = Offset(33f, 53.4f), ftF = 0f),
    bg = {
        hFloor(57f)
        hCap2(Offset(21f, 25f), Offset(19.6f, 43f), 4f, HGear, HGearE)
        hCap2(Offset(19f, 45.5f), Offset(29f, 45.5f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(24f, 47f), Offset(24f, 56.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    },
    gear = { f, _ ->
        val wn = f.armN.eff
        drawLine(HGearE, wn + Offset(2f, 6f), wn + Offset(0.6f, 1.6f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        hHandleV(wn)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(26f, 57f, 12f, 1.5f))

private fun hscPecdeck(): HScene = HScene(true, "chest",
    HPose(px = 32f, py = 40f, to = 0f, shN = 85f, faN = 168f, shF = 85f, faF = 168f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    HPose(px = 32f, py = 40f, to = 0f, shN = 15f, faN = 178f, shF = 15f, faF = 178f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    bg = { hFloor(57f); hBackPost(32f, 21f, 43f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        listOf(f.armN, f.armF).forEach { limb ->
            hCap2(hLerp(limb.mid, limb.eff, 0.1f), hLerp(limb.mid, limb.eff, 0.95f), 2.2f, HMov, HMovE)
        }
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscCablefly(): HScene = HScene(true, "chest",
    HPose(px = 32f, py = 34f, to = 0f, shN = 88f, faN = 112f, shF = 88f, faF = 112f,
        hpN = 7f, snN = 7f, hpF = 7f, snF = 7f),
    HPose(px = 32f, py = 34f, to = 0f, shN = 22f, faN = 48f, shF = 22f, faF = 48f,
        hpN = 7f, snN = 7f, hpF = 7f, snF = 7f),
    bg = { hFloor(57f); hTower(7f, 14f, 57f); hTower(57f, 14f, 57f); hPulley(Offset(8.2f, 20f)); hPulley(Offset(55.8f, 20f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(55.8f, 20f), f.armN.eff))
        hCable(listOf(Offset(8.2f, 20f), f.armF.eff))
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscDips(): HScene = HScene(false, "chest",
    HPose(px = 26.5f, py = 30f, to = 10f, hd = 6f,
        wrN = Offset(30.5f, 29.5f), ebN = -90f, wrF = Offset(29f, 29.8f), ebF = -90f,
        hpN = -14f, snN = -88f, ftN = 115f, hpF = -16f, snF = -92f, ftF = 118f),
    HPose(px = 24.5f, py = 36.5f, to = 24f, hd = 2f,
        wrN = Offset(30.5f, 29.5f), ebN = -90f, wrF = Offset(29f, 29.8f), ebF = -90f,
        hpN = -14f, snN = -88f, ftN = 115f, hpF = -16f, snF = -92f, ftF = 118f),
    bg = {
        hFloor(57f)
        drawLine(HGearE, Offset(24f, 30f), Offset(38f, 30f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGear, Offset(24f, 30f), Offset(38f, 30f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        listOf(26f, 36f).forEach { px ->
            drawLine(HGearE, Offset(px, 30.6f), Offset(px, 56.8f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(HGear, Offset(px, 30.6f), Offset(px, 56.8f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        }
    },
    gear = { f, _ -> hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(29f, 57f, 11f, 1.4f))

private fun hscPushup(): HScene = HScene(false, "chest",
    HPose(px = 37f, py = 40.5f, to = -83.5f, hd = -14f,
        wrN = Offset(19.5f, 54.6f), ebN = 120f, wrF = Offset(18.3f, 54.3f), ebF = 120f,
        akN = Offset(53f, 52.5f), kbN = 180f, ftN = 62f, akF = Offset(54f, 52.2f), kbF = 180f, ftF = 62f),
    HPose(px = 36.5f, py = 48.8f, to = -86f, hd = -14f,
        wrN = Offset(19.5f, 54.6f), ebN = 120f, wrF = Offset(18.3f, 54.3f), ebF = 120f,
        akN = Offset(52f, 54f), kbN = 180f, ftN = 78f, akF = Offset(53f, 53.7f), kbF = 180f, ftF = 78f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "hip" to 0f, shadow = floatArrayOf(35f, 57f, 19f, 1.6f))

private fun hscSmithbench(): HScene {
    val base = hscBench()
    return base.copy(
        a = base.a.copy(wrN = Offset(17f, 33.6f), wrF = Offset(17f, 33.6f)),
        b = base.b.copy(wrN = Offset(17f, 21.8f), wrF = Offset(17f, 21.8f)),
        bg = { hFloor(57f); hRail(17f, 10f, 47f); hBench(24f, 41.5f, 15f) })
}

private fun hscInclinedb(): HScene {
    val base = hscIncline()
    return base.copy(
        a = base.a.copy(wrN = Offset(24f, 29f), wrF = Offset(22.8f, 30f)),
        b = base.b.copy(wrN = Offset(22f, 14.2f), wrF = Offset(20.8f, 15.2f)),
        gear = { f, _ -> hBarEnd(f.armF.eff, 2.2f); hBarEnd(f.armN.eff, 2.2f); hFists(f) })
}

private fun hscDbfly(): HScene = HScene(true, "chest",
    HPose(px = 32f, py = 40f, to = 0f, shN = 88f, faN = 92f, shF = 88f, faF = 92f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    HPose(px = 32f, py = 40f, to = 0f, shN = 168f, faN = 173f, shF = 168f, faF = 173f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    bg = { hFloor(57f); hBackPost(32f, 21f, 43f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        hDbSide(f.armN.eff, 0f, 1.7f); hDbSide(f.armF.eff, 0f, 1.7f)
        hFists(f, far = true)
    },
    arrow = "wrN" to -5f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscCrossover(): HScene = HScene(true, "chest",
    HPose(px = 32f, py = 35f, to = 0f, shN = 115f, faN = 120f, shF = 115f, faF = 120f,
        hpN = 8f, snN = 8f, hpF = 8f, snF = 8f),
    HPose(px = 32f, py = 35f, to = 0f, shN = 14f, faN = 20f, shF = 14f, faF = 20f,
        hpN = 8f, snN = 8f, hpF = 8f, snF = 8f),
    bg = { hFloor(57f); hTower(7f, 10f, 57f); hTower(57f, 10f, 57f); hPulley(Offset(8.2f, 13f)); hPulley(Offset(55.8f, 13f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(55.8f, 13f), f.armN.eff))
        hCable(listOf(Offset(8.2f, 13f), f.armF.eff))
        hFists(f, far = true)
    },
    arrow = "wrN" to -6f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscPullover(): HScene = HScene(false, "chest",
    HPose(px = 36f, py = 38f, to = -90f, hd = 4f,
        wrN = Offset(19.8f, 22.3f), ebN = 180f, wrF = Offset(19.3f, 22.9f), ebF = 180f,
        akN = Offset(45f, 53.4f), kbN = 120f, ftN = 62f, akF = Offset(47.5f, 53f), kbF = 120f, ftF = 62f),
    HPose(px = 36f, py = 38f, to = -90f, hd = 4f,
        wrN = Offset(4.8f, 31f), ebN = 180f, wrF = Offset(4.3f, 31.6f), ebF = 180f,
        akN = Offset(45f, 53.4f), kbN = 120f, ftN = 62f, akF = Offset(47.5f, 53f), kbF = 120f, ftF = 62f),
    bg = { hFloor(57f); hBench(30f, 41.5f, 13f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.4f); hFists(f) },
    arrow = "wrN" to 4f, arc = listOf("wrN", "wrF"), shadow = floatArrayOf(33f, 57f, 15f, 1.6f))

private fun hscDeclinebench(): HScene = HScene(false, "chest",
    HPose(px = 33f, py = 36.5f, to = -102f, hd = 8f,
        wrN = Offset(21f, 30.5f), ebN = 35f, wrF = Offset(20.2f, 31.2f), ebF = 35f,
        akN = Offset(44f, 46f), kbN = 120f, ftN = 30f, akF = Offset(46f, 45.5f), kbF = 120f, ftF = 30f),
    HPose(px = 33f, py = 36.5f, to = -102f, hd = 8f,
        wrN = Offset(17.5f, 19f), ebN = 35f, wrF = Offset(16.7f, 19.7f), ebF = 35f,
        akN = Offset(44f, 46f), kbN = 120f, ftN = 30f, akF = Offset(46f, 45.5f), kbF = 120f, ftF = 30f),
    bg = {
        hFloor(57f)
        hCap2(Offset(14f, 43.5f), Offset(44f, 38.5f), 3.4f, HGear, HGearE)
        drawLine(HGearE, Offset(20f, 56.8f), Offset(20f, 43.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(40f, 56.8f), Offset(40f, 40f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        hCap2(Offset(45.5f, 48.5f), Offset(48.5f, 48.5f), 2.6f, HMov, HMovE)
    },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.1f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 16f, 1.6f))

private fun hscDeclinedb(): HScene {
    val base = hscDeclinebench()
    return base.copy(
        a = base.a.copy(wrN = Offset(21.5f, 32f), wrF = Offset(20.3f, 33f)),
        b = base.b.copy(wrN = Offset(17f, 20.5f), wrF = Offset(15.8f, 21.5f)),
        gear = { f, _ -> hBarEnd(f.armF.eff, 2.2f); hBarEnd(f.armN.eff, 2.2f); hFists(f) })
}



private fun hscInclinemachine(): HScene {
    val base = hscIncline()
    return base.copy(
        a = base.a.copy(wrN = Offset(23.5f, 27.5f), wrF = Offset(22.8f, 28.2f)),
        b = base.b.copy(wrN = Offset(28.5f, 17f), wrF = Offset(27.8f, 17.7f)),
        gear = { f, _ ->
            val wn = f.armN.eff
            drawLine(HGearE, wn + Offset(3.5f, 5.5f), wn + Offset(0.8f, 1.4f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            hHandleV(wn)
            hFists(f)
        })
}

private fun hscLowcablefly(): HScene = HScene(true, "chest",
    HPose(px = 32f, py = 35f, to = 0f, shN = 55f, faN = 35f, shF = 55f, faF = 35f,
        hpN = 8f, snN = 8f, hpF = 8f, snF = 8f),
    HPose(px = 32f, py = 35f, to = 0f, shN = 150f, faN = 160f, shF = 150f, faF = 160f,
        hpN = 8f, snN = 8f, hpF = 8f, snF = 8f),
    bg = { hFloor(57f); hTower(7f, 14f, 57f); hTower(57f, 14f, 57f); hPulley(Offset(8.2f, 50f)); hPulley(Offset(55.8f, 50f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(55.8f, 50f), f.armN.eff))
        hCable(listOf(Offset(8.2f, 50f), f.armF.eff))
        hFists(f, far = true)
    },
    arrow = "wrN" to -5f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

// ============================ ESCENAS: ESPALDA ============================
private fun hscPullup(): HScene = HScene(true, "lats",
    HPose(px = 32f, py = 38.5f, to = 3f, hd = -8f,
        wrN = Offset(38.5f, 10.5f), ebN = 90f, wrF = Offset(25.5f, 10.5f), ebF = -90f,
        hpN = 8f, snN = -18f, ftN = 35f, hpF = 8f, snF = -18f, ftF = 35f),
    HPose(px = 32f, py = 29.5f, to = 6f, hd = -14f,
        wrN = Offset(38.5f, 10.5f), ebN = 90f, wrF = Offset(25.5f, 10.5f), ebF = -90f,
        hpN = 14f, snN = -34f, ftN = 40f, hpF = 14f, snF = -34f, ftF = 40f),
    bg = { hPullupBar(10.5f) },
    gear = { f, _ -> hFists(f, far = true) },
    arrow = "hip" to 0f, shadow = floatArrayOf(32f, 57f, 10f, 1.4f))

private fun hscAssistpullup(): HScene = HScene(true, "lats",
    HPose(px = 32f, py = 37f, to = 3f, hd = -6f,
        wrN = Offset(38.5f, 7.4f), ebN = 90f, wrF = Offset(25.5f, 7.4f), ebF = -90f,
        hpN = 10f, snN = -55f, ftN = 40f, hpF = 10f, snF = -55f, ftF = 40f),
    HPose(px = 32f, py = 28.5f, to = 5f, hd = -10f,
        wrN = Offset(38.5f, 7.4f), ebN = 90f, wrF = Offset(25.5f, 7.4f), ebF = -90f,
        hpN = 12f, snN = -58f, ftN = 42f, hpF = 12f, snF = -58f, ftF = 42f),
    bg = { hFloor(57f); hFrame() },
    gear = { f, _ ->
        val ky = (f.legN.mid.y + f.legF.mid.y) / 2f + 2.2f
        hCap2(Offset(25.5f, ky), Offset(38.5f, ky), 2.4f, HMov, HMovE)
        hFists(f, far = true)
    },
    arrow = "hip" to 0f, shadow = floatArrayOf(32f, 57f, 10f, 1.4f))

private fun hscBbrow(): HScene = HScene(false, "lats",
    HPose(px = 25.5f, py = 39.5f, to = 47f, hd = -20f,
        akN = Offset(29f, 53.6f), ftN = 0f, akF = Offset(31f, 53.2f), ftF = 0f,
        wrN = Offset(39f, 44f), ebN = -140f, wrF = Offset(38.4f, 44.4f), ebF = -140f),
    HPose(px = 25.5f, py = 39.5f, to = 47f, hd = -20f,
        akN = Offset(29f, 53.6f), ftN = 0f, akF = Offset(31f, 53.2f), ftF = 0f,
        wrN = Offset(33.8f, 36.8f), ebN = -140f, wrF = Offset(33.2f, 37.2f), ebF = -140f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.6f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(29f, 57f, 12f, 1.5f))

private fun hscTbarrow(): HScene = HScene(false, "lats",
    HPose(px = 24.5f, py = 39f, to = 50f, hd = -20f,
        akN = Offset(28.5f, 53.6f), ftN = 0f, akF = Offset(30.5f, 53.2f), ftF = 0f,
        wrN = Offset(38.5f, 45f), ebN = -140f, wrF = Offset(37.9f, 45.4f), ebF = -140f),
    HPose(px = 24.5f, py = 39f, to = 50f, hd = -20f,
        akN = Offset(28.5f, 53.6f), ftN = 0f, akF = Offset(30.5f, 53.2f), ftF = 0f,
        wrN = Offset(34f, 38f), ebN = -140f, wrF = Offset(33.4f, 38.4f), ebF = -140f),
    bg = { hFloor(57f); drawCircle(HGearE, 1.9f, Offset(49f, 56.2f)); drawCircle(HGear, 1.4f, Offset(49f, 56.2f)) },
    gear = { f, _ ->
        val wn = f.armN.eff
        drawLine(HGearE, wn, Offset(49f, 56.2f), strokeWidth = 1.7f, cap = StrokeCap.Round)
        val d0 = hLerp(wn, Offset(49f, 56.2f), 0.22f)
        drawCircle(HMovE, 3.3f, d0); drawCircle(HMov, 2.7f, d0); drawCircle(HMovE, 1f, d0)
        hHandle(wn)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(28f, 57f, 12f, 1.5f))

private fun hscLatpulldown(): HScene = HScene(true, "lats",
    HPose(px = 31f, py = 41f, to = -6f, hd = -6f,
        wrN = Offset(40.5f, 13.5f), ebN = 90f, wrF = Offset(21.5f, 13.5f), ebF = -90f,
        akN = Offset(38.5f, 53.5f), kbN = 90f, ftN = 0f, akF = Offset(24.5f, 53.5f), kbF = -90f, ftF = 180f),
    HPose(px = 31f, py = 41f, to = -9f, hd = -2f,
        wrN = Offset(42f, 27.5f), ebN = 90f, wrF = Offset(20f, 27.5f), ebF = -90f,
        akN = Offset(38.5f, 53.5f), kbN = 90f, ftN = 0f, akF = Offset(24.5f, 53.5f), kbF = -90f, ftF = 180f),
    bg = {
        hFloor(57f); hFrame()
        hCap2(Offset(25f, 46.4f), Offset(37f, 46.4f), 3f, HGear, HGearE)
        hCap2(Offset(33f, 44.2f), Offset(38.5f, 44.2f), 2.5f, HGear, HGearE)
        hPulley(Offset(31f, 8.2f))
    },
    gear = { f, _ ->
        val wn = f.armN.eff; val wf = f.armF.eff
        val mid = hLerp(wn, wf, 0.5f)
        hCable(listOf(Offset(31f, 8.2f), mid + Offset(0f, -0.6f)))
        drawLine(HMovE, wf + Offset(-3.2f, 0f), wn + Offset(3.2f, 0f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawLine(HMov, wf + Offset(-3.2f, 0f), wn + Offset(3.2f, 0f), strokeWidth = 1.2f, cap = StrokeCap.Round)
        hFists(f, far = true)
    },
    arrow = "wrN" to 2f, shadow = floatArrayOf(31f, 57f, 11f, 1.4f))

private fun hscCablerow(): HScene = HScene(false, "back",
    HPose(px = 27f, py = 42.5f, to = 16f, hd = -4f,
        akN = Offset(44f, 47.5f), kbN = 170f, ftN = -20f, akF = Offset(45f, 48.5f), kbF = 170f, ftF = -20f,
        wrN = Offset(41.5f, 39.5f), ebN = -140f, wrF = Offset(40.9f, 40f), ebF = -140f),
    HPose(px = 27f, py = 42.5f, to = -8f, hd = -2f,
        akN = Offset(44f, 47.5f), kbN = 170f, ftN = -20f, akF = Offset(45f, 48.5f), kbF = 170f, ftF = -20f,
        wrN = Offset(31f, 37f), ebN = -140f, wrF = Offset(30.4f, 37.5f), ebF = -140f),
    bg = {
        hFloor(57f)
        hCap2(Offset(21f, 45.8f), Offset(33f, 45.8f), 2.6f, HGear, HGearE)
        hTower(51.5f, 30f, 57f)
        hCap2(Offset(46.2f, 44.5f), Offset(47.4f, 50.5f), 2f, HGear, HGearE)
        hPulley(Offset(49.8f, 40.5f))
    },
    gear = { f, _ ->
        hCable(listOf(Offset(49.8f, 40.5f), f.armN.eff))
        hHandle(f.armN.eff, 1.9f)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 13f, 1.5f))

private fun hscMachinerow(): HScene = HScene(false, "back",
    HPose(px = 25f, py = 40f, to = 4f,
        akN = Offset(36f, 53.5f), ftN = 0f, akF = Offset(34f, 53.2f), ftF = 0f,
        wrN = Offset(41f, 30.5f), ebN = -130f, wrF = Offset(40.4f, 31.1f), ebF = -130f),
    HPose(px = 25f, py = 40f, to = 4f,
        akN = Offset(36f, 53.5f), ftN = 0f, akF = Offset(34f, 53.2f), ftF = 0f,
        wrN = Offset(31.5f, 30f), ebN = -130f, wrF = Offset(30.9f, 30.6f), ebF = -130f),
    bg = {
        hFloor(57f)
        hCap2(Offset(20f, 43.5f), Offset(30f, 43.5f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 45f), Offset(25f, 56.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        hCap2(Offset(31.8f, 24.5f), Offset(30.8f, 36.5f), 2.6f, HGear, HGearE)
    },
    gear = { f, _ ->
        val wn = f.armN.eff
        drawLine(HGearE, wn + Offset(1.2f, 5.5f), wn + Offset(0.3f, 1.4f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        hHandleV(wn)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(27f, 57f, 12f, 1.5f))

private fun hscDbrow(): HScene = HScene(false, "lats",
    HPose(px = 41f, py = 33f, to = -80f, hd = -6f,
        wrF = Offset(24.6f, 40.6f), ebF = -90f,
        wrN = Offset(27f, 45.5f), ebN = -170f,
        akN = Offset(35f, 53.6f), ftN = 0f,
        akF = Offset(51.5f, 40.3f), kbF = 0f, ftF = 170f),
    HPose(px = 41f, py = 33f, to = -80f, hd = -6f,
        wrF = Offset(24.6f, 40.6f), ebF = -90f,
        wrN = Offset(26.5f, 36f), ebN = -170f,
        akN = Offset(35f, 53.6f), ftN = 0f,
        akF = Offset(51.5f, 40.3f), kbF = 0f, ftF = 170f),
    bg = { hFloor(57f); hBench(36f, 41f, 13f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.2f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(36f, 57f, 15f, 1.6f))

private fun hscDeadlift(): HScene = HScene(false, "back",
    HPose(px = 22.5f, py = 45.5f, to = 52f, hd = -24f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.3f), ftF = 0f,
        wrN = Offset(33.5f, 50.5f), ebN = -20f, wrF = Offset(33.5f, 50.5f), ebF = -20f),
    HPose(px = 29.5f, py = 33.8f, to = 4f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.3f), ftF = 0f,
        wrN = Offset(32f, 33.5f), ebN = -20f, wrF = Offset(32f, 33.5f), ebF = -20f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 4.4f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 13f, 1.6f))

private fun hscBackext(): HScene = HScene(false, "lowback",
    HPose(px = 28.5f, py = 38.5f, to = 112f, hd = -30f,
        akN = Offset(16.5f, 49.5f), kbN = 45f, ftN = 100f, akF = Offset(17.5f, 50.2f), kbF = 45f, ftF = 100f,
        wrN = Offset(41.5f, 45f), ebN = 90f, wrF = Offset(41f, 45.5f), ebF = 90f),
    HPose(px = 28.5f, py = 38.5f, to = 48f, hd = -16f,
        akN = Offset(16.5f, 49.5f), kbN = 45f, ftN = 100f, akF = Offset(17.5f, 50.2f), kbF = 45f, ftF = 100f,
        wrN = Offset(39.5f, 29.5f), ebN = 90f, wrF = Offset(39f, 30f), ebF = 90f),
    bg = {
        hFloor(57f)
        hCap2(Offset(14f, 52f), Offset(27f, 41.5f), 3.8f, HGear, HGearE)
        hCap2(Offset(25.5f, 39.2f), Offset(28.8f, 41.8f), 2.4f, HGear, HGearE)
        drawLine(HGearE, Offset(19f, 56.8f), Offset(20.5f, 48f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { _, _ -> },
    arrow = "head" to -7f, shadow = floatArrayOf(24f, 57f, 14f, 1.6f))

private fun hscChinup(): HScene = HScene(true, "lats",
    HPose(px = 32f, py = 39f, to = 3f, hd = -8f,
        wrN = Offset(36f, 10.5f), ebN = 55f, wrF = Offset(28f, 10.5f), ebF = -55f,
        hpN = 8f, snN = -18f, ftN = 35f, hpF = 8f, snF = -18f, ftF = 35f),
    HPose(px = 32f, py = 29.5f, to = 6f, hd = -14f,
        wrN = Offset(36f, 10.5f), ebN = 55f, wrF = Offset(28f, 10.5f), ebF = -55f,
        hpN = 14f, snN = -34f, ftN = 40f, hpF = 14f, snF = -34f, ftF = 40f),
    bg = { hPullupBar(10.5f) },
    gear = { f, _ -> hFists(f, far = true) },
    arrow = "hip" to 0f, shadow = floatArrayOf(32f, 57f, 10f, 1.4f))

private fun hscStraightarm(): HScene = HScene(false, "lats",
    HPose(px = 26f, py = 35.5f, to = 14f, hd = 4f,
        akN = Offset(28f, 53.6f), ftN = 0f, akF = Offset(26f, 53.2f), ftF = 0f,
        wrN = Offset(45.5f, 14.5f), ebN = 90f, wrF = Offset(44.9f, 14.9f), ebF = 90f),
    HPose(px = 26f, py = 35.5f, to = 14f, hd = 4f,
        akN = Offset(28f, 53.6f), ftN = 0f, akF = Offset(26f, 53.2f), ftF = 0f,
        wrN = Offset(33.5f, 35.5f), ebN = 90f, wrF = Offset(32.9f, 35.9f), ebF = 90f),
    bg = { hFloor(57f); hTower(52f, 8f, 57f); hPulley(Offset(50.5f, 11f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(50.5f, 11f), f.armN.eff))
        hHandle(f.armN.eff)
        hFists(f)
    },
    arrow = "wrN" to -5f, arc = listOf("wrN", "wrF"), shadow = floatArrayOf(28f, 57f, 11f, 1.5f))

private fun hscChestrow(): HScene = HScene(false, "back",
    HPose(px = 21.5f, py = 43f, to = 52f, hd = -15f,
        akN = Offset(14f, 53.6f), ftN = 0f, akF = Offset(16f, 53.2f), ftF = 0f,
        wrN = Offset(36.5f, 48.5f), ebN = -150f, wrF = Offset(35.9f, 49f), ebF = -150f),
    HPose(px = 21.5f, py = 43f, to = 52f, hd = -15f,
        akN = Offset(14f, 53.6f), ftN = 0f, akF = Offset(16f, 53.2f), ftF = 0f,
        wrN = Offset(33.5f, 39f), ebN = -150f, wrF = Offset(32.9f, 39.5f), ebF = -150f),
    bg = {
        hFloor(57f)
        hCap2(Offset(18f, 46f), Offset(31f, 33.5f), 3.8f, HGear, HGearE)
        drawLine(HGearE, Offset(21f, 56.8f), Offset(22.5f, 47.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(28f, 56.8f), Offset(28.5f, 39f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.2f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(24f, 57f, 14f, 1.6f))

private fun hscClosegrippulldown(): HScene = HScene(true, "lats",
    HPose(px = 31f, py = 41f, to = -6f, hd = -6f,
        wrN = Offset(33.8f, 15f), ebN = 45f, wrF = Offset(29.2f, 15f), ebF = -45f,
        akN = Offset(38.5f, 53.5f), kbN = 90f, ftN = 0f, akF = Offset(24.5f, 53.5f), kbF = -90f, ftF = 180f),
    HPose(px = 31f, py = 41f, to = -9f, hd = -2f,
        wrN = Offset(34.5f, 28.5f), ebN = 45f, wrF = Offset(28.5f, 28.5f), ebF = -45f,
        akN = Offset(38.5f, 53.5f), kbN = 90f, ftN = 0f, akF = Offset(24.5f, 53.5f), kbF = -90f, ftF = 180f),
    bg = {
        hFloor(57f); hFrame()
        hCap2(Offset(25f, 46.4f), Offset(37f, 46.4f), 3f, HGear, HGearE)
        hCap2(Offset(33f, 44.2f), Offset(38.5f, 44.2f), 2.5f, HGear, HGearE)
        hPulley(Offset(31f, 8.2f))
    },
    gear = { f, _ ->
        val wn = f.armN.eff; val wf = f.armF.eff
        val mid = hLerp(wn, wf, 0.5f)
        hCable(listOf(Offset(31f, 8.2f), mid + Offset(0f, -0.8f)))
        drawLine(HMovE, mid + Offset(0f, -0.8f), wf + Offset(0f, -0.2f), strokeWidth = 1.3f, cap = StrokeCap.Round)
        drawLine(HMovE, mid + Offset(0f, -0.8f), wn + Offset(0f, -0.2f), strokeWidth = 1.3f, cap = StrokeCap.Round)
        hFists(f, far = true)
    },
    arrow = "wrN" to 2f, shadow = floatArrayOf(31f, 57f, 11f, 1.4f))

private fun hscInvrow(): HScene = HScene(false, "lats",
    HPose(px = 32.2f, py = 52.5f, to = -58f, hd = 52f,
        wrN = Offset(15.5f, 33.4f), ebN = -140f, wrF = Offset(14.3f, 33.6f), ebF = -140f,
        akN = Offset(47f, 55.4f), ftN = -35f, akF = Offset(48.5f, 55.1f), ftF = -35f),
    HPose(px = 30.5f, py = 46.5f, to = -62f, hd = 56f,
        wrN = Offset(15.5f, 33.4f), ebN = -140f, wrF = Offset(14.3f, 33.6f), ebF = -140f,
        akN = Offset(47f, 55.4f), ftN = -35f, akF = Offset(48.5f, 55.1f), ftF = -35f),
    bg = {
        hFloor(57f)
        listOf(10.5f, 21f).forEach { px ->
            drawLine(HGearE, Offset(px, 33.5f), Offset(px, 56.8f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(HGear, Offset(px, 33.5f), Offset(px, 56.8f), strokeWidth = 1.5f, cap = StrokeCap.Round)
        }
        drawLine(HGearE, Offset(8f, 33f), Offset(23.5f, 33f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(HMov, Offset(8f, 33f), Offset(23.5f, 33f), strokeWidth = 1.2f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hFists(f, far = true) },
    arrow = "hip" to 0f, shadow = floatArrayOf(33f, 57f, 16f, 1.5f))

private fun hscRackpull(): HScene = HScene(false, "back",
    HPose(px = 24.5f, py = 42f, to = 42f, hd = -18f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        wrN = Offset(33.5f, 45.5f), ebN = -20f, wrF = Offset(33.5f, 45.5f), ebF = -20f),
    HPose(px = 29.5f, py = 33.8f, to = 4f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        wrN = Offset(32f, 33.5f), ebN = -20f, wrF = Offset(32f, 33.5f), ebF = -20f),
    bg = {
        hFloor(57f)
        drawLine(HGearE, Offset(41f, 56.8f), Offset(41f, 46.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(HGear, Offset(41f, 56.8f), Offset(41f, 46.5f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        hCap2(Offset(39.5f, 47.5f), Offset(42.5f, 47.5f), 1.2f, HGear, HGearE, 0.8f)
    },
    gear = { f, _ -> hBarEnd(f.armN.eff, 4.4f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 13f, 1.6f))

private fun hscPendlayrow(): HScene = HScene(false, "lats",
    HPose(px = 23.5f, py = 38.5f, to = 68f, hd = -26f,
        akN = Offset(28f, 53.6f), ftN = 0f, akF = Offset(30f, 53.2f), ftF = 0f,
        wrN = Offset(37.5f, 50.5f), ebN = -140f, wrF = Offset(36.9f, 50.9f), ebF = -140f),
    HPose(px = 23.5f, py = 38.5f, to = 62f, hd = -24f,
        akN = Offset(28f, 53.6f), ftN = 0f, akF = Offset(30f, 53.2f), ftF = 0f,
        wrN = Offset(35f, 42f), ebN = -140f, wrF = Offset(34.4f, 42.4f), ebF = -140f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.6f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(27f, 57f, 12f, 1.5f))




private fun hscRenegaderow(): HScene = HScene(false, "lats",
    HPose(px = 37f, py = 41.5f, to = -80f, hd = -14f,
        wrN = Offset(19.5f, 53.5f), ebN = 90f, wrF = Offset(17.8f, 53.8f), ebF = 90f,
        akN = Offset(53f, 52.8f), kbN = 180f, ftN = 62f, akF = Offset(54f, 52.5f), kbF = 180f, ftF = 62f),
    HPose(px = 37f, py = 41.5f, to = -80f, hd = -14f,
        wrN = Offset(24f, 41.5f), ebN = -170f, wrF = Offset(17.8f, 53.8f), ebF = 90f,
        akN = Offset(53f, 52.8f), kbN = 180f, ftN = 62f, akF = Offset(54f, 52.5f), kbF = 180f, ftF = 62f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hDbSide(f.armF.eff, 0f, 1.6f); hDbSide(f.armN.eff, 0f, 1.6f)
        hFists(f)
    },
    arrow = "wrN" to 3f, shadow = floatArrayOf(35f, 57f, 19f, 1.6f))

private fun hscTrapbardeadlift(): HScene = HScene(false, "back",
    HPose(px = 22.5f, py = 44f, to = 46f, hd = -20f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        wrN = Offset(31.5f, 49.5f), ebN = -20f, wrF = Offset(31.5f, 49.5f), ebF = -20f),
    HPose(px = 29.5f, py = 33.8f, to = 4f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        wrN = Offset(30.8f, 33.8f), ebN = -20f, wrF = Offset(30.8f, 33.8f), ebF = -20f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hBarEnd(f.armN.eff, 4.2f)
        hHandle(f.armN.eff + Offset(0f, -0.2f), 2f)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 13f, 1.6f))

// ============================ ESCENAS: PIERNAS ============================
private fun hscSquat(): HScene {
    val ak = Offset(31.5f, 53.6f)
    val wa = hBackBarWr(30f, 33.8f, 7f)
    val wb = hBackBarWr(25.8f, 44.8f, 33f)
    return HScene(false, "quads",
        HPose(px = 30f, py = 33.8f, to = 7f, hd = -7f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = wa, ebN = -30f, wrF = wa, ebF = -30f),
        HPose(px = 25.8f, py = 44.8f, to = 33f, hd = -26f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = wb, ebN = -30f, wrF = wb, ebF = -30f),
        bg = { hFloor(57f) },
        gear = { f, _ -> hBarEnd(f.armN.eff, 3.3f); hFists(f) },
        arrow = "hip" to 0f, shadow = floatArrayOf(31f, 57f, 12f, 1.6f))
}

private fun hscLegpress(): HScene = HScene(false, "quads",
    HPose(px = 25f, py = 42f, to = -38f, hd = 10f,
        akN = Offset(38.5f, 33.5f), kbN = 170f, ftN = -38f,
        akF = Offset(40f, 35.5f), kbF = 170f, ftF = -38f,
        shN = 18f, faN = 42f, shF = 18f, faF = 42f),
    HPose(px = 25f, py = 42f, to = -38f, hd = 10f,
        akN = Offset(44.5f, 26f), kbN = 170f, ftN = -38f,
        akF = Offset(46f, 28f), kbF = 170f, ftF = -38f,
        shN = 18f, faN = 42f, shF = 18f, faF = 42f),
    bg = {
        hFloor(57f)
        hCap2(Offset(14f, 39f), Offset(24f, 48f), 3.4f, HGear, HGearE)
        hCap2(Offset(23f, 49f), Offset(31f, 52.5f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(20f, 56.8f), Offset(20f, 50f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    },
    gear = { f, _ ->
        val mid = hLerp(f.legN.eff, f.legF.eff, 0.5f)
        val u = hNorm(mid - f.pel)
        val n = hRot90(u)
        val c = mid + u * 3.4f
        hCap2(c + n * 7.5f, c - n * 7.5f, 2.4f, HMov, HMovE)
        drawLine(HGearE, c + n * 7.5f + u * 2.5f, c - n * 7.5f + u * 2.5f, strokeWidth = 1f, cap = StrokeCap.Round)
    },
    arrow = "akN" to 0f, shadow = floatArrayOf(26f, 57f, 14f, 1.6f))

private fun hscFrontsquat(): HScene {
    val ak = Offset(31.5f, 53.6f)
    val wa = hFrontBarWr(30f, 33.8f, 5f)
    val wb = hFrontBarWr(27.5f, 44.5f, 22f)
    return HScene(false, "quads",
        HPose(px = 30f, py = 33.8f, to = 5f, hd = -2f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = wa, ebN = 150f, wrF = wa, ebF = 150f),
        HPose(px = 27.5f, py = 44.5f, to = 22f, hd = -14f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = wb, ebN = 150f, wrF = wb, ebF = 150f),
        bg = { hFloor(57f) },
        gear = { f, _ -> hBarEnd(f.armN.eff, 3.2f); hFists(f) },
        arrow = "hip" to 0f, shadow = floatArrayOf(31f, 57f, 12f, 1.6f))
}

private fun hscSmithsquat(): HScene = HScene(false, "quads",
    HPose(px = 28.5f, py = 33.8f, to = 7f, hd = -7f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(34.6f, 53.2f), ftF = 0f,
        wrN = Offset(29.3f, 15.2f), ebN = -30f, wrF = Offset(29.3f, 15.2f), ebF = -30f),
    HPose(px = 23f, py = 44.5f, to = 24f, hd = -22f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(34.6f, 53.2f), ftF = 0f,
        wrN = Offset(29.3f, 26.7f), ebN = -30f, wrF = Offset(29.3f, 26.7f), ebF = -30f),
    bg = { hFloor(57f); hRail(29.3f, 8f, 52f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.3f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(31f, 57f, 12f, 1.6f))

private fun hscHacksquat(): HScene = HScene(false, "quads",
    HPose(px = 27f, py = 35f, to = -48f, hd = 16f,
        akN = Offset(38f, 51.5f), kbN = 170f, ftN = -42f, akF = Offset(39.5f, 52f), kbF = 170f, ftF = -42f,
        wrN = Offset(30.2f, 32.8f), ebN = -60f, wrF = Offset(29.4f, 33.6f), ebF = -60f),
    HPose(px = 21f, py = 43.5f, to = -48f, hd = 16f,
        akN = Offset(38f, 51.5f), kbN = 170f, ftN = -42f, akF = Offset(39.5f, 52f), kbF = 170f, ftF = -42f,
        wrN = Offset(24.2f, 41.3f), ebN = -60f, wrF = Offset(23.4f, 42.1f), ebF = -60f),
    bg = {
        hFloor(57f)
        hCap2(Offset(15.5f, 49.5f), Offset(33.5f, 24.5f), 4.2f, HGear, HGearE)
        hCap2(Offset(33.5f, 55.5f), Offset(44f, 49.5f), 2.6f, HGear, HGearE)
    },
    gear = { f, _ ->
        val c = f.armN.root
        hCap2(c + Offset(-1.6f, -3.2f), c + Offset(1.8f, -1.2f), 2.4f, HMov, HMovE)
        hFists(f)
    },
    arrow = "hip" to 0f, shadow = floatArrayOf(28f, 57f, 14f, 1.6f))

private fun hscBulgarian(): HScene = HScene(false, "quads",
    HPose(px = 27.5f, py = 36f, to = 10f, hd = -4f,
        akN = Offset(26f, 53.6f), ftN = 0f,
        akF = Offset(47.5f, 45.5f), kbF = -60f, ftF = 154f,
        shN = 6f, faN = 6f, shF = 4f, faF = 4f),
    HPose(px = 27.5f, py = 44f, to = 18f, hd = -10f,
        akN = Offset(26f, 53.6f), ftN = 0f,
        akF = Offset(47.5f, 45.5f), kbF = -60f, ftF = 154f,
        shN = 6f, faN = 6f, shF = 4f, faF = 4f),
    bg = {
        hFloor(57f)
        hCap2(Offset(44f, 47.5f), Offset(53f, 47.5f), 3.2f, HGear, HGearE)
        drawLine(HGearE, Offset(46f, 49f), Offset(46f, 56.6f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(51f, 49f), Offset(51f, 56.6f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(33f, 57f, 15f, 1.6f))

private fun hscLunge(): HScene = HScene(false, "quads",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.2f), ftF = 0f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    HPose(px = 30f, py = 44f, to = 8f, hd = 0f,
        akN = Offset(38.5f, 53.6f), ftN = 0f,
        akF = Offset(23f, 50.5f), kbF = -70f, ftF = 130f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(31f, 57f, 13f, 1.6f))

private fun hscLegext(): HScene = HScene(false, "quads",
    HPose(px = 26.5f, py = 38.5f, to = -14f, hd = 4f,
        akN = Offset(33.5f, 52f), kbN = 90f, ftN = 15f, akF = Offset(32.5f, 52.3f), kbF = 90f, ftF = 15f,
        wrN = Offset(29f, 42.5f), ebN = -60f, wrF = Offset(27.5f, 42.8f), ebF = -60f),
    HPose(px = 26.5f, py = 38.5f, to = -14f, hd = 4f,
        akN = Offset(44f, 39f), kbN = 90f, ftN = 15f, akF = Offset(43f, 39.3f), kbF = 90f, ftF = 15f,
        wrN = Offset(29f, 42.5f), ebN = -60f, wrF = Offset(27.5f, 42.8f), ebF = -60f),
    bg = {
        hFloor(57f)
        hCap2(Offset(19.6f, 24.5f), Offset(18.8f, 40f), 3.8f, HGear, HGearE)
        hCap2(Offset(20f, 42.2f), Offset(31f, 42.2f), 3.2f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 44f), Offset(25f, 56.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ ->
        val kn = f.legN.mid; val ak = f.legN.eff
        val p = hLerp(kn, ak, 0.9f) + hRot90(hNorm(ak - kn)) * -2f
        hRoller(p, 0f)
        hFists(f)
    },
    arrow = "akN" to 4f, arc = listOf("akN", "akF"), shadow = floatArrayOf(27f, 57f, 12f, 1.5f))

private fun hscLegcurl(): HScene = HScene(false, "hams",
    HPose(px = 29f, py = 40.3f, to = 88f, hd = -12f,
        hpN = -90f, snN = -90f, ftN = -135f, hpF = -90f, snF = -92f, ftF = -135f,
        wrN = Offset(47f, 44f), ebN = 90f, wrF = Offset(46f, 44.5f), ebF = 90f),
    HPose(px = 29f, py = 40.3f, to = 88f, hd = -12f,
        hpN = -90f, snN = -178f, ftN = -90f, hpF = -90f, snF = -176f, ftF = -90f,
        wrN = Offset(47f, 44f), ebN = 90f, wrF = Offset(46f, 44.5f), ebF = 90f),
    bg = { hFloor(57f); hBench(30f, 42.8f, 17f) },
    gear = { f, _ ->
        val kn = f.legN.mid; val ak = f.legN.eff
        val p = ak + hRot90(hNorm(ak - kn)) * 2.1f
        hRoller(p, 0f)
        hFists(f)
    },
    arrow = "akN" to -5f, shadow = floatArrayOf(30f, 57f, 16f, 1.6f))

private fun hscRdl(): HScene {
    val ak = Offset(30.5f, 53.6f)
    return HScene(false, "hams",
        HPose(px = 29.5f, py = 33.8f, to = 4f, hd = -6f,
            akN = ak, ftN = 0f, akF = Offset(32f, 53.3f), ftF = 0f,
            wrN = Offset(32f, 33.5f), ebN = -20f, wrF = Offset(32f, 33.5f), ebF = -20f),
        HPose(px = 24f, py = 36.5f, to = 64f, hd = -26f,
            akN = ak, ftN = 0f, akF = Offset(32f, 53.3f), ftF = 0f,
            wrN = Offset(35.5f, 45.5f), ebN = -20f, wrF = Offset(35.5f, 45.5f), ebF = -20f),
        bg = { hFloor(57f) },
        gear = { f, _ -> hBarEnd(f.armN.eff, 4f); hFists(f) },
        arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 13f, 1.6f))
}

private fun hscCalf(): HScene = HScene(false, "calf",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    HPose(px = 30f, py = 31.2f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 51f), ftN = 32f, akF = Offset(30.3f, 50.7f), ftF = 32f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(31f, 57f, 10f, 1.4f))

private fun hscSeatedcalf(): HScene = HScene(false, "calf",
    HPose(px = 26f, py = 40.5f, to = -4f, hd = 0f,
        hpN = 88f, snN = 4f, ftN = 0f, hpF = 88f, snF = 4f, ftF = 0f,
        wrN = Offset(36f, 36.3f), ebN = -60f, wrF = Offset(34.6f, 36.6f), ebF = -60f),
    HPose(px = 26f, py = 38.9f, to = -4f, hd = 0f,
        hpN = 80f, snN = 12f, ftN = 34f, hpF = 80f, snF = 12f, ftF = 34f,
        wrN = Offset(36f, 34.4f), ebN = -60f, wrF = Offset(34.6f, 34.7f), ebF = -60f),
    bg = {
        hFloor(57f)
        hCap2(Offset(21f, 44f), Offset(29f, 44f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 45.5f), Offset(25f, 56.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(34f, 56.2f), Offset(40f, 56.2f), strokeWidth = 2f, cap = StrokeCap.Round)
    },
    gear = { f, _ ->
        val kn = f.legN.mid
        hCap2(Offset(kn.x - 3.6f, kn.y - 3.4f), Offset(kn.x + 3.4f, kn.y - 3.4f), 2.2f, HMov, HMovE)
        drawCircle(HMovE, 2.4f, Offset(kn.x, kn.y - 5.6f)); drawCircle(HMov, 1.9f, Offset(kn.x, kn.y - 5.6f))
        hFists(f)
    },
    arrow = "akN" to 0f, shadow = floatArrayOf(28f, 57f, 12f, 1.5f))

private fun hscSumodeadlift(): HScene = HScene(true, "quads",
    HPose(px = 32f, py = 44.5f, to = 0f, tsc = 0.60f,
        akN = Offset(44f, 53.2f), kbN = 90f, ftN = 0f, akF = Offset(20f, 53.2f), kbF = -90f, ftF = 180f,
        wrN = Offset(34.3f, 49.4f), ebN = 90f, wrF = Offset(29.7f, 49.4f), ebF = -90f),
    HPose(px = 32f, py = 37.4f, to = 0f, tsc = 1.0f,
        akN = Offset(44f, 53.2f), kbN = 90f, ftN = 0f, akF = Offset(20f, 53.2f), kbF = -90f, ftF = 180f,
        wrN = Offset(34.3f, 37.9f), ebN = 90f, wrF = Offset(29.7f, 37.9f), ebF = -90f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        val y = (f.armN.eff.y + f.armF.eff.y) / 2f
        hBarFront(Offset(32f, y), 13f, 1.5f)
        listOf(19f, 45f).forEach { x ->
            drawCircle(HMovE, 5.1f, Offset(x, y)); drawCircle(HMov, 4.5f, Offset(x, y))
            drawCircle(HMovE, 1.4f, Offset(x, y))
        }
        hFists(f, far = true)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(32f, 57f, 15f, 1.6f))

private fun hscGobletsquat(): HScene {
    val ak = Offset(31.5f, 53.6f)
    return HScene(false, "quads",
        HPose(px = 30f, py = 33.8f, to = 6f, hd = 0f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = Offset(34.5f, 19f), ebN = 0f, wrF = Offset(33.7f, 19.4f), ebF = 0f),
        HPose(px = 26.5f, py = 44f, to = 30f, hd = -20f,
            akN = ak, ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = Offset(37.8f, 32f), ebN = 0f, wrF = Offset(37f, 32.4f), ebF = 0f),
        bg = { hFloor(57f) },
        gear = { f, _ -> hDbSide(f.armN.eff + Offset(0.4f, 0.3f), 90f, 1.8f); hFists(f) },
        arrow = "hip" to 0f, shadow = floatArrayOf(31f, 57f, 12f, 1.6f))
}

private fun hscStepup(): HScene = HScene(false, "quads",
    HPose(px = 27f, py = 35.5f, to = 14f, hd = -4f,
        akN = Offset(40f, 44.3f), kbN = 90f, ftN = 0f,
        akF = Offset(25f, 53.6f), ftF = 0f,
        shN = 6f, faN = 6f, shF = 4f, faF = 4f),
    HPose(px = 38f, py = 26.8f, to = 4f, hd = 0f,
        akN = Offset(40f, 44.3f), kbN = 90f, ftN = 0f,
        akF = Offset(35f, 46f), kbF = 90f, ftF = 20f,
        shN = 6f, faN = 6f, shF = 4f, faF = 4f),
    bg = { hFloor(57f); hBox(36f, 46f, 52f, 56.5f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to 3f, shadow = floatArrayOf(38f, 57f, 14f, 1.6f))

private fun hscGoodmorning(): HScene {
    val ak = Offset(29.5f, 53.6f)
    val wa = hBackBarWr(30f, 33.8f, 4f)
    val wb = hBackBarWr(24.5f, 36f, 72f)
    return HScene(false, "hams",
        HPose(px = 30f, py = 33.8f, to = 4f, hd = -4f,
            akN = ak, ftN = 0f, akF = Offset(31f, 53.2f), ftF = 0f,
            wrN = wa, ebN = -30f, wrF = wa, ebF = -30f),
        HPose(px = 24.5f, py = 36f, to = 72f, hd = -40f,
            akN = ak, ftN = 0f, akF = Offset(31f, 53.2f), ftF = 0f,
            wrN = wb, ebN = -30f, wrF = wb, ebF = -30f),
        bg = { hFloor(57f) },
        gear = { f, _ -> hBarEnd(f.armN.eff, 3.3f); hFists(f) },
        arrow = "head" to -7f, shadow = floatArrayOf(29f, 57f, 12f, 1.6f))
}

private fun hscWalkinglunge(): HScene = HScene(false, "quads",
    HPose(px = 30f, py = 33.8f, to = 4f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.2f), ftF = 0f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    HPose(px = 31f, py = 44.2f, to = 10f, hd = 0f,
        akN = Offset(40.5f, 53.6f), ftN = 0f,
        akF = Offset(22f, 49.5f), kbF = -70f, ftF = 140f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to 3f, shadow = floatArrayOf(31f, 57f, 14f, 1.6f))

private fun hscSeatedlegcurl(): HScene = HScene(false, "hams",
    HPose(px = 25f, py = 38.5f, to = -12f, hd = 4f,
        hpN = 87f, snN = 95f, ftN = 8f, hpF = 87f, snF = 95f, ftF = 8f,
        wrN = Offset(28f, 41f), ebN = -60f, wrF = Offset(26.5f, 41.3f), ebF = -60f),
    HPose(px = 25f, py = 38.5f, to = -12f, hd = 4f,
        hpN = 87f, snN = -15f, ftN = 55f, hpF = 87f, snF = -15f, ftF = 55f,
        wrN = Offset(28f, 41f), ebN = -60f, wrF = Offset(26.5f, 41.3f), ebF = -60f),
    bg = {
        hFloor(57f)
        hCap2(Offset(19.4f, 23.5f), Offset(18.6f, 39f), 3.8f, HGear, HGearE)
        hCap2(Offset(20f, 42f), Offset(30f, 42f), 3.2f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 44f), Offset(25f, 56.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        hCap2(Offset(31.5f, 35.2f), Offset(37f, 35.2f), 2.4f, HGear, HGearE)
    },
    gear = { f, _ ->
        val kn = f.legN.mid; val ak = f.legN.eff
        val p = ak + hRot90(hNorm(ak - kn)) * 2f
        hRoller(p, 0f)
        hFists(f)
    },
    arrow = "akN" to 5f, shadow = floatArrayOf(27f, 57f, 12f, 1.5f))

private fun hscBoxsquat(): HScene {
    val base = hscSquat()
    val wb = hBackBarWr(24.5f, 45.5f, 34f)
    return base.copy(
        b = HPose(px = 24.5f, py = 45.5f, to = 34f, hd = -26f,
            akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(33.1f, 53.2f), ftF = 0f,
            wrN = wb, ebN = -30f, wrF = wb, ebF = -30f),
        bg = { hFloor(57f); hBox(12f, 47.5f, 24f, 56.5f) })
}

private fun hscPistolsquat(): HScene = HScene(false, "quads",
    HPose(px = 29f, py = 34f, to = 8f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f,
        akF = Offset(38f, 51.5f), kbF = 90f, ftF = -15f,
        shN = 88f, faN = 90f, shF = 86f, faF = 88f),
    HPose(px = 26f, py = 47.5f, to = 26f, hd = -16f,
        akN = Offset(30.5f, 53.6f), ftN = 0f,
        akF = Offset(44f, 46.5f), kbF = 90f, ftF = -15f,
        shN = 88f, faN = 90f, shF = 86f, faF = 88f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(30f, 57f, 14f, 1.5f))



private fun hscStiffdeadlift(): HScene {
    val base = hscRdl()
    return base.copy(
        b = HPose(px = 23f, py = 35.5f, to = 74f, hd = -30f,
            akN = Offset(29.5f, 53.6f), ftN = 0f, akF = Offset(31f, 53.3f), ftF = 0f,
            wrN = Offset(34f, 48.5f), ebN = -20f, wrF = Offset(34f, 48.5f), ebF = -20f))
}

private fun hscSinglelegrdl(): HScene = HScene(false, "hams",
    HPose(px = 29f, py = 33.8f, to = 6f, hd = 0f,
        akN = Offset(31f, 53.6f), ftN = 0f,
        akF = Offset(27.5f, 53.2f), ftF = 0f,
        wrN = Offset(30.5f, 34.2f), ebN = -20f, wrF = Offset(26f, 36f), ebF = -60f),
    HPose(px = 27f, py = 37f, to = 66f, hd = -26f,
        akN = Offset(31f, 53.6f), ftN = 0f,
        akF = Offset(10.5f, 42f), kbF = -90f, ftF = -155f,
        wrN = Offset(41.5f, 45.5f), ebN = -20f, wrF = Offset(24f, 35.5f), ebF = -60f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.2f); hFists(f) },
    arrow = "akF" to -6f, shadow = floatArrayOf(30f, 57f, 13f, 1.5f))


private fun hscWallsit(): HScene = HScene(false, "quads",
    HPose(px = 26.5f, py = 42f, to = -4f, hd = 0f,
        hpN = 88f, snN = 4f, ftN = 0f, hpF = 88f, snF = 4f, ftF = 0f,
        wrN = Offset(35f, 40f), ebN = -60f, wrF = Offset(33.8f, 40.4f), ebF = -60f),
    HPose(px = 26.5f, py = 42.6f, to = -4f, hd = 0f,
        hpN = 88f, snN = 6f, ftN = 0f, hpF = 88f, snF = 6f, ftF = 0f,
        wrN = Offset(35f, 40.6f), ebN = -60f, wrF = Offset(33.8f, 41f), ebF = -60f),
    bg = {
        hFloor(57f)
        drawLine(HGearE, Offset(21.5f, 20f), Offset(21.5f, 56.8f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(HGear, Offset(21.5f, 20f), Offset(21.5f, 56.8f), strokeWidth = 2f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hFists(f) },
    arrow = null, shadow = floatArrayOf(30f, 57f, 12f, 1.5f))

private fun hscJumpsquat(): HScene = HScene(false, "quads",
    HPose(px = 27.5f, py = 42f, to = 26f, hd = -14f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        shN = -38f, faN = -30f, shF = -36f, faF = -28f),
    HPose(px = 30f, py = 26.5f, to = -4f, hd = 0f,
        akN = Offset(31f, 46.5f), ftN = 55f, akF = Offset(29.8f, 46.9f), ftF = 55f,
        shN = 170f, faN = 175f, shF = 168f, faF = 173f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hFists(f, far = true) },
    arrow = "hip" to 0f, shadow = floatArrayOf(30f, 57f, 12f, 1.5f))

private fun hscPresscalf(): HScene {
    val base = hscLegpress()
    return base.copy(mus = "calf",
        a = HPose(px = 25f, py = 42f, to = -38f, hd = 10f,
            akN = Offset(43.5f, 26.5f), kbN = 170f, ftN = -58f, akF = Offset(45f, 28.5f), kbF = 170f, ftF = -58f,
            shN = 18f, faN = 42f, shF = 18f, faF = 42f),
        b = HPose(px = 25f, py = 42f, to = -38f, hd = 10f,
            akN = Offset(43.5f, 26.5f), kbN = 170f, ftN = -15f, akF = Offset(45f, 28.5f), kbF = 170f, ftF = -15f,
            shN = 18f, faN = 42f, shF = 18f, faF = 42f),
        arrow = "akN" to 0f)
}

private fun hscReverselunge(): HScene = HScene(false, "quads",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.2f), ftF = 0f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    HPose(px = 28f, py = 44f, to = 12f, hd = -4f,
        akN = Offset(30.5f, 53.6f), ftN = 0f,
        akF = Offset(19f, 50.5f), kbF = -70f, ftF = 130f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to -3f, shadow = floatArrayOf(29f, 57f, 13f, 1.6f))



// ============================ ESCENAS: GLÚTEOS ============================
private fun hscHipthrust(): HScene = HScene(false, "glute",
    HPose(px = 34.1f, py = 49.7f, to = -56f, hd = 44f,
        akN = Offset(43f, 53.2f), ftN = 0f, akF = Offset(45.5f, 52.8f), ftF = 0f,
        wrN = Offset(35.6f, 46.9f), ebN = -60f, wrF = Offset(32.6f, 47.4f), ebF = -60f),
    HPose(px = 36.9f, py = 38.5f, to = -96f, hd = 70f,
        akN = Offset(43f, 53.2f), ftN = 0f, akF = Offset(45.5f, 52.8f), ftF = 0f,
        wrN = Offset(38.4f, 35.7f), ebN = -60f, wrF = Offset(35.4f, 36.2f), ebF = -60f),
    bg = {
        hFloor(57f)
        hCap2(Offset(11f, 40.8f), Offset(21f, 40.8f), 3.4f, HGear, HGearE)
        drawLine(HGearE, Offset(13f, 42.5f), Offset(13f, 56.6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(19f, 42.5f), Offset(19f, 56.6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hBarEnd(f.pel + Offset(0.5f, -1.8f), 3.6f); hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(33f, 57f, 15f, 1.6f))

private fun hscKickback(): HScene = HScene(false, "glute",
    HPose(px = 31f, py = 36.5f, to = 22f, hd = -8f,
        akF = Offset(31.5f, 53.6f), ftF = 0f,
        akN = Offset(29f, 52.5f), kbN = 90f, ftN = 0f,
        wrN = Offset(45f, 28f), ebN = 90f, wrF = Offset(44.4f, 28.6f), ebF = 90f),
    HPose(px = 31f, py = 36.5f, to = 22f, hd = -8f,
        akF = Offset(31.5f, 53.6f), ftF = 0f,
        akN = Offset(15.5f, 44.5f), kbN = 90f, ftN = -135f,
        wrN = Offset(45f, 28f), ebN = 90f, wrF = Offset(44.4f, 28.6f), ebF = 90f),
    bg = { hFloor(57f); hTower(51f, 20f, 57f); hPulley(Offset(49.5f, 53f)) },
    gear = { f, _ ->
        val an = f.legN.eff
        hCable(listOf(Offset(49.5f, 53f), an))
        hCap2(an + Offset(-0.8f, 0f), an + Offset(0.8f, 0f), 2.2f, HMov, HMovE, 0.9f)
        hFists(f)
    },
    arrow = "akN" to -5f, arc = listOf("akN"), shadow = floatArrayOf(31f, 57f, 13f, 1.5f))

private fun hscAbduction(): HScene = HScene(true, "glute_front",
    HPose(px = 32f, py = 40f, to = 0f,
        hpN = 14f, snN = 4f, hpF = 14f, snF = 4f,
        wrN = Offset(38.5f, 42f), ebN = 45f, wrF = Offset(25.5f, 42f), ebF = -45f),
    HPose(px = 32f, py = 40f, to = 0f,
        hpN = 44f, snN = 30f, hpF = 44f, snF = 30f,
        wrN = Offset(38.5f, 42f), ebN = 45f, wrF = Offset(25.5f, 42f), ebF = -45f),
    bg = { hFloor(57f); hBackPost(32f, 22f, 42f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        listOf(f.legN to 1f, f.legF to -1f).forEach { (limb, sd) ->
            hCap2(limb.mid + Offset(sd * 2.7f, -2.2f), limb.mid + Offset(sd * 2.7f, 2.6f), 2.4f, HMov, HMovE)
        }
        hFists(f, far = true)
    },
    arrow = "akN" to -3f, shadow = floatArrayOf(32f, 57f, 12f, 1.5f))

private fun hscAdduction(): HScene {
    val base = hscAbduction()
    return base.copy(a = base.b, b = base.a,
        gear = { f, _ ->
            listOf(f.legN to 1f, f.legF to -1f).forEach { (limb, sd) ->
                hCap2(limb.mid + Offset(-sd * 2.7f, -2.2f), limb.mid + Offset(-sd * 2.7f, 2.6f), 2.4f, HMov, HMovE)
            }
            hFists(f, far = true)
        },
        arrow = "akN" to 3f)
}

private fun hscGlutebridge(): HScene = HScene(false, "glute",
    HPose(px = 34.8f, py = 52.5f, to = -92f, hd = 2f,
        akN = Offset(43.5f, 53.2f), ftN = 0f, akF = Offset(45.8f, 52.9f), ftF = 0f,
        wrN = Offset(26f, 53.8f), ebN = 35f, wrF = Offset(25f, 53.5f), ebF = 35f),
    HPose(px = 36f, py = 46f, to = -110f, hd = 20f,
        akN = Offset(43.5f, 53.2f), ftN = 0f, akF = Offset(45.8f, 52.9f), ftF = 0f,
        wrN = Offset(26f, 53.8f), ebN = 35f, wrF = Offset(25f, 53.5f), ebF = 35f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "hip" to 0f, shadow = floatArrayOf(34f, 57f, 17f, 1.6f))

private fun hscSumosquat(): HScene = HScene(true, "glute_front",
    HPose(px = 32f, py = 36.4f, to = 0f, tsc = 1.0f,
        akN = Offset(42.5f, 53.2f), kbN = 90f, ftN = 0f, akF = Offset(21.5f, 53.2f), kbF = -90f, ftF = 180f,
        wrN = Offset(33.1f, 36.8f), ebN = 90f, wrF = Offset(30.9f, 36.8f), ebF = -90f),
    HPose(px = 32f, py = 43.5f, to = 0f, tsc = 0.86f,
        akN = Offset(42.5f, 53.2f), kbN = 90f, ftN = 0f, akF = Offset(21.5f, 53.2f), kbF = -90f, ftF = 180f,
        wrN = Offset(33.1f, 44.6f), ebN = 90f, wrF = Offset(30.9f, 44.6f), ebF = -90f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        val y = (f.armN.eff.y + f.armF.eff.y) / 2f
        hDbSide(Offset(32f, y + 1.2f), 90f, 2f)
        hFists(f, far = true)
    },
    arrow = "hip" to 0f, shadow = floatArrayOf(32f, 57f, 14f, 1.6f))

private fun hscPullthrough(): HScene = HScene(false, "glute",
    HPose(px = 28f, py = 38f, to = 58f, hd = -30f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(34.6f, 53.2f), ftF = 0f,
        wrN = Offset(24f, 46f), ebN = -20f, wrF = Offset(23.4f, 46.4f), ebF = -20f),
    HPose(px = 31f, py = 34.5f, to = 6f, hd = -4f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(34.6f, 53.2f), ftF = 0f,
        wrN = Offset(34.5f, 38.5f), ebN = -20f, wrF = Offset(33.9f, 38.9f), ebF = -20f),
    bg = { hFloor(57f); hTower(9f, 30f, 57f); hPulley(Offset(10.5f, 52f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(10.5f, 52f), f.armN.eff))
        hHandle(f.armN.eff, 1.9f)
        hFists(f)
    },
    arrow = "wrN" to 4f, shadow = floatArrayOf(30f, 57f, 13f, 1.5f))

private fun hscFrogpump(): HScene = HScene(false, "glute",
    HPose(px = 34.5f, py = 52.3f, to = -92f, hd = 2f,
        akN = Offset(40f, 52.5f), kbN = 120f, ftN = -70f, akF = Offset(41.5f, 52.2f), kbF = 120f, ftF = -70f,
        wrN = Offset(26f, 53.8f), ebN = 35f, wrF = Offset(25f, 53.5f), ebF = 35f),
    HPose(px = 35.5f, py = 47f, to = -106f, hd = 18f,
        akN = Offset(40f, 52.5f), kbN = 120f, ftN = -70f, akF = Offset(41.5f, 52.2f), kbF = 120f, ftF = -70f,
        wrN = Offset(26f, 53.8f), ebN = 35f, wrF = Offset(25f, 53.5f), ebF = 35f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "hip" to 0f, shadow = floatArrayOf(34f, 57f, 15f, 1.6f))

private fun hscSinglehipthrust(): HScene = HScene(false, "glute",
    HPose(px = 34.1f, py = 49.7f, to = -56f, hd = 44f,
        akN = Offset(43f, 53.2f), ftN = 0f,
        akF = Offset(45f, 45f), kbF = 90f, ftF = 20f,
        wrN = Offset(25.5f, 41f), ebN = 35f, wrF = Offset(24.5f, 41.3f), ebF = 35f),
    HPose(px = 36.9f, py = 38.5f, to = -96f, hd = 70f,
        akN = Offset(43f, 53.2f), ftN = 0f,
        akF = Offset(50f, 34f), kbF = 90f, ftF = 20f,
        wrN = Offset(25.5f, 41f), ebN = 35f, wrF = Offset(24.5f, 41.3f), ebF = 35f),
    bg = {
        hFloor(57f)
        hCap2(Offset(11f, 40.8f), Offset(21f, 40.8f), 3.4f, HGear, HGearE)
        drawLine(HGearE, Offset(13f, 42.5f), Offset(13f, 56.6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(19f, 42.5f), Offset(19f, 56.6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(33f, 57f, 15f, 1.6f))

private fun hscCurtsylunge(): HScene = HScene(false, "glute",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(30.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.2f), ftF = 0f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    HPose(px = 28.5f, py = 44.5f, to = 14f, hd = -4f,
        akN = Offset(30.5f, 53.6f), ftN = 0f,
        akF = Offset(26f, 51.5f), kbF = -80f, ftF = 140f,
        shN = 5f, faN = 5f, shF = 3f, faF = 3f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2f); hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "hip" to -3f, shadow = floatArrayOf(29f, 57f, 13f, 1.6f))

private fun hscLateralwalk(): HScene = HScene(true, "glute_front",
    HPose(px = 32f, py = 39.5f, to = 0f,
        akN = Offset(37f, 53.4f), kbN = 90f, ftN = 0f, akF = Offset(27f, 53.4f), kbF = -90f, ftF = 180f,
        wrN = Offset(35f, 30.5f), ebN = 45f, wrF = Offset(29.5f, 30.5f), ebF = -45f),
    HPose(px = 36.5f, py = 39.5f, to = 0f,
        akN = Offset(46f, 53.4f), kbN = 90f, ftN = 0f, akF = Offset(27f, 53.4f), kbF = -90f, ftF = 180f,
        wrN = Offset(39.5f, 30.5f), ebN = 45f, wrF = Offset(34f, 30.5f), ebF = -45f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        drawLine(HMovE, f.legF.eff + Offset(0f, -1.2f), f.legN.eff + Offset(0f, -1.2f), strokeWidth = 1.5f, cap = StrokeCap.Round)
        hFists(f, far = true)
    },
    arrow = "akN" to -3f, shadow = floatArrayOf(33f, 57f, 13f, 1.5f))


// ============================ ESCENAS: HOMBROS ============================
private fun hscOhp(): HScene = HScene(false, "delt",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.6f, 16.2f), ebN = 25f, wrF = Offset(33.6f, 16.2f), ebF = 25f),
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(31.5f, 5.6f), ebN = 25f, wrF = Offset(31.5f, 5.6f), ebF = 25f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

private fun hscSeateddb(): HScene = HScene(true, "delt",
    HPose(px = 32f, py = 40f, to = 0f, shN = 58f, faN = 165f, shF = 58f, faF = 165f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    HPose(px = 32f, py = 40f, to = 0f, shN = 166f, faN = 178f, shF = 166f, faF = 178f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    bg = { hFloor(57f); hBackPost(32f, 20f, 42f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        hDbSide(f.armN.eff, 0f, 1.7f); hDbSide(f.armF.eff, 0f, 1.7f)
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscArnold(): HScene {
    val base = hscSeateddb()
    return base.copy(a = HPose(px = 32f, py = 40f, to = 0f,
        shN = 20f, faN = 172f, shF = 20f, faF = 172f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f))
}

private fun hscMachinesp(): HScene {
    val base = hscSeateddb()
    return base.copy(gear = { f, _ ->
        listOf(f.armN.eff to 1f, f.armF.eff to -1f).forEach { (wr, sd) ->
            drawLine(HGearE, wr + Offset(sd * 4.5f, 6.5f), wr + Offset(sd * 0.6f, 1.2f), strokeWidth = 1.5f, cap = StrokeCap.Round)
            hHandleV(wr)
        }
        hFists(f, far = true)
    })
}

private fun hscLateral(): HScene = HScene(true, "delt",
    HPose(px = 32f, py = 33.8f, to = 0f, hpN = 6f, snN = 6f, hpF = 6f, snF = 6f,
        shN = 10f, faN = 12f, shF = 10f, faF = 12f),
    HPose(px = 32f, py = 33.8f, to = 0f, hpN = 6f, snN = 6f, hpF = 6f, snF = 6f,
        shN = 86f, faN = 88f, shF = 86f, faF = 88f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hDbSide(f.armN.eff, 90f, 1.7f); hDbSide(f.armF.eff, 90f, 1.7f)
        hFists(f, far = true)
    },
    arrow = "wrN" to -3f, shadow = floatArrayOf(32f, 57f, 11f, 1.5f))

private fun hscCablelateral(): HScene = HScene(true, "delt_n",
    HPose(px = 32f, py = 34f, to = 0f,
        shN = -18f, faN = -24f, shF = 8f, faF = 55f,
        hpN = 6f, snN = 6f, hpF = 6f, snF = 6f),
    HPose(px = 32f, py = 34f, to = 0f,
        shN = 86f, faN = 90f, shF = 8f, faF = 55f,
        hpN = 6f, snN = 6f, hpF = 6f, snF = 6f),
    bg = { hFloor(57f); hTower(9f, 16f, 57f); hPulley(Offset(10.5f, 52f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(10.5f, 52f), f.armN.eff))
        hFists(f, far = true)
    },
    arrow = "wrN" to -5f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscFrontraise(): HScene = HScene(false, "delt",
    HPose(px = 28f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(29.5f, 53.6f), ftN = 0f, akF = Offset(28.3f, 53.3f), ftF = 0f,
        wrN = Offset(31f, 33.3f), ebN = 90f, wrF = Offset(30.4f, 33.7f), ebF = 90f),
    HPose(px = 28f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(29.5f, 53.6f), ftN = 0f, akF = Offset(28.3f, 53.3f), ftF = 0f,
        wrN = Offset(45f, 16.5f), ebN = 90f, wrF = Offset(44.4f, 16.9f), ebF = 90f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armF.eff, 2.1f); hBarEnd(f.armN.eff, 2.1f); hFists(f) },
    arrow = "wrN" to -6f, arc = listOf("wrN", "wrF"), shadow = floatArrayOf(29f, 57f, 11f, 1.5f))

private fun hscReversefly(): HScene = HScene(true, "rear_delt",
    HPose(px = 32f, py = 33.8f, to = 0f, hpN = 6f, snN = 6f, hpF = 6f, snF = 6f,
        shN = -8f, faN = -4f, shF = -8f, faF = -4f),
    HPose(px = 32f, py = 33.8f, to = 0f, hpN = 6f, snN = 6f, hpF = 6f, snF = 6f,
        shN = 86f, faN = 88f, shF = 86f, faF = 88f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hDbSide(f.armN.eff, 90f, 1.6f); hDbSide(f.armF.eff, 90f, 1.6f)
        hFists(f, far = true)
    },
    arrow = "wrN" to -5f, shadow = floatArrayOf(32f, 57f, 11f, 1.5f))

private fun hscFacepull(): HScene = HScene(false, "rear_delt",
    HPose(px = 25f, py = 34f, to = 6f, hd = 0f,
        akN = Offset(26.5f, 53.6f), ftN = 0f, akF = Offset(25.3f, 53.3f), ftF = 0f,
        wrN = Offset(43f, 17.5f), ebN = 150f, wrF = Offset(42.4f, 18f), ebF = 150f),
    HPose(px = 25f, py = 34f, to = 6f, hd = 0f,
        akN = Offset(26.5f, 53.6f), ftN = 0f, akF = Offset(25.3f, 53.3f), ftF = 0f,
        wrN = Offset(32f, 15.5f), ebN = 150f, wrF = Offset(31.4f, 16f), ebF = 150f),
    bg = { hFloor(57f); hTower(53f, 8f, 57f); hPulley(Offset(51.5f, 14f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(51.5f, 14f), f.armN.eff))
        hRope(f.armN.eff)
        hFists(f)
    },
    arrow = "wrN" to 0f, shadow = floatArrayOf(27f, 57f, 11f, 1.5f))

private fun hscShrug(): HScene = HScene(false, "traps",
    HPose(px = 29.5f, py = 33.8f, to = 3f, hd = 0f, nk = 1f,
        akN = Offset(31f, 53.6f), ftN = 0f, akF = Offset(29.8f, 53.3f), ftF = 0f,
        wrN = Offset(32f, 33.2f), ebN = -30f, wrF = Offset(32f, 33.2f), ebF = -30f),
    HPose(px = 29.5f, py = 33.8f, to = 3f, hd = 0f, nk = 0.35f,
        akN = Offset(31f, 53.6f), ftN = 0f, akF = Offset(29.8f, 53.3f), ftF = 0f,
        wrN = Offset(32f, 31f), ebN = -30f, wrF = Offset(32f, 31f), ebF = -30f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3.5f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 12f, 1.5f))

private fun hscUprightrow(): HScene = HScene(false, "delt",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.5f, 33.5f), ebN = 178f, wrF = Offset(33.5f, 33.5f), ebF = 178f),
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.8f, 18.5f), ebN = 178f, wrF = Offset(33.8f, 18.5f), ebF = 178f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.6f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

private fun hscLateralmachine(): HScene = HScene(true, "delt",
    HPose(px = 32f, py = 40f, to = 0f,
        shN = 14f, faN = -35f, shF = 14f, faF = -35f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    HPose(px = 32f, py = 40f, to = 0f,
        shN = 85f, faN = 70f, shF = 85f, faF = 70f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    bg = { hFloor(57f); hBackPost(32f, 21f, 43f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        listOf(f.armN, f.armF).forEach { limb ->
            hCap2(hLerp(limb.mid, limb.eff, 0.05f), hLerp(limb.mid, limb.eff, 0.8f), 2.2f, HMov, HMovE)
        }
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscReversepec(): HScene = HScene(true, "rear_delt",
    HPose(px = 32f, py = 40f, to = 0f,
        shN = 38f, faN = -28f, shF = 38f, faF = -28f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    HPose(px = 32f, py = 40f, to = 0f,
        shN = 87f, faN = 87f, shF = 87f, faF = 87f,
        hpN = 26f, snN = 4f, hpF = 26f, snF = 4f),
    bg = { hFloor(57f); hBackPost(32f, 21f, 43f); hSeat(32f, 44.5f) },
    gear = { f, _ ->
        hHandleV(f.armN.eff); hHandleV(f.armF.eff)
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))

private fun hscSmithpress(): HScene = HScene(false, "delt",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.6f, 16.2f), ebN = 25f, wrF = Offset(33.6f, 16.2f), ebF = 25f),
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.6f, 5.6f), ebN = 25f, wrF = Offset(33.6f, 5.6f), ebF = 25f),
    bg = { hFloor(57f); hRail(33.6f, 3f, 40f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

private fun hscLandminepress(): HScene = HScene(false, "delt",
    HPose(px = 27f, py = 34.5f, to = 8f, hd = 0f,
        akN = Offset(28.5f, 53.6f), ftN = 0f, akF = Offset(27.3f, 53.3f), ftF = 0f,
        wrN = Offset(33f, 22f), ebN = 20f, wrF = Offset(32.2f, 22.4f), ebF = 20f),
    HPose(px = 27f, py = 34.5f, to = 8f, hd = 0f,
        akN = Offset(28.5f, 53.6f), ftN = 0f, akF = Offset(27.3f, 53.3f), ftF = 0f,
        wrN = Offset(44.5f, 12f), ebN = 20f, wrF = Offset(43.7f, 12.4f), ebF = 20f),
    bg = { hFloor(57f); drawCircle(HGearE, 1.9f, Offset(10f, 55.5f)); drawCircle(HGear, 1.4f, Offset(10f, 55.5f)) },
    gear = { f, _ ->
        val wn = f.armN.eff
        val u = hNorm(wn - Offset(10f, 55.5f))
        drawLine(HGearE, Offset(10f, 55.5f), wn, strokeWidth = 1.6f, cap = StrokeCap.Round)
        val dsk = wn + u * 3f
        drawCircle(HMovE, 3.2f, dsk); drawCircle(HMov, 2.6f, dsk); drawCircle(HMovE, 0.9f, dsk)
        hFists(f)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(28f, 57f, 12f, 1.5f))


private fun hscDbuprightrow(): HScene {
    val base = hscUprightrow()
    return base.copy(
        a = base.a.copy(wrF = Offset(32.3f, 33.9f)),
        b = base.b.copy(wrF = Offset(32.6f, 18.9f)),
        gear = { f, _ ->
            hDbSide(f.armF.eff, 90f, 1.7f); hDbSide(f.armN.eff, 90f, 1.7f)
            hFists(f)
        })
}

private fun hscBandpullapart(): HScene = HScene(true, "rear_delt",
    HPose(px = 32f, py = 34f, to = 0f, shN = 30f, faN = 35f, shF = 30f, faF = 35f,
        hpN = 6f, snN = 6f, hpF = 6f, snF = 6f),
    HPose(px = 32f, py = 34f, to = 0f, shN = 88f, faN = 90f, shF = 88f, faF = 90f,
        hpN = 6f, snN = 6f, hpF = 6f, snF = 6f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        drawLine(HMovE, f.armN.eff, f.armF.eff, strokeWidth = 1.4f, cap = StrokeCap.Round)
        hFists(f, far = true)
    },
    arrow = "wrN" to -4f, shadow = floatArrayOf(32f, 57f, 11f, 1.4f))


private fun hscDbshrug(): HScene {
    val base = hscShrug()
    return base.copy(
        a = base.a.copy(wrF = Offset(30.6f, 33.6f)),
        b = base.b.copy(wrF = Offset(30.6f, 31.4f)),
        gear = { f, _ ->
            hDbSide(f.armF.eff, 90f, 1.7f); hDbSide(f.armN.eff, 90f, 1.7f)
            hFists(f)
        })
}

private fun hscPushpress(): HScene = HScene(false, "delt",
    HPose(px = 30f, py = 36.5f, to = 6f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(33.6f, 18.9f), ebN = 25f, wrF = Offset(33.6f, 18.9f), ebF = 25f),
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(30.3f, 53.3f), ftF = 0f,
        wrN = Offset(31.5f, 5.6f), ebN = 25f, wrF = Offset(31.5f, 5.6f), ebF = 25f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 3f); hFists(f) },
    arrow = "wrN" to 0f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

// ============================ ESCENAS: BÍCEPS ============================
private fun hscBbcurl(): HScene = HScene(false, "bi",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.6f), ftF = 0f,
        shN = 12f, faN = 18f, shF = 12f, faF = 18f),
    HPose(px = 30f, py = 33.8f, to = -3f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.6f), ftF = 0f,
        shN = 8f, faN = 132f, shF = 8f, faF = 132f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.6f); hFists(f) },
    arrow = "wrN" to 3.5f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

private fun hscDbcurl(): HScene = HScene(false, "bi",
    HPose(px = 30f, py = 33.8f, to = 2f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.6f), ftF = 0f,
        shN = 12f, faN = 18f, shF = 12f, faF = 18f),
    HPose(px = 30f, py = 33.8f, to = -3f, hd = 0f,
        akN = Offset(31.5f, 53.6f), ftN = 0f, akF = Offset(29.5f, 53.6f), ftF = 0f,
        shN = 8f, faN = 132f, shF = 8f, faF = 132f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hDbSide(f.armF.eff, 0f, 1.8f); hDbSide(f.armN.eff, 0f, 1.8f)
        hFists(f)
    },
    arrow = "wrN" to 3.5f, shadow = floatArrayOf(30f, 57f, 11f, 1.5f))

private fun hscHammer(): HScene {
    val base = hscDbcurl()
    return base.copy(gear = { f, _ ->
        hDbSide(f.armF.eff, 90f, 1.8f); hDbSide(f.armN.eff, 90f, 1.8f)
        hFists(f)
    })
}

private fun hscInclinecurl(): HScene = HScene(false, "bi",
    HPose(px = 29f, py = 42f, to = -28f, hd = 10f,
        akN = Offset(40f, 53.6f), ftN = 0f, akF = Offset(42.5f, 53.2f), ftF = 0f,
        shN = -14f, faN = -12f, shF = -14f, faF = -12f),
    HPose(px = 29f, py = 42f, to = -28f, hd = 10f,
        akN = Offset(40f, 53.6f), ftN = 0f, akF = Offset(42.5f, 53.2f), ftF = 0f,
        shN = -14f, faN = 118f, shF = -14f, faF = 118f),
    bg = { hFloor(57f); hInclineBench(30f, 43f, 34f) },
    gear = { f, _ ->
        hDbSide(f.armF.eff, 0f, 1.8f); hDbSide(f.armN.eff, 0f, 1.8f)
        hFists(f)
    },
    arrow = "wrN" to 3.5f, shadow = floatArrayOf(31f, 57f, 13f, 1.6f))

private fun hscPreacher(): HScene = HScene(false, "bi",
    HPose(px = 24f, py = 40.5f, to = 6f, hd = -6f,
        akN = Offset(34f, 53.5f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        shN = 40f, faN = 42f, shF = 40f, faF = 42f),
    HPose(px = 24f, py = 40.5f, to = 6f, hd = -6f,
        akN = Offset(34f, 53.5f), ftN = 0f, akF = Offset(32f, 53.2f), ftF = 0f,
        shN = 40f, faN = 145f, shF = 40f, faF = 145f),
    bg = {
        hFloor(57f)
        hCap2(Offset(27.5f, 31.5f), Offset(36f, 41f), 4.4f, HGear, HGearE)
        hCap2(Offset(19f, 44f), Offset(27f, 44f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(23f, 45.5f), Offset(23f, 56.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.4f); hFists(f) },
    arrow = "wrN" to 4f, shadow = floatArrayOf(26f, 57f, 12f, 1.5f))

private fun hscCablecurl(): HScene {
    val base = hscBbcurl()
    return base.copy(
        bg = { hFloor(57f); hTower(51f, 26f, 57f); hPulley(Offset(49.5f, 52.5f)) },
        gear = { f, _ ->
            hCable(listOf(Offset(49.5f, 52.5f), f.armN.eff))
            hHandle(f.armN.eff)
            hFists(f)
        })
}

private fun hscConcentration(): HScene = HScene(false, "bi",
    HPose(px = 26f, py = 41.5f, to = 42f, hd = -14f,
        akN = Offset(40f, 53.5f), ftN = 0f, akF = Offset(21f, 53.3f), ftF = 0f,
        shN = 14f, faN = 16f, wrF = Offset(24f, 44.5f), ebF = -60f),
    HPose(px = 26f, py = 41.5f, to = 42f, hd = -14f,
        akN = Offset(40f, 53.5f), ftN = 0f, akF = Offset(21f, 53.3f), ftF = 0f,
        shN = 14f, faN = 122f, wrF = Offset(24f, 44.5f), ebF = -60f),
    bg = { hFloor(57f); hBench(26f, 44.8f, 8f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2f); hFists(f) },
    arrow = "wrN" to 4f, shadow = floatArrayOf(28f, 57f, 13f, 1.5f))

private fun hscEzcurl(): HScene {
    val base = hscBbcurl()
    return base.copy(
        b = base.b.copy(faN = 128f, faF = 128f),
        gear = { f, _ -> hBarEnd(f.armN.eff, 2.3f); hFists(f) })
}

private fun hscSpidercurl(): HScene = HScene(false, "bi",
    HPose(px = 21.5f, py = 42.5f, to = 54f, hd = -12f,
        akN = Offset(13.5f, 53.6f), ftN = 0f, akF = Offset(15.5f, 53.2f), ftF = 0f,
        shN = 4f, faN = 4f, shF = 4f, faF = 4f),
    HPose(px = 21.5f, py = 42.5f, to = 54f, hd = -12f,
        akN = Offset(13.5f, 53.6f), ftN = 0f, akF = Offset(15.5f, 53.2f), ftF = 0f,
        shN = 4f, faN = 115f, shF = 4f, faF = 115f),
    bg = {
        hFloor(57f)
        hCap2(Offset(18f, 46f), Offset(31f, 33.5f), 3.8f, HGear, HGearE)
        drawLine(HGearE, Offset(21f, 56.8f), Offset(22.5f, 47.5f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(28f, 56.8f), Offset(28.5f, 39f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.1f); hFists(f) },
    arrow = "wrN" to 3f, shadow = floatArrayOf(24f, 57f, 14f, 1.6f))

private fun hscCablehammer(): HScene {
    val base = hscCablecurl()
    return base.copy(gear = { f, _ ->
        hCable(listOf(Offset(49.5f, 52.5f), f.armN.eff))
        hRope(f.armN.eff)
        hFists(f)
    })
}

private fun hscMachinecurl(): HScene {
    val base = hscPreacher()
    return base.copy(gear = { f, _ ->
        val wn = f.armN.eff
        drawLine(HGearE, wn, Offset(43f, 37f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        hHandle(wn, 2f)
        hFists(f)
    })
}

private fun hscReversecurl(): HScene {
    val base = hscBbcurl()
    return base.copy(mus = "forearm",
        b = base.b.copy(faN = 126f, faF = 126f),
        gear = { f, _ -> hBarEnd(f.armN.eff, 2.4f); hFists(f) })
}

private fun hscCurl21s(): HScene {
    val base = hscBbcurl()
    return base.copy(b = base.b.copy(to = 0f, faN = 75f, faF = 75f))
}



// ============================ ESCENAS: TRÍCEPS ============================
private fun hscSkull(): HScene = HScene(false, "tri",
    HPose(px = 33f, py = 38f, to = -90f, hd = 4f,
        shN = 176f, faN = 174f, shF = 176f, faF = 174f,
        akN = Offset(43f, 53.2f), kbN = 120f, ftN = 62f, akF = Offset(45.5f, 52.8f), kbF = 120f, ftF = 62f),
    HPose(px = 33f, py = 38f, to = -90f, hd = 4f,
        shN = 176f, faN = -55f, shF = 176f, faF = -55f,
        akN = Offset(43f, 53.2f), kbN = 120f, ftN = 62f, akF = Offset(45.5f, 52.8f), kbF = 120f, ftF = 62f),
    bg = { hFloor(57f); hBench(27f, 41.5f, 14f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.6f); hFists(f) },
    arrow = "wrN" to -4f, shadow = floatArrayOf(30f, 57f, 16f, 1.7f))

private fun hscPushdown(): HScene = HScene(false, "tri",
    HPose(px = 27f, py = 34.5f, to = 14f, hd = 6f,
        akN = Offset(29.5f, 53.8f), ftN = 0f, akF = Offset(27f, 53.8f), ftF = 0f,
        wrN = Offset(33f, 27f), ebN = -70f, wrF = Offset(32.2f, 26.7f), ebF = -70f),
    HPose(px = 27f, py = 34.5f, to = 12f, hd = 4f,
        akN = Offset(29.5f, 53.8f), ftN = 0f, akF = Offset(27f, 53.8f), ftF = 0f,
        wrN = Offset(34.5f, 40.5f), ebN = -70f, wrF = Offset(33.7f, 40.2f), ebF = -70f),
    bg = { hFloor(57f); hTower(45f, 8f, 57f); hPulley(Offset(42.5f, 9.5f)) },
    gear = { f, _ ->
        val wn = f.armN.eff
        hCable(listOf(Offset(42.5f, 9.5f), wn + Offset(0.4f, -0.6f)))
        hHandle(wn, 2.6f)
        hFists(f)
    },
    arrow = "wrN" to 2.5f, shadow = floatArrayOf(28f, 57f, 11f, 1.5f))

private fun hscOverheadtri(): HScene = HScene(false, "tri",
    HPose(px = 31f, py = 34f, to = 12f, hd = 0f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(31f, 53.3f), ftF = 0f,
        shN = 170f, faN = -40f, shF = 170f, faF = -40f),
    HPose(px = 31f, py = 34f, to = 12f, hd = 0f,
        akN = Offset(33f, 53.6f), ftN = 0f, akF = Offset(31f, 53.3f), ftF = 0f,
        shN = 170f, faN = 155f, shF = 170f, faF = 155f),
    bg = { hFloor(57f); hTower(8f, 20f, 57f); hPulley(Offset(9.5f, 26f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(9.5f, 26f), f.armN.eff))
        hRope(f.armN.eff)
        hFists(f)
    },
    arrow = "wrN" to 4f, shadow = floatArrayOf(31f, 57f, 11f, 1.5f))

private fun hscClosegrip(): HScene {
    val base = hscBench()
    return base.copy(mus = "tri",
        a = base.a.copy(wrN = Offset(20f, 34.5f), wrF = Offset(20f, 34.5f), ebN = 20f, ebF = 20f),
        b = base.b.copy(wrN = Offset(16f, 22.5f), wrF = Offset(16f, 22.5f), ebN = 20f, ebF = 20f),
        gear = { f, _ -> hBarEnd(f.armN.eff, 2.7f); hFists(f) })
}

private fun hscBenchdip(): HScene = HScene(false, "tri",
    HPose(px = 27f, py = 42f, to = -12f, hd = 0f,
        wrN = Offset(21.5f, 40.5f), ebN = -110f, wrF = Offset(20.7f, 40.9f), ebF = -110f,
        akN = Offset(42f, 53f), ftN = -25f, akF = Offset(43.5f, 52.7f), ftF = -25f),
    HPose(px = 26f, py = 47.5f, to = -8f, hd = 0f,
        wrN = Offset(21.5f, 40.5f), ebN = -110f, wrF = Offset(20.7f, 40.9f), ebF = -110f,
        akN = Offset(42f, 53f), ftN = -25f, akF = Offset(43.5f, 52.7f), ftF = -25f),
    bg = { hFloor(57f); hBench(14f, 42f, 8f) },
    gear = { f, _ -> hFists(f) },
    arrow = "hip" to 0f, shadow = floatArrayOf(30f, 57f, 15f, 1.6f))

private fun hscRopepushdown(): HScene {
    val base = hscPushdown()
    return base.copy(
        b = base.b.copy(wrN = Offset(35f, 41.5f), wrF = Offset(34.2f, 41.2f)),
        gear = { f, _ ->
            val wn = f.armN.eff
            hCable(listOf(Offset(42.5f, 9.5f), wn + Offset(0.4f, -0.6f)))
            hRope(wn)
            hFists(f)
        })
}

private fun hscOverheaddb(): HScene = HScene(false, "tri",
    HPose(px = 31f, py = 34f, to = 6f, hd = 0f,
        akN = Offset(32.5f, 53.6f), ftN = 0f, akF = Offset(30.5f, 53.3f), ftF = 0f,
        shN = 172f, faN = -35f, shF = 172f, faF = -35f),
    HPose(px = 31f, py = 34f, to = 6f, hd = 0f,
        akN = Offset(32.5f, 53.6f), ftN = 0f, akF = Offset(30.5f, 53.3f), ftF = 0f,
        shN = 172f, faN = 160f, shF = 172f, faF = 160f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 2.4f); hFists(f) },
    arrow = "wrN" to 4f, shadow = floatArrayOf(31f, 57f, 11f, 1.5f))

private fun hscKickbacktri(): HScene = HScene(false, "tri",
    HPose(px = 26f, py = 38f, to = 48f, hd = -18f,
        akN = Offset(29.5f, 53.6f), ftN = 0f, akF = Offset(31f, 53.3f), ftF = 0f,
        shN = -122f, faN = -10f, wrF = Offset(29.5f, 44f), ebF = 35f),
    HPose(px = 26f, py = 38f, to = 48f, hd = -18f,
        akN = Offset(29.5f, 53.6f), ftN = 0f, akF = Offset(31f, 53.3f), ftF = 0f,
        shN = -122f, faN = -115f, wrF = Offset(29.5f, 44f), ebF = 35f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hBarEnd(f.armN.eff, 1.9f); hFists(f) },
    arrow = "wrN" to -5f, shadow = floatArrayOf(28f, 57f, 12f, 1.5f))

private fun hscMachinedip(): HScene = HScene(false, "tri",
    HPose(px = 25f, py = 40f, to = 0f, hd = 0f,
        akN = Offset(35f, 53.5f), ftN = 0f, akF = Offset(33f, 53.2f), ftF = 0f,
        wrN = Offset(31f, 30f), ebN = -140f, wrF = Offset(30.2f, 30.5f), ebF = -140f),
    HPose(px = 25f, py = 40f, to = 0f, hd = 0f,
        akN = Offset(35f, 53.5f), ftN = 0f, akF = Offset(33f, 53.2f), ftF = 0f,
        wrN = Offset(32f, 38.5f), ebN = -140f, wrF = Offset(31.2f, 39f), ebF = -140f),
    bg = {
        hFloor(57f)
        hCap2(Offset(20f, 43.5f), Offset(30f, 43.5f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 45f), Offset(25f, 56.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        hCap2(Offset(20.4f, 25.5f), Offset(19.8f, 41f), 3.4f, HGear, HGearE)
    },
    gear = { f, _ ->
        val wn = f.armN.eff
        drawLine(HGearE, wn, Offset(41f, 24f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        hHandle(wn, 2.2f)
        hFists(f)
    },
    arrow = "wrN" to 2f, shadow = floatArrayOf(27f, 57f, 12f, 1.5f))

private fun hscDiamondpushup(): HScene {
    val base = hscPushup()
    return base.copy(mus = "tri",
        a = base.a.copy(wrN = Offset(21.5f, 54.6f), wrF = Offset(20.9f, 54.4f), ebN = 100f, ebF = 100f),
        b = base.b.copy(wrN = Offset(21.5f, 54.6f), wrF = Offset(20.9f, 54.4f), ebN = 100f, ebF = 100f))
}

private fun hscOnearmpushdown(): HScene {
    val base = hscPushdown()
    return base.copy(
        a = base.a.copy(wrF = Offset(24.5f, 37.5f), ebF = -60f),
        b = base.b.copy(wrF = Offset(24.5f, 37.5f), ebF = -60f),
        gear = { f, _ ->
            val wn = f.armN.eff
            hCable(listOf(Offset(42.5f, 9.5f), wn + Offset(0.4f, -0.6f)))
            hHandle(wn, 1.8f)
            hFists(f)
        })
}



private fun hscDbskull(): HScene {
    val base = hscSkull()
    return base.copy(gear = { f, _ ->
        hBarEnd(f.armF.eff, 2.2f); hBarEnd(f.armN.eff, 2.2f)
        hFists(f)
    })
}

// ============================ ESCENAS: CORE ============================
private fun hscPlank(): HScene = HScene(false, "abs",
    HPose(px = 39f, py = 46.3f, to = -86f, hd = -16f,
        shN = -18f, faN = -90f, shF = -15f, faF = -88f,
        hpN = 74f, snN = 71f, ftN = 62f, hpF = 74f, snF = 71f, ftF = 62f),
    HPose(px = 39f, py = 45.3f, to = -86f, hd = -16f,
        shN = -18f, faN = -90f, shF = -15f, faF = -88f,
        hpN = 76f, snN = 72f, ftN = 62f, hpF = 76f, snF = 72f, ftF = 62f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = null, shadow = floatArrayOf(35f, 57f, 19f, 1.6f))

private fun hscCrunch(): HScene = HScene(false, "abs",
    HPose(px = 35f, py = 51.5f, to = -90f, tb = 0f, hd = 8f,
        akN = Offset(46f, 53.3f), kbN = 165f, ftN = 30f, akF = Offset(48f, 53f), kbF = 165f, ftF = 30f,
        wrN = Offset(13.5f, 49.5f), ebN = 180f, wrF = Offset(12.9f, 49.9f), ebF = 180f),
    HPose(px = 35f, py = 51.5f, to = -90f, tb = 46f, hd = 14f,
        akN = Offset(46f, 53.3f), kbN = 165f, ftN = 30f, akF = Offset(48f, 53f), kbF = 165f, ftF = 30f,
        wrN = Offset(18.5f, 41.5f), ebN = 180f, wrF = Offset(17.9f, 41.9f), ebF = 180f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "head" to -4f, shadow = floatArrayOf(33f, 57f, 18f, 1.6f))

private fun hscSitup(): HScene = HScene(false, "abs",
    HPose(px = 33f, py = 51.5f, to = -90f, hd = 6f,
        akN = Offset(44.5f, 53.2f), kbN = 165f, ftN = 30f, akF = Offset(46.5f, 52.9f), kbF = 165f, ftF = 30f,
        wrN = Offset(11f, 49.5f), ebN = 180f, wrF = Offset(10.4f, 49.9f), ebF = 180f),
    HPose(px = 33f, py = 51.5f, to = -16f, hd = 4f,
        akN = Offset(44.5f, 53.2f), kbN = 165f, ftN = 30f, akF = Offset(46.5f, 52.9f), kbF = 165f, ftF = 30f,
        wrN = Offset(25f, 31.5f), ebN = 180f, wrF = Offset(24.4f, 31.9f), ebF = 180f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "head" to -8f, shadow = floatArrayOf(33f, 57f, 18f, 1.6f))

private fun hscCablecrunch(): HScene = HScene(false, "abs",
    HPose(px = 28f, py = 44.5f, to = 22f, tb = 6f, hd = -10f,
        akN = Offset(21.5f, 54.8f), kbN = 0f, ftN = 155f, akF = Offset(23.5f, 54.5f), kbF = 0f, ftF = 155f,
        wrN = Offset(38.5f, 26.5f), ebN = 90f, wrF = Offset(37.9f, 27f), ebF = 90f),
    HPose(px = 28f, py = 44.5f, to = 26f, tb = 52f, hd = -10f,
        akN = Offset(21.5f, 54.8f), kbN = 0f, ftN = 155f, akF = Offset(23.5f, 54.5f), kbF = 0f, ftF = 155f,
        wrN = Offset(44.5f, 36f), ebN = 90f, wrF = Offset(43.9f, 36.5f), ebF = 90f),
    bg = { hFloor(57f); hTower(50f, 8f, 57f); hPulley(Offset(48.5f, 11.5f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(48.5f, 11.5f), f.armN.eff))
        hRope(f.armN.eff)
        hFists(f)
    },
    arrow = "head" to -6f, shadow = floatArrayOf(27f, 57f, 13f, 1.5f))

private fun hscRussiantwist(): HScene = HScene(false, "obl",
    HPose(px = 30f, py = 49f, to = -42f, hd = 6f,
        akN = Offset(42f, 45.5f), kbN = 165f, ftN = -30f, akF = Offset(43.5f, 46f), kbF = 165f, ftF = -30f,
        wrN = Offset(40.5f, 32.5f), ebN = -30f, wrF = Offset(39.9f, 33f), ebF = -30f),
    HPose(px = 30f, py = 49f, to = -42f, hd = 6f,
        akN = Offset(42f, 45.5f), kbN = 165f, ftN = -30f, akF = Offset(43.5f, 46f), kbF = 165f, ftF = -30f,
        wrN = Offset(27.5f, 44f), ebN = -30f, wrF = Offset(26.9f, 44.5f), ebF = -30f),
    bg = { hFloor(57f) },
    gear = { f, _ -> hDbSide(f.armN.eff, 90f, 1.5f); hFists(f) },
    arrow = "wrN" to 5f, shadow = floatArrayOf(33f, 57f, 14f, 1.5f))

private fun hscLegraise(): HScene = HScene(false, "abs",
    HPose(px = 30.5f, py = 41.2f, to = 4f, hd = 0f,
        wrN = Offset(31.8f, 8.6f), ebN = 90f, wrF = Offset(30.8f, 8.8f), ebF = 90f,
        akN = Offset(34f, 54.5f), kbN = 90f, ftN = 80f, akF = Offset(33f, 54.2f), kbF = 90f, ftF = 80f),
    HPose(px = 30.5f, py = 41.2f, to = -6f, hd = 0f,
        wrN = Offset(31.8f, 8.6f), ebN = 90f, wrF = Offset(30.8f, 8.8f), ebF = 90f,
        akN = Offset(45f, 33f), kbN = 90f, ftN = 15f, akF = Offset(44f, 32.7f), kbF = 90f, ftF = 15f),
    bg = {
        drawLine(HGearE, Offset(31.3f, 1.5f), Offset(31.3f, 6.8f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawCircle(HGearE, 2.1f, Offset(31.3f, 8f)); drawCircle(HMov, 1.5f, Offset(31.3f, 8f))
    },
    gear = { f, _ -> hFists(f, far = true) },
    arrow = "akN" to -8f, arc = listOf("akN", "akF"), shadow = floatArrayOf(31f, 57f, 9f, 1.2f))

private fun hscAbwheel(): HScene = HScene(false, "abs",
    HPose(px = 23f, py = 45f, to = 62f, hd = -24f,
        akN = Offset(16f, 54.6f), kbN = 0f, ftN = 155f, akF = Offset(18f, 54.3f), kbF = 0f, ftF = 155f,
        wrN = Offset(36.5f, 53.3f), ebN = 0f, wrF = Offset(35.9f, 53.6f), ebF = 0f),
    HPose(px = 29f, py = 49.5f, to = 84f, hd = -30f,
        akN = Offset(16f, 54.6f), kbN = 0f, ftN = 155f, akF = Offset(18f, 54.3f), kbF = 0f, ftF = 155f,
        wrN = Offset(55.5f, 53.6f), ebN = 0f, wrF = Offset(54.9f, 53.9f), ebF = 0f),
    bg = { hFloor(57f) },
    gear = { f, _ ->
        hWheel(Offset(f.armN.eff.x + 0.4f, 54f))
        hFists(f)
    },
    arrow = "wrN" to 3f, shadow = floatArrayOf(30f, 57f, 16f, 1.5f))

private fun hscMachinecrunch(): HScene = HScene(false, "abs",
    HPose(px = 25f, py = 40f, to = -6f, tb = 4f, hd = -6f,
        akN = Offset(35f, 53.5f), ftN = 0f, akF = Offset(33f, 53.2f), ftF = 0f,
        wrN = Offset(29f, 25f), ebN = 90f, wrF = Offset(28.2f, 25.5f), ebF = 90f),
    HPose(px = 25f, py = 40f, to = 2f, tb = 48f, hd = -6f,
        akN = Offset(35f, 53.5f), ftN = 0f, akF = Offset(33f, 53.2f), ftF = 0f,
        wrN = Offset(36.5f, 28.5f), ebN = 90f, wrF = Offset(35.7f, 29f), ebF = 90f),
    bg = {
        hFloor(57f)
        hCap2(Offset(20f, 43.5f), Offset(30f, 43.5f), 3f, HGear, HGearE)
        drawLine(HGearE, Offset(25f, 45f), Offset(25f, 56.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        hCap2(Offset(20f, 26.5f), Offset(19.4f, 41f), 3.4f, HGear, HGearE)
    },
    gear = { f, _ ->
        val c = f.sh + f.front * 3.2f
        hCap2(c, c + Offset(0.9f, 4.6f), 2.1f, HMov, HMovE)
        hFists(f)
    },
    arrow = "head" to -6f, shadow = floatArrayOf(27f, 57f, 12f, 1.5f))

private fun hscWoodchopper(): HScene = HScene(true, "obl",
    HPose(px = 31f, py = 37.5f, to = 9f, hd = 0f,
        akN = Offset(40f, 53.4f), kbN = 90f, ftN = 0f, akF = Offset(24f, 53.4f), kbF = -90f, ftF = 180f,
        wrN = Offset(43f, 20f), ebN = 0f, wrF = Offset(41.5f, 20.5f), ebF = 0f),
    HPose(px = 31f, py = 37.5f, to = -11f, hd = 0f,
        akN = Offset(40f, 53.4f), kbN = 90f, ftN = 0f, akF = Offset(24f, 53.4f), kbF = -90f, ftF = 180f,
        wrN = Offset(18f, 42f), ebN = 0f, wrF = Offset(16.5f, 42.5f), ebF = 0f),
    bg = { hFloor(57f); hTower(56f, 10f, 57f); hPulley(Offset(54.5f, 13f)) },
    gear = { f, _ ->
        hCable(listOf(Offset(54.5f, 13f), f.armN.eff))
        hHandle(f.armN.eff, 2.2f)
        hFists(f, far = true)
    },
    arrow = "wrN" to -7f, shadow = floatArrayOf(32f, 57f, 13f, 1.5f))

private fun hscMountainclimber(): HScene = HScene(false, "abs",
    HPose(px = 36f, py = 42f, to = -78f, hd = -14f,
        wrN = Offset(18.5f, 54.4f), ebN = 90f, wrF = Offset(17.6f, 54.1f), ebF = 90f,
        akN = Offset(26f, 49.5f), kbN = -170f, ftN = 80f,
        akF = Offset(52.5f, 52.5f), kbF = -180f, ftF = 62f),
    HPose(px = 36f, py = 42.3f, to = -78f, hd = -14f,
        wrN = Offset(18.5f, 54.4f), ebN = 90f, wrF = Offset(17.6f, 54.1f), ebF = 90f,
        akN = Offset(52.5f, 52.8f), kbN = -180f, ftN = 62f,
        akF = Offset(26f, 49.8f), kbF = -170f, ftF = 80f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "akN" to 6f, shadow = floatArrayOf(35f, 57f, 19f, 1.6f))

private fun hscBicyclecrunch(): HScene = HScene(false, "obl",
    HPose(px = 32f, py = 50.5f, to = -88f, tb = 34f, hd = 10f,
        wrN = Offset(15f, 45f), ebN = 180f, wrF = Offset(14.4f, 45.4f), ebF = 180f,
        akN = Offset(38f, 44f), kbN = -160f, ftN = -30f,
        akF = Offset(50.5f, 47f), kbF = -175f, ftF = 20f),
    HPose(px = 32f, py = 50.5f, to = -88f, tb = 34f, hd = 10f,
        wrN = Offset(15f, 45f), ebN = 180f, wrF = Offset(14.4f, 45.4f), ebF = 180f,
        akN = Offset(51f, 47.5f), kbN = -175f, ftN = 20f,
        akF = Offset(37.5f, 44.5f), kbF = -160f, ftF = -30f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = "akN" to 5f, shadow = floatArrayOf(33f, 57f, 17f, 1.6f))

private fun hscSideplank(): HScene = HScene(false, "obl",
    HPose(px = 33f, py = 49.5f, to = -78f, hd = 70f,
        shN = -2f, faN = 88f, shF = -178f, faF = -175f,
        akN = Offset(49f, 53.5f), ftN = 55f, akF = Offset(48f, 53.1f), ftF = 55f),
    HPose(px = 33f, py = 47.8f, to = -78f, hd = 70f,
        shN = -2f, faN = 88f, shF = -178f, faF = -175f,
        akN = Offset(49f, 53.5f), ftN = 55f, akF = Offset(48f, 53.1f), ftF = 55f),
    bg = { hFloor(57f) },
    gear = { _, _ -> },
    arrow = null, shadow = floatArrayOf(33f, 57f, 18f, 1.6f))



private fun hscDeclinesitup(): HScene = HScene(false, "abs",
    HPose(px = 33f, py = 45.5f, to = -111f, hd = 14f,
        akN = Offset(42f, 40f), kbN = 120f, ftN = 30f, akF = Offset(43.5f, 39.5f), kbF = 120f, ftF = 30f,
        wrN = Offset(16f, 42f), ebN = 180f, wrF = Offset(15.4f, 42.4f), ebF = 180f),
    HPose(px = 33f, py = 45.5f, to = -20f, hd = 4f,
        akN = Offset(42f, 40f), kbN = 120f, ftN = 30f, akF = Offset(43.5f, 39.5f), kbF = 120f, ftF = 30f,
        wrN = Offset(23.5f, 26.5f), ebN = 180f, wrF = Offset(22.9f, 27f), ebF = 180f),
    bg = {
        hFloor(57f)
        hCap2(Offset(14f, 52f), Offset(40f, 42.5f), 3.4f, HGear, HGearE)
        drawLine(HGearE, Offset(20f, 56.8f), Offset(20f, 50f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(HGearE, Offset(37f, 56.8f), Offset(37f, 44f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        hCap2(Offset(43.5f, 37f), Offset(46.5f, 37f), 2.6f, HMov, HMovE)
    },
    gear = { _, _ -> },
    arrow = "head" to -8f, shadow = floatArrayOf(28f, 57f, 16f, 1.6f))

// ============================ REGISTRO ============================
private val H_BUILDERS: Map<String, () -> HScene> = mapOf(
    "bench" to ::hscBench, "incline" to ::hscIncline, "declinebench" to ::hscDeclinebench,
    "dbpress" to ::hscDbpress, "machinepress" to ::hscMachinepress, "pecdeck" to ::hscPecdeck,
    "cablefly" to ::hscCablefly, "dips" to ::hscDips, "pushup" to ::hscPushup,
    "smithbench" to ::hscSmithbench, "inclinedb" to ::hscInclinedb, "dbfly" to ::hscDbfly,
    "lowcablefly" to ::hscLowcablefly, "crossover" to ::hscCrossover,
    "inclinemachine" to ::hscInclinemachine, "pullover" to ::hscPullover, "declinedb" to ::hscDeclinedb,
    "pullup" to ::hscPullup, "assistpullup" to ::hscAssistpullup, "bbrow" to ::hscBbrow,
    "tbarrow" to ::hscTbarrow, "latpulldown" to ::hscLatpulldown, "cablerow" to ::hscCablerow,
    "machinerow" to ::hscMachinerow, "dbrow" to ::hscDbrow, "deadlift" to ::hscDeadlift,
    "backext" to ::hscBackext, "chinup" to ::hscChinup, "straightarm" to ::hscStraightarm,
    "rackpull" to ::hscRackpull, "invrow" to ::hscInvrow, "pendlayrow" to ::hscPendlayrow,
    "chestrow" to ::hscChestrow, "closegrippulldown" to ::hscClosegrippulldown, "trapbardeadlift" to ::hscTrapbardeadlift,
    "renegaderow" to ::hscRenegaderow,
    "squat" to ::hscSquat, "frontsquat" to ::hscFrontsquat, "smithsquat" to ::hscSmithsquat,
    "hacksquat" to ::hscHacksquat, "legpress" to ::hscLegpress, "bulgarian" to ::hscBulgarian,
    "lunge" to ::hscLunge, "legext" to ::hscLegext, "legcurl" to ::hscLegcurl,
    "rdl" to ::hscRdl, "calf" to ::hscCalf, "seatedcalf" to ::hscSeatedcalf,
    "sumodeadlift" to ::hscSumodeadlift, "gobletsquat" to ::hscGobletsquat, "stepup" to ::hscStepup,
    "goodmorning" to ::hscGoodmorning, "walkinglunge" to ::hscWalkinglunge,
    "presscalf" to ::hscPresscalf, "boxsquat" to ::hscBoxsquat, "pistolsquat" to ::hscPistolsquat, "seatedlegcurl" to ::hscSeatedlegcurl,
    "stiffdeadlift" to ::hscStiffdeadlift, "singlelegrdl" to ::hscSinglelegrdl,
    "reverselunge" to ::hscReverselunge, "wallsit" to ::hscWallsit,
    "jumpsquat" to ::hscJumpsquat,
    "hipthrust" to ::hscHipthrust, "kickback" to ::hscKickback, "abduction" to ::hscAbduction,
    "adduction" to ::hscAdduction, "glutebridge" to ::hscGlutebridge,
    "sumosquat" to ::hscSumosquat,
    "pullthrough" to ::hscPullthrough, "frogpump" to ::hscFrogpump,
    "singlehipthrust" to ::hscSinglehipthrust, "curtsylunge" to ::hscCurtsylunge,
    "lateralwalk" to ::hscLateralwalk,
    "ohp" to ::hscOhp, "seateddb" to ::hscSeateddb, "arnold" to ::hscArnold,
    "machinesp" to ::hscMachinesp, "lateral" to ::hscLateral, "cablelateral" to ::hscCablelateral,
    "frontraise" to ::hscFrontraise, "reversefly" to ::hscReversefly, "facepull" to ::hscFacepull,
    "shrug" to ::hscShrug, "uprightrow" to ::hscUprightrow, "dbshrug" to ::hscDbshrug,
    "landminepress" to ::hscLandminepress, "lateralmachine" to ::hscLateralmachine,
    "reversepec" to ::hscReversepec, "pushpress" to ::hscPushpress, "smithpress" to ::hscSmithpress,
    "dbuprightrow" to ::hscDbuprightrow,
    "bandpullapart" to ::hscBandpullapart, "bbcurl" to ::hscBbcurl, "dbcurl" to ::hscDbcurl, "hammer" to ::hscHammer,
    "inclinecurl" to ::hscInclinecurl, "preacher" to ::hscPreacher, "cablecurl" to ::hscCablecurl,
    "concentration" to ::hscConcentration, "ezcurl" to ::hscEzcurl, "spidercurl" to ::hscSpidercurl,
    "cablehammer" to ::hscCablehammer, "machinecurl" to ::hscMachinecurl,
    "reversecurl" to ::hscReversecurl, "curl21s" to ::hscCurl21s, "skull" to ::hscSkull, "pushdown" to ::hscPushdown, "overheadtri" to ::hscOverheadtri,
    "closegrip" to ::hscClosegrip, "benchdip" to ::hscBenchdip, "ropepushdown" to ::hscRopepushdown,
    "overheaddb" to ::hscOverheaddb, "kickbacktri" to ::hscKickbacktri, "machinedip" to ::hscMachinedip,
    "diamondpushup" to ::hscDiamondpushup, "onearmpushdown" to ::hscOnearmpushdown,
    "dbskull" to ::hscDbskull, "plank" to ::hscPlank, "crunch" to ::hscCrunch, "situp" to ::hscSitup,
    "cablecrunch" to ::hscCablecrunch, "russiantwist" to ::hscRussiantwist, "legraise" to ::hscLegraise,
    "abwheel" to ::hscAbwheel, "machinecrunch" to ::hscMachinecrunch,
    "declinesitup" to ::hscDeclinesitup, "woodchopper" to ::hscWoodchopper,
    "sideplank" to ::hscSideplank, "mountainclimber" to ::hscMountainclimber,
    "bicyclecrunch" to ::hscBicyclecrunch
)

private val hSceneCache = HashMap<String, HScene?>()

/** Escena del ejercicio, o null si no la hay (personalizados "c:"). */
internal fun hevySceneFor(exercise: String): HScene? =
    hSceneCache.getOrPut(exercise) { H_BUILDERS[exercise]?.invoke() }
