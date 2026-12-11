package com.jotam.mispasos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jotam.mispasos.R
import java.text.NumberFormat
import kotlin.random.Random

private class ConfettiPiece(
    val vx: Float,      // velocidad horizontal relativa al ancho
    val vy: Float,      // impulso vertical inicial (negativo = hacia arriba)
    val size: Float,    // px
    val spin: Float,    // vueltas totales
    val colorIndex: Int,
    val delay: Float    // 0..0.3, desfase para que no salga todo junto
)

/**
 * Celebración a pantalla completa al cumplir la meta: explosión de confeti neón
 * y trofeo que entra con rebote, al estilo Duolingo.
 */
@Composable
fun CelebrationOverlay(steps: Long, onDismiss: () -> Unit) {
    val nf = remember { NumberFormat.getIntegerInstance() }
    val pieces = remember {
        List(56) {
            ConfettiPiece(
                vx = Random.nextFloat() * 1.4f - 0.7f,
                vy = -(0.25f + Random.nextFloat() * 0.75f),
                size = 10f + Random.nextFloat() * 16f,
                spin = (Random.nextFloat() * 4f - 2f) * 360f,
                colorIndex = Random.nextInt(6),
                delay = Random.nextFloat() * 0.25f
            )
        }
    }
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        Color(0xFFFB923C),
        Color(0xFFF472B6),
        Color(0xFFFACC15)
    )

    val confetti = remember { Animatable(0f) }
    val trophyScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        confetti.animateTo(1f, tween(2800, easing = LinearEasing))
    }
    LaunchedEffect(Unit) {
        trophyScale.animateTo(
            1f,
            spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60E0F12))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            pieces.forEach { p ->
                val t = ((confetti.value - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
                if (t <= 0f) return@forEach
                val x = w / 2f + p.vx * t * w
                val y = h * 0.42f + (p.vy * t + 1.1f * t * t) * h
                val alpha = (1.4f - t).coerceIn(0f, 1f)
                rotate(p.spin * t, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = colors[p.colorIndex],
                        topLeft = Offset(x - p.size / 2f, y - p.size / 2f),
                        size = Size(p.size, p.size * 1.7f),
                        cornerRadius = CornerRadius(3f, 3f),
                        alpha = alpha
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFACC15),
                modifier = Modifier
                    .size(110.dp)
                    .graphicsLayer {
                        scaleX = trophyScale.value
                        scaleY = trophyScale.value
                    }
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.celebrate_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.celebrate_body, nf.format(steps)),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF9AA0AC),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Button(onClick = onDismiss) {
                Text(
                    stringResource(R.string.celebrate_button),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
