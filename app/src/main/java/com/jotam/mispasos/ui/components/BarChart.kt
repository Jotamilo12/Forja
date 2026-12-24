package com.jotam.mispasos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Gráfico de barras estilo neón. `labels` debe tener el mismo tamaño que
 * `values`; una cadena vacía omite la etiqueta de esa barra.
 *
 * - `goalLine` dibuja una línea punteada de meta (con `goalLabel` opcional).
 * - `starOnGoal` pone una estrella sobre las barras que alcanzan la meta.
 * - `bubbleTexts` muestra una burbuja con el valor sobre la barra
 *   seleccionada (o la resaltada si no hay selección).
 * - `barDescriptions` es lo que TalkBack lee al pasar por cada barra.
 */
@Composable
fun BarChart(
    values: List<Long>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    highlightIndex: Int? = null,
    selectedIndex: Int? = null,
    goalLine: Long? = null,
    goalLabel: String? = null,
    starOnGoal: Boolean = false,
    bubbleTexts: List<String>? = null,
    onBarTap: ((Int) -> Unit)? = null,
    barDescriptions: List<String>? = null
) {
    val neonStart = MaterialTheme.colorScheme.primary
    val neonEnd = MaterialTheme.colorScheme.secondary
    val dimColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val zeroColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    val goalColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val onNeon = MaterialTheme.colorScheme.onPrimary
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()

    val anim = remember { Animatable(0f) }
    LaunchedEffect(values) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }

    val tapModifier = if (onBarTap != null) {
        Modifier.pointerInput(values) {
            detectTapGestures { offset ->
                val n = values.size
                if (n > 0) {
                    val index = (offset.x / (size.width.toFloat() / n)).toInt().coerceIn(0, n - 1)
                    onBarTap(index)
                }
            }
        }
    } else {
        Modifier
    }

    Box(modifier) {
        Canvas(Modifier.fillMaxSize().then(tapModifier)) {
            if (values.isEmpty()) return@Canvas
            val n = values.size
            val labelHeight = 18.dp.toPx()
            val chartHeight = size.height - labelHeight
            val headroom = if (bubbleTexts != null || starOnGoal) 30.dp.toPx() else 6.dp.toPx()
            val maxBarHeight = chartHeight - headroom
            val maxValue = max(values.max(), goalLine ?: 0L).coerceAtLeast(1L).toFloat()
            val slot = size.width / n
            val barWidth = slot * 0.6f
            val minBar = 3.dp.toPx()
            val bubbleIndex = (selectedIndex ?: highlightIndex)
                ?.takeIf { bubbleTexts != null && it in values.indices }

            // Línea de meta (detrás de las barras)
            val goalY = goalLine?.takeIf { it <= maxValue }?.let { goal ->
                val y = chartHeight - (goal / maxValue) * maxBarHeight
                drawLine(
                    color = goalColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
                y
            }

            // Barras
            val tops = FloatArray(n)
            values.forEachIndexed { i, v ->
                val h = max((v / maxValue) * maxBarHeight * anim.value, minBar)
                tops[i] = chartHeight - h
                val left = i * slot + (slot - barWidth) / 2
                val neon = i == selectedIndex || i == highlightIndex ||
                    (starOnGoal && goalLine != null && v >= goalLine)
                when {
                    v == 0L -> drawRoundRect(
                        color = zeroColor,
                        topLeft = Offset(left, tops[i]),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )
                    neon -> drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(neonStart, neonEnd),
                            startY = tops[i],
                            endY = chartHeight
                        ),
                        topLeft = Offset(left, tops[i]),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )
                    else -> drawRoundRect(
                        color = dimColor,
                        topLeft = Offset(left, tops[i]),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )
                }
            }

            // Estrellas sobre las barras que cumplen la meta
            if (starOnGoal && goalLine != null) {
                val star = textMeasurer.measure(AnnotatedString("★"), labelStyle)
                values.forEachIndexed { i, v ->
                    if (v >= goalLine && i != bubbleIndex) {
                        drawText(
                            textLayoutResult = star,
                            color = neonStart,
                            topLeft = Offset(
                                i * slot + slot / 2 - star.size.width / 2f,
                                (tops[i] - star.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                            )
                        )
                    }
                }
            }

            // Etiqueta de la meta (píldora sobre la línea, al lado izquierdo)
            if (goalY != null && goalLabel != null) {
                val m = textMeasurer.measure(AnnotatedString(goalLabel), labelStyle)
                val padH = 6.dp.toPx()
                val padV = 2.dp.toPx()
                val h = m.size.height + 2 * padV
                drawRoundRect(
                    color = neonStart,
                    topLeft = Offset(0f, goalY - h / 2),
                    size = Size(m.size.width + 2 * padH, h),
                    cornerRadius = CornerRadius(h / 2, h / 2)
                )
                drawText(
                    textLayoutResult = m,
                    color = onNeon,
                    topLeft = Offset(padH, goalY - m.size.height / 2f)
                )
            }

            // Burbuja de valor sobre la barra seleccionada o resaltada
            if (bubbleIndex != null && bubbleTexts != null) {
                val m = textMeasurer.measure(AnnotatedString(bubbleTexts[bubbleIndex]), labelStyle)
                val padH = 8.dp.toPx()
                val padV = 4.dp.toPx()
                val bw = m.size.width + 2 * padH
                val bh = m.size.height + 2 * padV
                val bx = (bubbleIndex * slot + slot / 2 - bw / 2).coerceIn(0f, size.width - bw)
                val by = (tops[bubbleIndex] - bh - 6.dp.toPx()).coerceAtLeast(0f)
                drawRoundRect(
                    color = neonStart,
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawText(
                    textLayoutResult = m,
                    color = onNeon,
                    topLeft = Offset(bx + padH, by + padV)
                )
            }

            // Etiquetas del eje X
            labels.forEachIndexed { i, label ->
                if (label.isNotEmpty()) {
                    val measured = textMeasurer.measure(AnnotatedString(label), labelStyle)
                    drawText(
                        textLayoutResult = measured,
                        color = labelColor,
                        topLeft = Offset(
                            i * slot + slot / 2 - measured.size.width / 2f,
                            chartHeight + 2.dp.toPx()
                        )
                    )
                }
            }
        }

        // El dibujo es mudo para TalkBack: encima va una columna invisible por barra,
        // que se puede recorrer, oír y elegir. Los toques normales siguen de largo.
        if (barDescriptions != null) {
            Row(Modifier.fillMaxSize()) {
                barDescriptions.forEachIndexed { i, description ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = description
                                selected = i == selectedIndex
                                if (onBarTap != null) onClick { onBarTap(i); true }
                            }
                    )
                }
            }
        }
    }
}
