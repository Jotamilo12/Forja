package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import com.jotam.mispasos.data.ExerciseCatalog

/*
 * Muñeco de músculos: dos siluetas minimalistas (frente y espalda) en las
 * que se iluminan solo las zonas que se van a trabajar, cada una con el
 * color de su grupo muscular. Sirve para saber de un vistazo qué se trata
 * ese día (pierna, pecho, espalda...).
 */

/** Dibuja una silueta (frente o espalda) con las zonas de `groups` resaltadas. */
private fun DrawScope.figure(dx: Float, front: Boolean, groups: Set<String>, base: Color) {
    fun col(g: String) = ExerciseCatalog.groupColor(g)

    // Silueta base apagada
    drawCircle(base, 5.5f, Offset(dx + 22f, 9f))
    drawRect(base, Offset(dx + 19.5f, 13f), Size(5f, 5.5f))
    val torso = Path().apply {
        moveTo(dx + 11f, 18f)
        quadraticBezierTo(dx + 22f, 15f, dx + 33f, 18f)
        lineTo(dx + 30.5f, 45f)
        lineTo(dx + 31.5f, 54f)
        lineTo(dx + 12.5f, 54f)
        lineTo(dx + 13.5f, 45f)
        close()
    }
    drawPath(torso, base)
    drawLine(base, Offset(dx + 9f, 21f), Offset(dx + 6f, 45f), 5.5f, StrokeCap.Round)
    drawLine(base, Offset(dx + 35f, 21f), Offset(dx + 38f, 45f), 5.5f, StrokeCap.Round)
    drawLine(base, Offset(dx + 17f, 55f), Offset(dx + 16f, 90f), 7.5f, StrokeCap.Round)
    drawLine(base, Offset(dx + 27f, 55f), Offset(dx + 28f, 90f), 7.5f, StrokeCap.Round)

    // Zonas visibles por ambos lados
    if ("Hombros" in groups) {
        val c = col("Hombros")
        drawCircle(c, 3.4f, Offset(dx + 9.5f, 20.5f))
        drawCircle(c, 3.4f, Offset(dx + 34.5f, 20.5f))
    }
    if ("Piernas" in groups) {
        val c = col("Piernas")
        drawLine(c, Offset(dx + 17f, 56f), Offset(dx + 16.3f, 73f), 7.5f, StrokeCap.Round)
        drawLine(c, Offset(dx + 27f, 56f), Offset(dx + 27.7f, 73f), 7.5f, StrokeCap.Round)
        drawLine(c, Offset(dx + 16.2f, 77f), Offset(dx + 15.9f, 89f), 6f, StrokeCap.Round)
        drawLine(c, Offset(dx + 27.8f, 77f), Offset(dx + 28.1f, 89f), 6f, StrokeCap.Round)
    }

    if (front) {
        if ("Pecho" in groups) {
            val c = col("Pecho")
            drawOval(c, Offset(dx + 13f, 20.5f), Size(8.6f, 7f))
            drawOval(c, Offset(dx + 22.4f, 20.5f), Size(8.6f, 7f))
        }
        if ("Bíceps" in groups) {
            val c = col("Bíceps")
            drawLine(c, Offset(dx + 8.7f, 24f), Offset(dx + 7.4f, 34f), 5.5f, StrokeCap.Round)
            drawLine(c, Offset(dx + 35.3f, 24f), Offset(dx + 36.6f, 34f), 5.5f, StrokeCap.Round)
        }
        if ("Core" in groups) {
            drawRoundRect(
                col("Core"), Offset(dx + 16.5f, 30f), Size(11f, 14f), CornerRadius(3f, 3f)
            )
        }
    } else {
        if ("Espalda" in groups) {
            val back = Path().apply {
                moveTo(dx + 12f, 19.5f)
                lineTo(dx + 32f, 19.5f)
                lineTo(dx + 28f, 40f)
                lineTo(dx + 16f, 40f)
                close()
            }
            drawPath(back, col("Espalda"))
        }
        if ("Tríceps" in groups) {
            val c = col("Tríceps")
            drawLine(c, Offset(dx + 8.7f, 24f), Offset(dx + 7.4f, 34f), 5.5f, StrokeCap.Round)
            drawLine(c, Offset(dx + 35.3f, 24f), Offset(dx + 36.6f, 34f), 5.5f, StrokeCap.Round)
        }
        if ("Glúteos" in groups) {
            val c = col("Glúteos")
            drawOval(c, Offset(dx + 13.5f, 46f), Size(8.5f, 7.5f))
            drawOval(c, Offset(dx + 22f, 46f), Size(8.5f, 7.5f))
        }
    }
}

/**
 * Frente y espalda lado a lado, en un lienzo cuadrado de `size`.
 * Los grupos que no aparecen en `groups` quedan en gris apagado.
 */
@Composable
fun MuscleFigure(
    groups: Set<String>,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val base = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 96f
        withTransform({ scale(s, s, Offset.Zero) }) {
            figure(0f, front = true, groups = groups, base = base)
            figure(52f, front = false, groups = groups, base = base)
        }
    }
}
