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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Un pesaje ya listo para dibujar. */
data class WeightPoint(val day: Long, val kg: Double)

/** Días de la media móvil: una semana entera absorbe el ciclo de la comida. */
private const val TREND_WINDOW = 7

/**
 * Media móvil de 7 días. La báscula sube y baja un kilo por el agua, la sal y
 * lo que quede por digerir; la línea de tendencia es lo único que responde de
 * verdad a si estás bajando o subiendo. La ventana se mide en DÍAS, no en
 * pesajes, así que saltarte tres días no falsea la media.
 */
fun weightTrend(points: List<WeightPoint>): List<Double> = points.map { p ->
    val window = points.filter { it.day > p.day - TREND_WINDOW && it.day <= p.day }
    window.sumOf { it.kg } / window.size
}

/**
 * Peso a lo largo del tiempo: los pesajes sueltos como puntos tenues y la
 * tendencia como una línea gruesa con relleno. El eje X respeta los huecos
 * (va por fecha, no por número de pesaje), así que dos meses sin pesarte se
 * ven como lo que son.
 */
@Composable
fun WeightChart(
    points: List<WeightPoint>,
    trend: List<Double>,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()
    val dateFmt = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }

    val anim = remember { Animatable(0f) }
    LaunchedEffect(points) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    Canvas(modifier) {
        if (points.isEmpty() || trend.size != points.size) return@Canvas

        val axisH = 16.dp.toPx()
        val padTop = 8.dp.toPx()
        val labelW = 32.dp.toPx()
        val left = labelW + 6.dp.toPx()
        val plotW = size.width - left - 6.dp.toPx()
        val plotH = size.height - axisH - padTop

        // Rango vertical: lo que abarcan pesajes y tendencia, con un margen y
        // un mínimo de 2 kg para que una semana plana no salga como sierra.
        val lo = minOf(points.minOf { it.kg }, trend.min())
        val hi = maxOf(points.maxOf { it.kg }, trend.max())
        val mid = (lo + hi) / 2
        val half = maxOf((hi - lo) / 2 * 1.25, 1.0)
        val yLo = mid - half
        val yHi = mid + half

        val firstDay = points.first().day
        val lastDay = points.last().day
        val spanDays = (lastDay - firstDay).coerceAtLeast(1L).toFloat()
        fun x(day: Long): Float =
            if (points.size == 1) left + plotW / 2f
            else left + plotW * ((day - firstDay) / spanDays)

        fun y(kg: Double): Float =
            padTop + plotH * (1f - ((kg - yLo) / (yHi - yLo)).toFloat())

        // Rejilla y etiquetas de kilos
        listOf(yHi, mid, yLo).forEach { v ->
            val py = y(v)
            drawLine(
                color = gridColor.copy(alpha = 0.35f),
                start = Offset(left, py),
                end = Offset(left + plotW, py),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
            val m = textMeasurer.measure(
                AnnotatedString(String.format(locale, "%.1f", v)), labelStyle
            )
            drawText(
                textLayoutResult = m,
                color = labelColor,
                topLeft = Offset(labelW - m.size.width, py - m.size.height / 2f)
            )
        }

        clipRect(right = left + plotW * anim.value) {
            // Relleno bajo la tendencia
            if (points.size > 1) {
                val area = Path().apply {
                    moveTo(x(points.first().day), padTop + plotH)
                    points.forEachIndexed { i, p -> lineTo(x(p.day), y(trend[i])) }
                    lineTo(x(lastDay), padTop + plotH)
                    close()
                }
                drawPath(
                    path = area,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = padTop,
                        endY = padTop + plotH
                    )
                )
                val line = Path().apply {
                    points.forEachIndexed { i, p ->
                        if (i == 0) moveTo(x(p.day), y(trend[i])) else lineTo(x(p.day), y(trend[i]))
                    }
                }
                drawPath(
                    path = line,
                    color = lineColor,
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Pesajes sueltos
            points.forEach { p ->
                drawCircle(dotColor.copy(alpha = 0.45f), 3.dp.toPx(), Offset(x(p.day), y(p.kg)))
            }
        }

        // El último pesaje siempre visible: es el que buscas al abrir
        val lastP = points.last()
        drawCircle(lineColor, 6.dp.toPx(), Offset(x(lastP.day), y(trend.last())))
        drawCircle(
            Color.White.copy(alpha = 0.9f), 2.5.dp.toPx(),
            Offset(x(lastP.day), y(trend.last()))
        )

        // Fechas de los extremos
        val firstLabel = textMeasurer.measure(
            AnnotatedString(LocalDate.ofEpochDay(firstDay).format(dateFmt)), labelStyle
        )
        drawText(
            textLayoutResult = firstLabel,
            color = labelColor,
            topLeft = Offset(left, size.height - axisH + 1.dp.toPx())
        )
        if (lastDay != firstDay) {
            val lastLabel = textMeasurer.measure(
                AnnotatedString(LocalDate.ofEpochDay(lastDay).format(dateFmt)), labelStyle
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
