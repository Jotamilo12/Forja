package com.jotam.mispasos.ui.gym

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/*
 * Figura muscular anatómica (v3.5): silueta frente/espalda del proyecto wger
 * (derivada de las láminas del sistema muscular de Wikimedia Commons,
 * CC BY-SA — crédito en Ajustes junto al de Everkinetic). Cada músculo va en
 * su propia capa (assets/musfig/m1..m16.webp, resaltado rojo) y se compone
 * sobre la silueta según los grupos que trabaje la rutina. Reemplaza al
 * muñeco de silueta MuscleFigure en rutinas, inicio rápido y wizard (el
 * muñeco queda como respaldo si un asset no carga).
 */

/** Grupo FORJA -> capas de músculo wger (ver muscles.json de wger). */
private val MUSFIG_GROUPS: Map<String, List<Int>> = mapOf(
    "Pecho" to listOf(4),
    "Espalda" to listOf(12, 9, 16),
    "Piernas" to listOf(10, 11, 7, 15),
    "Glúteos" to listOf(8),
    "Hombros" to listOf(2),
    "Bíceps" to listOf(1, 13),
    "Tríceps" to listOf(5),
    "Core" to listOf(6, 14)
)

/** Capas que se ven en la vista frontal; el resto van en la espalda. */
private val MUSFIG_FRONT = setOf(1, 2, 3, 4, 6, 10, 13, 14)

/** Todos los assets comparten lienzo 320x591 alineado arriba-izquierda. */
private const val MUSFIG_W = 320
private const val MUSFIG_H = 591
private const val MUSFIG_GAP = 24

private val musfigCache = HashMap<String, ImageBitmap?>()

private fun musfigLayer(context: Context, name: String): Bitmap? =
    runCatching {
        context.assets.open("musfig/$name.webp").use { BitmapFactory.decodeStream(it) }
    }.getOrNull()

/** Frente + espalda lado a lado con los músculos de `groups` resaltados. */
private fun composeMusfig(context: Context, groups: Set<String>): ImageBitmap? {
    val front = musfigLayer(context, "front") ?: return null
    val back = musfigLayer(context, "back") ?: return null
    val out = Bitmap.createBitmap(MUSFIG_W * 2 + MUSFIG_GAP, MUSFIG_H, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val backX = (MUSFIG_W + MUSFIG_GAP).toFloat()
    canvas.drawBitmap(front, 0f, 0f, null)
    canvas.drawBitmap(back, backX, 0f, null)
    groups.forEach { g ->
        MUSFIG_GROUPS[g].orEmpty().forEach { n ->
            musfigLayer(context, "m$n")?.let { layer ->
                canvas.drawBitmap(layer, if (n in MUSFIG_FRONT) 0f else backX, 0f, null)
            }
        }
    }
    return out.asImageBitmap()
}

/**
 * Figura muscular sobre tarjeta blanca (mismo estilo que las ilustraciones
 * de ejercicios). Ocupa `size` de alto y un poco más de ancho (frente y
 * espalda lado a lado). Sustituto de MuscleFigure(groups, size).
 */
@Composable
fun MuscleImage(
    groups: Set<String>,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val img = remember(groups) {
        val key = groups.sorted().joinToString(",")
        musfigCache.getOrPut(key) {
            runCatching { composeMusfig(context.applicationContext, groups) }.getOrNull()
        }
    }
    if (img == null) {
        MuscleFigure(groups = groups, size = size, modifier = modifier)
        return
    }

    // Al tocar la figura se abre en grande (solo la imagen, sin leyenda)
    var zoomed by remember { mutableStateOf(false) }
    if (zoomed) {
        Dialog(onDismissRequest = { zoomed = false }) {
            Surface(shape = RoundedCornerShape(28.dp), tonalElevation = 6.dp) {
                Column(
                    Modifier.clickable { zoomed = false }.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(width = 300.dp, height = 270.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = img,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(0.92f),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier
            .width(size * 1.3f)
            .height(size)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(
                1.5.dp,
                Color(0xFF8B8F98).copy(alpha = 0.45f),
                RoundedCornerShape(10.dp)
            )
            .clickable { zoomed = true },
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = img,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.88f),
            contentScale = ContentScale.Fit
        )
    }
}
