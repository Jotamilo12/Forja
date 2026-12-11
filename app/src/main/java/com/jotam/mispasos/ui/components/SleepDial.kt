package com.jotam.mispasos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Color de la hora de acostarse (noche) y de despertar (amanecer). */
val SleepBedColor = Color(0xFF7C6BE8)
val SleepWakeColor = Color(0xFFE8A23C)

private const val DAY_MIN = 1440
private const val SNAP_MIN = 5
private const val MIN_SLEEP_MIN = 3 * 60
private const val MAX_SLEEP_MIN = 13 * 60

/** Minutos que se tarda en conciliar el sueño; el primer ciclo empieza después. */
private const val FALL_ASLEEP_MIN = 15
private const val CYCLE_MIN = 90

private val RingWidth = 30.dp
private val HandleRadius = 17.dp

/** Duración de una noche que empieza a [bed] y termina a [wake], en minutos. */
fun sleepDuration(bed: Int, wake: Int): Int = ((wake - bed) % DAY_MIN + DAY_MIN) % DAY_MIN

/** Ángulo de Canvas (0° = las 3 en punto) para una hora del día. */
private fun angleOf(minute: Int): Float = minute / DAY_MIN.toFloat() * 360f - 90f

/** Hora del día del punto [p] respecto al centro [c], ajustada a 5 minutos. */
private fun minuteOf(p: Offset, c: Offset): Int {
    val deg = Math.toDegrees(atan2((p.y - c.y).toDouble(), (p.x - c.x).toDouble())).toFloat() + 90f
    val norm = ((deg % 360f) + 360f) % 360f
    return ((norm / 360f * DAY_MIN).roundToInt() / SNAP_MIN * SNAP_MIN) % DAY_MIN
}

/** Distancia entre dos horas del día por el camino más corto (0..720 min). */
private fun circDist(a: Int, b: Int): Int {
    val d = ((a - b) % DAY_MIN + DAY_MIN) % DAY_MIN
    return minOf(d, DAY_MIN - d)
}

/** Punto sobre el aro para una hora del día. */
private fun pointOn(c: Offset, r: Float, minute: Int): Offset {
    val rad = Math.toRadians(angleOf(minute).toDouble())
    return Offset(c.x + r * cos(rad).toFloat(), c.y + r * sin(rad).toFloat())
}

/**
 * Reloj de 24 horas para elegir el horario de sueño arrastrando la luna
 * (acostarse) y el sol (despertar). La medianoche está arriba y las horas
 * avanzan en el sentido del reloj, así que la franja de sueño se dibuja
 * cruzando la parte alta: de un vistazo se ve cuánto y cuándo duermes.
 *
 * El disco lleva su propio estado mientras hay un dedo encima, para no
 * escribir en preferencias en cada píxel: avisa de cada movimiento con
 * `committed = false` (para que la pantalla actualice los números en vivo) y
 * solo al soltar manda `committed = true`, que es cuando toca guardar.
 * Las marcas claras sobre la franja son los ciclos de 90 minutos.
 */
@Composable
fun SleepDial(
    bedMin: Int,
    wakeMin: Int,
    modifier: Modifier = Modifier,
    onChange: (bed: Int, wake: Int, committed: Boolean) -> Unit,
    center: @Composable () -> Unit
) {
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val ink = Color(0xFFFFF6E0)
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()
    val haptic = LocalHapticFeedback.current

    // Estado propio del arrastre. Se resincroniza con el de fuera (detección
    // automática, edición por teclado) solo cuando no hay un dedo encima.
    val bed = remember { mutableIntStateOf(bedMin) }
    val wake = remember { mutableIntStateOf(wakeMin) }
    val dragging = remember { mutableStateOf(false) }
    LaunchedEffect(bedMin, wakeMin) {
        if (!dragging.value) {
            bed.intValue = bedMin
            wake.intValue = wakeMin
        }
    }
    val change = rememberUpdatedState(onChange)

    // La franja se dibuja creciendo desde la hora de acostarse al entrar
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }

    /** Mueve el asa [isBed] a [m] si la noche resultante sigue siendo plausible. */
    fun move(isBed: Boolean, m: Int) {
        val dur = if (isBed) sleepDuration(m, wake.intValue) else sleepDuration(bed.intValue, m)
        if (dur < MIN_SLEEP_MIN || dur > MAX_SLEEP_MIN) return
        val old = if (isBed) bed.intValue else wake.intValue
        if (m == old) return
        if (isBed) bed.intValue = m else wake.intValue = m
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        change.value(bed.intValue, wake.intValue, false)
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    var isBed = true
                    detectDragGestures(
                        onDragStart = { p ->
                            val m = minuteOf(p, c)
                            isBed = circDist(m, bed.intValue) <= circDist(m, wake.intValue)
                            dragging.value = true
                        },
                        onDragEnd = {
                            dragging.value = false
                            change.value(bed.intValue, wake.intValue, true)
                        },
                        onDragCancel = { dragging.value = false },
                        onDrag = { ch, _ ->
                            ch.consume()
                            move(isBed, minuteOf(ch.position, c))
                        }
                    )
                }
                .pointerInput(Unit) {
                    // Tocar un punto del aro lleva hasta ahí el asa más cercana
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val ring = RingWidth.toPx()
                    val r = (minOf(size.width, size.height) - ring) / 2f - 5.dp.toPx()
                    detectTapGestures { p ->
                        val d = hypot(p.x - c.x, p.y - c.y)
                        if (d < r - ring || d > r + ring) return@detectTapGestures
                        val m = minuteOf(p, c)
                        val toBed = circDist(m, bed.intValue) <= circDist(m, wake.intValue)
                        move(toBed, m)
                        change.value(bed.intValue, wake.intValue, true)
                    }
                }
        ) {
            val ring = RingWidth.toPx()
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = (size.minDimension - ring) / 2f - 5.dp.toPx()
            val topLeft = Offset(c.x - r, c.y - r)
            val arcSize = Size(r * 2, r * 2)

            // Aro base
            drawCircle(track, r, c, style = Stroke(ring))

            // Marcas de las horas, por dentro del aro
            val tickOuter = r - ring / 2 - 5.dp.toPx()
            for (h in 0 until 24) {
                val major = h % 6 == 0
                val rad = Math.toRadians(angleOf(h * 60).toDouble())
                val len = if (major) 9.dp.toPx() else 4.dp.toPx()
                drawLine(
                    color = tickColor.copy(alpha = if (major) 0.55f else 0.25f),
                    start = Offset(
                        c.x + tickOuter * cos(rad).toFloat(),
                        c.y + tickOuter * sin(rad).toFloat()
                    ),
                    end = Offset(
                        c.x + (tickOuter - len) * cos(rad).toFloat(),
                        c.y + (tickOuter - len) * sin(rad).toFloat()
                    ),
                    strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Etiquetas 0 · 6 · 12 · 18
            val labelR = tickOuter - 22.dp.toPx()
            listOf(0, 6, 12, 18).forEach { h ->
                val rad = Math.toRadians(angleOf(h * 60).toDouble())
                val m = textMeasurer.measure(
                    AnnotatedString(h.toString().padStart(2, '0')), labelStyle
                )
                drawText(
                    textLayoutResult = m,
                    color = tickColor,
                    topLeft = Offset(
                        c.x + labelR * cos(rad).toFloat() - m.size.width / 2f,
                        c.y + labelR * sin(rad).toFloat() - m.size.height / 2f
                    )
                )
            }

            // La franja de sueño, degradada de la noche al amanecer
            val dur = sleepDuration(bed.intValue, wake.intValue)
            val fullSweep = dur / DAY_MIN.toFloat() * 360f
            val sweep = fullSweep * grow.value
            val start = angleOf(bed.intValue)
            val segments = 48
            for (i in 0 until segments) {
                val f = i / segments.toFloat()
                val extra = if (i == segments - 1) 0f else 0.8f
                drawArc(
                    color = lerp(SleepBedColor, SleepWakeColor, f + 0.5f / segments),
                    startAngle = start + sweep * f,
                    sweepAngle = sweep / segments + extra,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(ring)
                )
            }

            // Ciclos de 90 min: dónde caería cada final de ciclo
            if (grow.value > 0.95f) {
                var t = FALL_ASLEEP_MIN + CYCLE_MIN
                while (t < dur) {
                    val rad = Math.toRadians(angleOf((bed.intValue + t) % DAY_MIN).toDouble())
                    val inner = r - ring / 2 + 3.dp.toPx()
                    val outer = r + ring / 2 - 3.dp.toPx()
                    drawLine(
                        color = Color.White.copy(alpha = 0.35f),
                        start = Offset(c.x + inner * cos(rad).toFloat(), c.y + inner * sin(rad).toFloat()),
                        end = Offset(c.x + outer * cos(rad).toFloat(), c.y + outer * sin(rad).toFloat()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    t += CYCLE_MIN
                }
            }

            if (grow.value < 1f) return@Canvas

            // Asas: la luna donde te acuestas, el sol donde despiertas
            val bedPos = pointOn(c, r, bed.intValue)
            val wakePos = pointOn(c, r, wake.intValue)
            val hr = HandleRadius.toPx()

            drawCircle(SleepBedColor.copy(alpha = 0.22f), hr * 1.55f, bedPos)
            drawCircle(SleepBedColor, hr, bedPos)
            drawCircle(Color.Black.copy(alpha = 0.18f), hr, bedPos, style = Stroke(1.5.dp.toPx()))
            drawCircle(ink, 7.dp.toPx(), bedPos)
            drawCircle(
                SleepBedColor, 6.6.dp.toPx(),
                bedPos + Offset(3.6.dp.toPx(), -2.6.dp.toPx())
            )

            drawCircle(SleepWakeColor.copy(alpha = 0.22f), hr * 1.55f, wakePos)
            drawCircle(SleepWakeColor, hr, wakePos)
            drawCircle(Color.Black.copy(alpha = 0.18f), hr, wakePos, style = Stroke(1.5.dp.toPx()))
            drawCircle(ink, 4.6.dp.toPx(), wakePos)
            for (i in 0 until 8) {
                val rad = Math.toRadians((i * 45).toDouble())
                drawLine(
                    color = ink,
                    start = Offset(
                        wakePos.x + 6.6.dp.toPx() * cos(rad).toFloat(),
                        wakePos.y + 6.6.dp.toPx() * sin(rad).toFloat()
                    ),
                    end = Offset(
                        wakePos.x + 9.4.dp.toPx() * cos(rad).toFloat(),
                        wakePos.y + 9.4.dp.toPx() * sin(rad).toFloat()
                    ),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        center()
    }
}
