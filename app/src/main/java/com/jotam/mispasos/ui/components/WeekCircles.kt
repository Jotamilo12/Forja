package com.jotam.mispasos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Oro de la estrella. Dos tonos para que resalte igual en tema claro y oscuro. */
private val GoldOnDark = Color(0xFFFFC83D)
private val GoldOnLight = Color(0xFFE09B00)

/**
 * Rebote con sobreimpulso (easeOutBack): sale de 0, se pasa hasta ~1,2 y se
 * asienta en 1. Es lo que hace que la estrella "salte" en vez de aparecer.
 */
private fun backOut(t: Float): Float {
    val s = 2.4f
    val u = t - 1f
    return u * u * ((s + 1f) * u + s) + 1f
}

/**
 * Fila de 7 anillos, uno por día de la semana.
 *
 * La animación va en dos tiempos y se repite ENTERA cada vez que entras a
 * Inicio (los `Animatable` son `remember` sin clave, y la pantalla se
 * recompone desde cero al cambiar de pestaña):
 *  1. los anillos se llenan escalonados, de lunes a domingo;
 *  2. después saltan las estrellas doradas de los días cumplidos, una tras
 *     otra, girando y con un destello que se expande — el premio visual de
 *     haber cerrado el día.
 * El anillo de hoy, si está cumplido, sigue respirando y su estrella titila.
 */
@Composable
fun WeekCircles(
    days: List<LocalDate>,
    totals: Map<Long, Long>,
    goal: Int,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    val neon = MaterialTheme.colorScheme.primary
    val done = MaterialTheme.colorScheme.tertiary
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    val gold = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) GoldOnDark else GoldOnLight
    val today = LocalDate.now()

    // Tiempo 1: llenado de los anillos. Tiempo 2: salto de las estrellas.
    val fill = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    // Se relanza al llegar los datos (una vez por visita a Inicio) y cuando
    // cambia el número de días cumplidos — o sea, justo cuando acabas de
    // cerrar la meta. NO se relanza con cada paso que suma el sensor: si la
    // clave fuera `totals`, la fila entera volvería a animarse mientras
    // caminas con la pantalla abierta.
    val ready = totals.isNotEmpty()
    val metCount = days.count { (totals[it.toEpochDay()] ?: 0L) >= goal }
    LaunchedEffect(ready, metCount, goal) {
        if (!ready) return@LaunchedEffect
        fill.snapTo(0f)
        pop.snapTo(0f)
        fill.animateTo(1f, tween(durationMillis = 1000, easing = FastOutSlowInEasing))
        pop.animateTo(1f, tween(durationMillis = 900, easing = LinearEasing))
    }
    // Latido lento para el anillo y la estrella de hoy
    val breath by rememberInfiniteTransition(label = "breath").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "breathValue"
    )

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { i, day ->
            val steps = totals[day.toEpochDay()] ?: 0L
            val fraction = (steps.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
            val met = steps >= goal
            val isToday = day == today

            // Progreso del anillo: escalonado por día, todos terminan juntos
            val delayFrac = i * 0.09f
            val local = ((fill.value - delayFrac) / (1f - delayFrac)).coerceIn(0f, 1f)

            // Progreso de la estrella: cada una arranca un poco después que la
            // anterior, así se ve la racha encenderse de lunes a domingo.
            val starT = ((pop.value - i * 0.07f) / 0.4f).coerceIn(0f, 1f)
            val twinkle = if (isToday && starT >= 1f) 1f + 0.09f * breath else 1f
            val starScale = if (met) backOut(starT) * twinkle else 0f

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 3.5.dp.toPx()
                        val inset = stroke / 2 + 1.dp.toPx()
                        val arcSize = Size(size.width - 2 * inset, size.height - 2 * inset)
                        val topLeft = Offset(inset, inset)
                        drawArc(track, 0f, 360f, false, topLeft, arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round))
                        val sweep = 360f * fraction * local
                        val color = if (met) done else neon
                        if (met && isToday) {
                            // Halo exterior que respira
                            drawArc(
                                done.copy(alpha = 0.15f + 0.30f * breath), 0f, 360f, false,
                                Offset(inset / 2, inset / 2),
                                Size(size.width - inset, size.height - inset),
                                style = Stroke(stroke * 1.8f, cap = StrokeCap.Round)
                            )
                        }
                        if (sweep > 0f) {
                            drawArc(color, -90f, sweep, false, topLeft, arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round))
                        }
                        if (met && starT > 0f) {
                            // Destello: un aro dorado que se abre y se apaga
                            if (starT < 1f) {
                                drawCircle(
                                    color = gold.copy(alpha = 0.45f * (1f - starT)),
                                    radius = size.minDimension / 2f * (0.35f + 0.6f * starT),
                                    style = Stroke(2.dp.toPx())
                                )
                            }
                            // Resplandor tibio detrás de la estrella
                            drawCircle(
                                color = gold.copy(alpha = 0.16f * starT),
                                radius = 11.dp.toPx() * starScale.coerceAtMost(1.3f)
                            )
                        }
                    }
                    if (met && starScale > 0.01f) {
                        Icon(
                            Icons.Filled.Star, contentDescription = null,
                            tint = gold,
                            modifier = Modifier
                                .size(17.dp)
                                .scale(starScale)
                                .rotate((1f - starT) * -150f)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = day.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) neon else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
