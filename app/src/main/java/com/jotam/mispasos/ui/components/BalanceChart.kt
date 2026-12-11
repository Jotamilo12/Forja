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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil

/** Un día del balance; [diff] nulo significa que ese día no anotaste nada. */
data class BalanceBar(val day: Long, val diff: Int?)

/** Escala mínima del eje: sin ella, una semana clavada saldría como sierra. */
private const val MIN_SCALE = 600

/**
 * Balance diario de kcal: comido menos gastado, día a día. Las barras hacia
 * abajo son déficit y las de arriba superávit, todas contra la misma línea de
 * cero, que es lo que deja ver de un vistazo si la semana tira hacia un lado o
 * si son cuatro días de déficit y uno que se los come todos.
 *
 * Los días sin anotar quedan como una raya tenue en el cero: un hueco es un
 * hueco, no un día de ayuno.
 */
@Composable
fun BalanceChart(
    bars: List<BalanceBar>,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val deficitColor = MaterialTheme.colorScheme.primary
    val surplusColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val emptyColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val dateFmt = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }

    val anim = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    Canvas(modifier) {
        if (bars.isEmpty()) return@Canvas

        val axisH = 16.dp.toPx()
        val labelW = 34.dp.toPx()
        val left = labelW + 6.dp.toPx()
        val plotW = size.width - left - 4.dp.toPx()
        val plotH = size.height - axisH
        val zeroY = plotH / 2f

        // Escala simétrica, redondeada a 250 kcal para que la etiqueta de
        // arriba sea un número legible y no un 1.732.
        val maxAbs = bars.mapNotNull { it.diff }.maxOfOrNull { abs(it) } ?: 0
        val scale = (ceil(maxAbs / 250.0) * 250).toInt().coerceAtLeast(MIN_SCALE)
        fun y(v: Int): Float = zeroY - plotH / 2f * (v.toFloat() / scale) * 0.88f

        // Rejilla: los extremos punteados y el cero entero, que es la frontera
        listOf(scale, 0, -scale).forEach { v ->
            val py = y(v)
            drawLine(
                color = gridColor.copy(alpha = if (v == 0) 0.6f else 0.3f),
                start = Offset(left, py),
                end = Offset(left + plotW, py),
                strokeWidth = if (v == 0) 1.2.dp.toPx() else 1.dp.toPx(),
                pathEffect = if (v == 0) null else PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
            val text = if (v == 0) "0" else (if (v > 0) "+" else "−") + nf.format(abs(v))
            val m = textMeasurer.measure(AnnotatedString(text), labelStyle)
            drawText(
                textLayoutResult = m,
                color = labelColor,
                topLeft = Offset(labelW - m.size.width, py - m.size.height / 2f)
            )
        }

        val slot = plotW / bars.size
        val barW = (slot * 0.62f).coerceIn(3.dp.toPx(), 20.dp.toPx())
        val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())

        bars.forEachIndexed { i, b ->
            val cx = left + slot * (i + 0.5f)
            val diff = b.diff
            if (diff == null) {
                drawRoundRect(
                    color = emptyColor,
                    topLeft = Offset(cx - barW / 2f, zeroY - 1.5.dp.toPx()),
                    size = Size(barW, 3.dp.toPx()),
                    cornerRadius = radius
                )
                return@forEachIndexed
            }
            val surplus = diff > 0
            val color = if (surplus) surplusColor else deficitColor
            val end = y(diff.coerceIn(-scale, scale))
            val h = (abs(end - zeroY) * anim.value).coerceAtLeast(2.dp.toPx())
            val top = if (surplus) zeroY - h else zeroY
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (surplus) listOf(color, color.copy(alpha = 0.55f))
                    else listOf(color.copy(alpha = 0.55f), color),
                    startY = top,
                    endY = top + h
                ),
                topLeft = Offset(cx - barW / 2f, top),
                size = Size(barW, h),
                cornerRadius = radius
            )
        }

        // Fechas de los extremos
        val firstLabel = textMeasurer.measure(
            AnnotatedString(LocalDate.ofEpochDay(bars.first().day).format(dateFmt)), labelStyle
        )
        drawText(
            textLayoutResult = firstLabel,
            color = labelColor,
            topLeft = Offset(left, size.height - axisH + 1.dp.toPx())
        )
        if (bars.size > 1) {
            val lastLabel = textMeasurer.measure(
                AnnotatedString(LocalDate.ofEpochDay(bars.last().day).format(dateFmt)), labelStyle
            )
            drawText(
                textLayoutResult = lastLabel,
                color = labelColor,
                topLeft = Offset(
                    left + plotW - lastLabel.size.width,
                    size.height - axisH + 1.dp.toPx()
                )
            )
        }
    }
}
