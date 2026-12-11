package com.jotam.mispasos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp

/** Una noche del gráfico; [bedMin] nulo significa que no hubo registro. */
data class SleepBar(
    val label: String,
    val bedMin: Int?,
    val wakeMin: Int?,
    val auto: Boolean
)

/** Comienzo del eje: las 18:00 de la tarde anterior. */
private const val AXIS_START = 18 * 60

/** Ancho del eje: 18 horas, de las 18:00 a las 12:00 del día siguiente. */
private const val AXIS_SPAN = 18 * 60

/** Posición de una hora del día en el eje (minutos desde las 18:00). */
private fun onAxis(minute: Int): Int = ((minute - AXIS_START) % 1440 + 1440) % 1440

/**
 * Las noches de la semana como franjas horizontales sobre una línea de tiempo
 * de 18:00 a 12:00. Puesto que todas las noches comparten el mismo eje, la
 * regularidad del horario se ve sola: los bordes alineados son un reloj
 * interno estable, los escalonados una semana desordenada.
 *
 * Las noches corregidas a mano se dibujan huecas para distinguirlas de las
 * que detectó la app.
 */
@Composable
fun SleepWeekChart(nights: List<SleepBar>, modifier: Modifier = Modifier) {
    val grid = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val emptyColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()

    val anim = remember { Animatable(0f) }
    LaunchedEffect(nights) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
    }

    Canvas(modifier) {
        if (nights.isEmpty()) return@Canvas
        val axisH = 16.dp.toPx()
        val labelW = 20.dp.toPx()
        val rowH = (size.height - axisH) / nights.size
        val barH = (rowH - 5.dp.toPx()).coerceAtMost(13.dp.toPx())
        val left = labelW + 4.dp.toPx()
        val plotW = size.width - left
        fun x(t: Int): Float = left + plotW * (t.toFloat() / AXIS_SPAN)

        // Rejilla cada 3 horas, con la hora abajo
        listOf(21, 0, 3, 6, 9).forEach { h ->
            val t = onAxis(h * 60)
            val px = x(t)
            drawLine(
                color = grid.copy(alpha = if (h == 0) 0.55f else 0.3f),
                start = Offset(px, 0f),
                end = Offset(px, size.height - axisH),
                strokeWidth = 1.dp.toPx(),
                pathEffect = if (h == 0) null else PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
            val m = textMeasurer.measure(
                AnnotatedString(h.toString().padStart(2, '0')), labelStyle
            )
            drawText(
                textLayoutResult = m,
                color = labelColor,
                topLeft = Offset(
                    (px - m.size.width / 2f).coerceIn(0f, size.width - m.size.width),
                    size.height - axisH + 1.dp.toPx()
                )
            )
        }

        nights.forEachIndexed { i, n ->
            val cy = i * rowH + rowH / 2f
            val m = textMeasurer.measure(AnnotatedString(n.label), labelStyle)
            drawText(
                textLayoutResult = m,
                color = labelColor,
                topLeft = Offset(labelW - m.size.width, cy - m.size.height / 2f)
            )

            val bed = n.bedMin
            val wake = n.wakeMin
            if (bed == null || wake == null) {
                // Noche sin registro: solo una guía tenue
                drawRoundRect(
                    color = emptyColor,
                    topLeft = Offset(left, cy - 1.5.dp.toPx()),
                    size = Size(plotW, 3.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                return@forEachIndexed
            }

            val t0 = onAxis(bed)
            val t1 = t0 + sleepDuration(bed, wake)
            val x0 = x(t0).coerceIn(left, size.width)
            val x1 = x(t1.coerceAtMost(AXIS_SPAN)).coerceIn(left, size.width)
            val w = ((x1 - x0) * anim.value).coerceAtLeast(2.dp.toPx())
            val brush = Brush.horizontalGradient(
                colors = listOf(SleepBedColor, SleepWakeColor),
                startX = x0,
                endX = x0 + w
            )
            if (n.auto) {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(x0, cy - barH / 2f),
                    size = Size(w, barH),
                    cornerRadius = CornerRadius(barH / 2, barH / 2)
                )
            } else {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(x0, cy - barH / 2f),
                    size = Size(w, barH),
                    cornerRadius = CornerRadius(barH / 2, barH / 2),
                    alpha = 0.28f
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(x0, cy - barH / 2f),
                    size = Size(w, barH),
                    cornerRadius = CornerRadius(barH / 2, barH / 2),
                    style = Stroke(1.5.dp.toPx())
                )
            }
        }
    }
}
