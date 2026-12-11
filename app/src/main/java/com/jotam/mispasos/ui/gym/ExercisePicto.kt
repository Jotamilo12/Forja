package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.jotam.mispasos.data.ExerciseCatalog

/*
 * Pictogramas minimalistas de ejercicios (portados de la web de FORJA):
 * figuras de línea en un lienzo de 64×64, dibujadas en el color del grupo
 * muscular. Los chips pequeños (listas) son ESTÁTICOS (decisión de v2.8).
 * La ficha "¿Cómo se hace?" usa AnimatedExercisePicto: dos poses por
 * ejercicio interpoladas con un reloj de fotogramas manual (withFrameNanos),
 * que se mueve aunque el sistema tenga las animaciones desactivadas —
 * la causa probable de que en v2.7 el usuario no viera la animación.
 */

private sealed interface El
private data class Ln(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : El
private data class Ci(val cx: Float, val cy: Float, val r: Float) : El
private data class Pl(val pts: List<Pair<Float, Float>>) : El
private data class Pa(val d: String) : El
private data class Rc(val x: Float, val y: Float, val w: Float, val h: Float, val rx: Float) : El

private val PICTOS: Map<String, List<El>> = mapOf(
    "press_flat" to listOf(
        Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f),
        Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
        Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
        Ln(27f, 38f, 27f, 24f), Ln(33f, 38f, 33f, 24f), Ln(17f, 24f, 45f, 24f),
        Ci(19f, 24f, 2.5f), Ci(43f, 24f, 2.5f)
    ),
    "press_incline" to listOf(
        Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
        Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
        Ln(20f, 32f, 26f, 16f), Ln(25f, 37f, 31f, 20f), Ln(19f, 13f, 41f, 19f),
        Ci(21f, 13.5f, 2.5f), Ci(39f, 18.5f, 2.5f), Ln(34f, 42f, 34f, 54f)
    ),
    "fly" to listOf(
        Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
        Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
        Pa("M32 24 C 22 22, 15 27, 14 34"), Pa("M32 24 C 42 22, 49 27, 50 34"),
        Ln(12f, 36f, 16f, 32f), Ln(52f, 36f, 48f, 32f)
    ),
    "dips" to listOf(
        Ln(12f, 26f, 24f, 26f), Ln(40f, 26f, 52f, 26f),
        Ln(15f, 26f, 15f, 54f), Ln(49f, 26f, 49f, 54f),
        Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 38f),
        Ln(32f, 22f, 23f, 26f), Ln(32f, 22f, 41f, 26f),
        Pl(listOf(32f to 38f, 27f to 46f, 32f to 50f))
    ),
    "pullup" to listOf(
        Ln(12f, 11f, 52f, 11f), Ci(32f, 20f, 3.5f), Ln(32f, 24f, 32f, 42f),
        Ln(32f, 26f, 24f, 11f), Ln(32f, 26f, 40f, 11f),
        Pl(listOf(32f to 42f, 27f to 50f, 32f to 54f))
    ),
    "row_bent" to listOf(
        Ci(44f, 20f, 3.5f), Ln(41f, 23f, 23f, 33f), Ln(23f, 33f, 23f, 54f),
        Ln(34f, 28f, 36f, 42f), Ln(24f, 42f, 48f, 42f),
        Ci(26f, 42f, 2.5f), Ci(46f, 42f, 2.5f), Ln(8f, 54f, 56f, 54f)
    ),
    "pulldown" to listOf(
        Ln(32f, 7f, 32f, 13f), Ln(19f, 13f, 45f, 13f), Ci(32f, 23f, 3.5f),
        Ln(32f, 27f, 32f, 42f), Ln(32f, 29f, 23f, 14f), Ln(32f, 29f, 41f, 14f),
        Pl(listOf(32f to 42f, 42f to 43f, 43f to 54f)), Ln(23f, 48f, 38f, 48f)
    ),
    "row_seated" to listOf(
        Ci(26f, 20f, 3.5f), Ln(26f, 24f, 26f, 42f),
        Pl(listOf(26f to 42f, 40f to 44f, 46f to 52f)),
        Ln(26f, 30f, 40f, 32f), Ln(40f, 32f, 56f, 32f), Ln(40f, 28f, 40f, 36f),
        Ln(18f, 48f, 34f, 48f)
    ),
    "deadlift" to listOf(
        Ci(40f, 17f, 3.5f), Ln(38f, 20f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
        Ln(34f, 26f, 35f, 44f), Ln(20f, 44f, 49f, 44f),
        Ci(23f, 44f, 4f), Ci(46f, 44f, 4f), Ln(8f, 54f, 56f, 54f)
    ),
    "squat" to listOf(
        Ci(32f, 13f, 3.5f), Ln(16f, 21f, 48f, 21f),
        Ci(18f, 21f, 2.5f), Ci(46f, 21f, 2.5f), Ln(32f, 21f, 29f, 36f),
        Pl(listOf(29f to 36f, 42f to 43f, 36f to 54f)), Ln(8f, 54f, 56f, 54f)
    ),
    "leg_press" to listOf(
        Ci(14f, 35f, 3.5f), Ln(17f, 38f, 29f, 46f),
        Pl(listOf(29f to 46f, 38f to 36f, 46f to 27f)),
        Ln(41f, 19f, 52f, 32f), Ln(12f, 46f, 31f, 52f)
    ),
    "lunge" to listOf(
        Ci(30f, 13f, 3.5f), Ln(30f, 17f, 30f, 34f),
        Pl(listOf(30f to 34f, 20f to 42f, 20f to 54f)),
        Pl(listOf(30f to 34f, 42f to 44f, 49f to 54f)),
        Ln(24f, 23f, 24f, 38f), Ln(36f, 23f, 36f, 38f),
        Ln(20f, 38f, 28f, 38f), Ln(32f, 38f, 40f, 38f), Ln(8f, 54f, 56f, 54f)
    ),
    "leg_ext" to listOf(
        Ci(24f, 16f, 3.5f), Ln(24f, 20f, 24f, 38f),
        Pl(listOf(24f to 38f, 38f to 40f, 52f to 34f)), Ci(50f, 36f, 3f),
        Ln(15f, 44f, 34f, 44f), Ln(19f, 44f, 19f, 54f), Ln(30f, 44f, 30f, 54f)
    ),
    "leg_curl" to listOf(
        Ln(10f, 42f, 54f, 42f), Ci(13f, 35f, 3.5f), Ln(17f, 37f, 38f, 38f),
        Pl(listOf(38f to 38f, 46f to 38f, 44f to 24f)), Ci(44f, 26f, 3f),
        Ln(14f, 42f, 14f, 52f), Ln(50f, 42f, 50f, 52f)
    ),
    "calf" to listOf(
        Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 38f), Ln(32f, 38f, 33f, 46f),
        Ln(29f, 50f, 37f, 45f), Rc(32f, 50f, 14f, 4f, 1f), Ln(8f, 54f, 56f, 54f)
    ),
    "hip_thrust" to listOf(
        Ln(8f, 30f, 20f, 30f), Ln(11f, 30f, 11f, 46f), Ci(12f, 22f, 3.5f),
        Ln(15f, 26f, 32f, 28f), Ci(32f, 23f, 3.5f),
        Pl(listOf(32f to 28f, 43f to 38f, 43f to 52f)), Ln(8f, 54f, 56f, 54f)
    ),
    "kickback" to listOf(
        Ln(12f, 18f, 12f, 54f), Ci(24f, 17f, 3.5f), Ln(24f, 21f, 26f, 38f),
        Ln(26f, 38f, 24f, 54f), Pl(listOf(26f to 38f, 38f to 44f, 50f to 40f)),
        Ln(50f, 40f, 57f, 51f), Ln(24f, 26f, 13f, 29f)
    ),
    "ohp" to listOf(
        Ci(32f, 21f, 3.5f), Ln(32f, 25f, 32f, 42f),
        Pl(listOf(32f to 42f, 27f to 54f)), Pl(listOf(32f to 42f, 38f to 54f)),
        Ln(32f, 27f, 24f, 12f), Ln(32f, 27f, 40f, 12f), Ln(17f, 12f, 47f, 12f),
        Ci(19f, 12f, 2.5f), Ci(45f, 12f, 2.5f), Ln(8f, 54f, 56f, 54f)
    ),
    "seated_press" to listOf(
        Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
        Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
        Ln(21f, 44f, 34f, 44f), Ln(25f, 44f, 25f, 54f),
        Ln(30f, 23f, 22f, 11f), Ln(30f, 23f, 38f, 11f),
        Ln(18f, 9f, 25f, 13f), Ln(35f, 13f, 42f, 9f)
    ),
    "lateral" to listOf(
        Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
        Ln(32f, 23f, 14f, 21f), Ln(32f, 23f, 50f, 21f),
        Ln(12f, 18f, 12f, 25f), Ln(52f, 18f, 52f, 25f),
        Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
        Ln(8f, 54f, 56f, 54f)
    ),
    "reverse_fly" to listOf(
        Ci(38f, 16f, 3.5f), Ln(36f, 19f, 24f, 31f), Ln(24f, 31f, 24f, 54f),
        Ln(30f, 25f, 16f, 18f), Ln(32f, 23f, 46f, 29f),
        Ln(14f, 15f, 15f, 22f), Ln(47f, 26f, 48f, 33f), Ln(8f, 54f, 56f, 54f)
    ),
    "face_pull" to listOf(
        Ci(25f, 19f, 3.5f), Ln(25f, 23f, 25f, 42f),
        Pl(listOf(25f to 42f, 21f to 54f)), Pl(listOf(25f to 42f, 31f to 54f)),
        Ln(25f, 25f, 39f, 21f), Ln(39f, 21f, 54f, 16f), Ci(56f, 15f, 2f),
        Ln(38f, 17f, 40f, 25f), Ln(8f, 54f, 56f, 54f)
    ),
    "curl" to listOf(
        Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
        Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
        Ln(32f, 21f, 25f, 31f), Ln(25f, 31f, 22f, 21f), Ln(15f, 21f, 29f, 21f),
        Ln(8f, 54f, 56f, 54f)
    ),
    "preacher" to listOf(
        Ci(26f, 15f, 3.5f), Ln(26f, 19f, 26f, 36f), Ln(26f, 23f, 36f, 31f),
        Ln(36f, 31f, 34f, 20f), Ln(19f, 40f, 45f, 27f), Ln(32f, 34f, 32f, 54f)
    ),
    "skull" to listOf(
        Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f),
        Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
        Pl(listOf(42f to 38f, 48f to 44f)),
        Ln(30f, 38f, 30f, 26f), Ln(30f, 26f, 21f, 21f), Ln(17f, 17f, 24f, 25f)
    ),
    "pushdown" to listOf(
        Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
        Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
        Ln(27f, 23f, 36f, 31f), Ln(36f, 31f, 40f, 40f),
        Ln(44f, 8f, 40f, 40f), Ln(35f, 41f, 45f, 39f)
    ),
    "plank" to listOf(
        Ci(13f, 33f, 3.5f), Ln(17f, 36f, 44f, 42f), Ln(19f, 38f, 19f, 50f),
        Ln(19f, 50f, 28f, 50f), Ln(44f, 42f, 53f, 52f), Ln(8f, 54f, 56f, 54f)
    ),
    "crunch" to listOf(
        Ci(28f, 20f, 3.5f), Pa("M30 24 C 37 28, 37 38, 30 42"),
        Pl(listOf(30f to 42f, 40f to 44f, 45f to 52f)),
        Ln(26f, 24f, 23f, 14f), Ln(23f, 14f, 16f, 7f), Ln(8f, 54f, 56f, 54f)
    ),
    "leg_raise" to listOf(
        Ln(14f, 10f, 50f, 10f), Ci(30f, 19f, 3.5f), Ln(30f, 23f, 30f, 38f),
        Ln(30f, 25f, 23f, 10f), Ln(30f, 25f, 37f, 10f), Ln(30f, 38f, 45f, 35f)
    ),
    "ab_wheel" to listOf(
        Ci(18f, 27f, 3.5f), Ln(21f, 30f, 38f, 41f),
        Pl(listOf(38f to 41f, 43f to 47f, 41f to 54f)),
        Ci(15f, 47f, 5f), Ln(21f, 32f, 16f, 42f), Ln(8f, 54f, 56f, 54f)
    ),
    "generic" to listOf(
        Ln(20f, 32f, 44f, 32f),
        Rc(11f, 23f, 7f, 18f, 2f), Rc(46f, 23f, 7f, 18f, 2f)
    )
)

/** Cada ejercicio del catálogo apunta al pictograma que mejor lo representa. */
private val EX_PICTO: Map<String, String> = mapOf(
    // Pecho
    "bench" to "press_flat", "dbpress" to "press_flat", "machinepress" to "press_flat",
    "smithbench" to "press_flat", "declinebench" to "press_flat",
    "incline" to "press_incline", "inclinedb" to "press_incline",
    "cablefly" to "fly", "dbfly" to "fly", "pecdeck" to "fly", "lowcablefly" to "fly",
    "dips" to "dips", "machinedip" to "dips", "benchdip" to "dips",
    "pushup" to "plank",
    // Espalda
    "pullup" to "pullup", "assistpullup" to "pullup", "chinup" to "pullup",
    "bbrow" to "row_bent", "dbrow" to "row_bent", "tbarrow" to "row_bent",
    "pendlayrow" to "row_bent", "invrow" to "row_bent",
    "latpulldown" to "pulldown", "straightarm" to "pulldown",
    "cablerow" to "row_seated", "machinerow" to "row_seated",
    "deadlift" to "deadlift", "rdl" to "deadlift", "sumodeadlift" to "deadlift",
    "rackpull" to "deadlift", "goodmorning" to "deadlift", "backext" to "deadlift",
    // Piernas
    "squat" to "squat", "frontsquat" to "squat", "smithsquat" to "squat",
    "gobletsquat" to "squat", "sumosquat" to "squat",
    "legpress" to "leg_press", "hacksquat" to "leg_press", "sledpush" to "leg_press",
    "lunge" to "lunge", "bulgarian" to "lunge", "walkinglunge" to "lunge", "stepup" to "lunge",
    "legext" to "leg_ext", "abduction" to "leg_ext", "adduction" to "leg_ext",
    "legcurl" to "leg_curl", "nordiccurl" to "leg_curl",
    "calf" to "calf", "seatedcalf" to "calf", "presscalf" to "calf",
    // Glúteos
    "hipthrust" to "hip_thrust", "glutebridge" to "hip_thrust",
    "kickback" to "kickback", "kickbackmachine" to "kickback",
    // Hombros
    "ohp" to "ohp", "landminepress" to "ohp",
    "seateddb" to "seated_press", "arnold" to "seated_press", "machinesp" to "seated_press",
    "lateral" to "lateral", "cablelateral" to "lateral", "lateralmachine" to "lateral",
    "frontraise" to "lateral",
    "reversefly" to "reverse_fly", "reversepec" to "reverse_fly",
    "facepull" to "face_pull",
    "shrug" to "generic", "dbshrug" to "generic", "uprightrow" to "curl",
    // Bíceps
    "bbcurl" to "curl", "dbcurl" to "curl", "hammer" to "curl", "ezcurl" to "curl",
    "cablecurl" to "curl", "cablehammer" to "curl", "machinecurl" to "curl",
    "inclinecurl" to "curl",
    "preacher" to "preacher", "spidercurl" to "preacher", "concentration" to "preacher",
    // Tríceps
    "skull" to "skull", "overheaddb" to "skull",
    "pushdown" to "pushdown", "ropepushdown" to "pushdown", "overheadtri" to "pushdown",
    "kickbacktri" to "pushdown",
    "closegrip" to "press_flat",
    // Core
    "plank" to "plank",
    "cablecrunch" to "crunch", "crunch" to "crunch", "situp" to "crunch",
    "declinesitup" to "crunch", "russiantwist" to "crunch", "machinecrunch" to "crunch",
    "woodchopper" to "pushdown",
    "legraise" to "leg_raise", "abwheel" to "ab_wheel",
    // Ampliación a 150 (v2.9)
    "crossover" to "fly", "inclinemachine" to "press_incline", "floorpress" to "press_flat",
    "pullover" to "skull", "weightedpushup" to "plank", "declinedb" to "press_flat",
    "chestrow" to "row_seated", "sealrow" to "row_bent", "meadowsrow" to "row_bent",
    "closegrippulldown" to "pulldown", "trapbardeadlift" to "deadlift",
    "machinepullover" to "pulldown", "renegaderow" to "plank",
    "boxsquat" to "squat", "pistolsquat" to "squat", "sissysquat" to "squat",
    "beltsquat" to "squat", "seatedlegcurl" to "leg_curl", "stiffdeadlift" to "deadlift",
    "singlelegrdl" to "deadlift", "reverselunge" to "lunge", "donkeycalf" to "calf",
    "wallsit" to "squat", "jumpsquat" to "squat",
    "pullthrough" to "deadlift", "frogpump" to "hip_thrust", "singlehipthrust" to "hip_thrust",
    "curtsylunge" to "lunge", "lateralwalk" to "lunge",
    "pushpress" to "ohp", "smithpress" to "ohp", "platefrontraise" to "lateral",
    "dbuprightrow" to "curl", "bandpullapart" to "reverse_fly", "yraise" to "lateral",
    "reversecurl" to "curl", "curl21s" to "curl", "dragcurl" to "curl",
    "zottman" to "curl", "bayesiancurl" to "curl",
    "diamondpushup" to "plank", "onearmpushdown" to "pushdown", "jmpress" to "skull",
    "dbskull" to "skull", "tatepress" to "skull",
    "sideplank" to "plank", "mountainclimber" to "plank", "deadbug" to "leg_raise",
    "birddog" to "plank", "bicyclecrunch" to "crunch"
)

private val pathCache = HashMap<String, Path>()

private fun pathFor(d: String): Path =
    pathCache.getOrPut(d) { PathParser().parsePathString(d).toPath() }

private fun DrawScope.drawPicto(els: List<El>, color: Color, width: Float = 3f) {
    val stroke = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    els.forEach { el ->
        when (el) {
            is Ln -> drawLine(
                color, Offset(el.x1, el.y1), Offset(el.x2, el.y2),
                strokeWidth = width, cap = StrokeCap.Round
            )
            is Ci -> drawCircle(color, el.r, Offset(el.cx, el.cy), style = stroke)
            is Pl -> {
                val path = Path()
                el.pts.forEachIndexed { i, (x, y) ->
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color, style = stroke)
            }
            is Pa -> drawPath(pathFor(el.d), color, style = stroke)
            is Rc -> drawRoundRect(
                color, Offset(el.x, el.y), Size(el.w, el.h),
                CornerRadius(el.rx, el.rx), style = stroke
            )
        }
    }
}

/*
 * Poses de animación: cada pictograma se separa en el EQUIPO fijo (bg, se
 * dibuja tenue para no competir con el cuerpo) y el CUERPO+CARGA en dos
 * poses: a = inicio del movimiento, b = final. Las listas a y b son
 * estructuralmente idénticas (mismos tipos en el mismo orden) para poder
 * interpolarlas punto a punto. Los muñecos llevan cuerpo completo (cabeza,
 * tronco, brazos y piernas) para que el ejercicio se entienda de un vistazo.
 * `eq` marca los índices de a/b que son EQUIPO MÓVIL (la barra, las
 * mancuernas, la cuerda...): se interpolan igual que el cuerpo pero se
 * pintan en el color de equipo, no en el del grupo muscular.
 * `bp` clasifica cada índice de a/b como parte del cuerpo: H cabeza,
 * T torso, A brazo, L pierna, G equipo (=eq), X sin clasificar. Da el
 * grosor de silueta a cada trazo y permite ENCENDER el músculo que
 * trabaja (el grupo del ejercicio) dejando el resto del cuerpo apagado.
 */
private class AnimPicto(
    val bg: List<El>,
    val a: List<El>,
    val b: List<El>,
    val eq: Set<Int> = emptySet(),
    val bp: String = ""
)

/*
 * El mapa ANIM se arma concatenando varias funciones: un solo mapOf con
 * ~150 entradas generaría un inicializador que supera el límite de 64 KB
 * por método de la JVM.
 */
private val ANIM: Map<String, AnimPicto> =
    animsClasicas() + animsPropias() + animsUnicas1() + animsUnicas2() + animsUnicas3()

private fun animsClasicas(): Map<String, AnimPicto> = mapOf(
    "press_flat" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 24f), Ln(33f, 38f, 33f, 24f), Ln(17f, 24f, 45f, 24f),
            Ci(19f, 24f, 2.5f), Ci(43f, 24f, 2.5f)
        ),
        b = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 31f), Ln(33f, 38f, 33f, 31f), Ln(17f, 31f, 45f, 31f),
            Ci(19f, 31f, 2.5f), Ci(43f, 31f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLALGGG"),
    "press_incline" to AnimPicto(
        bg = listOf(Ln(11f, 29f, 28f, 47f), Ln(34f, 42f, 34f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 23f, 23f), Ln(25f, 37f, 28f, 27f), Ln(16f, 20f, 38f, 26f),
            Ci(18f, 20.5f, 2.5f), Ci(36f, 25.5f, 2.5f)
        ),
        b = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 26f, 16f), Ln(25f, 37f, 31f, 20f), Ln(19f, 13f, 41f, 19f),
            Ci(21f, 13.5f, 2.5f), Ci(39f, 18.5f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "fly" to AnimPicto(
        // Poleas: torres a los lados y cables hasta las manos
        bg = listOf(
            Ln(8f, 8f, 8f, 54f), Ln(56f, 8f, 56f, 54f),
            Ci(8f, 30f, 1.8f), Ci(56f, 30f, 1.8f)
        ),
        a = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 22f to 26f, 13f to 33f)),
            Pl(listOf(32f to 24f, 42f to 26f, 51f to 33f)),
            Ln(11f, 35f, 15f, 31f), Ln(53f, 35f, 49f, 31f),
            Ln(13f, 33f, 8f, 30f), Ln(51f, 33f, 56f, 30f)
        ),
        b = listOf(
            // Las manos se JUNTAN delante del pecho (arco horizontal), no arriba
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 25f to 23f, 29f to 26f)),
            Pl(listOf(32f to 24f, 39f to 23f, 35f to 26f)),
            Ln(27f, 28f, 31f, 24f), Ln(37f, 28f, 33f, 24f),
            Ln(29f, 26f, 8f, 30f), Ln(35f, 26f, 56f, 30f)
        )
    , eq = setOf(6, 7, 8, 9), bp = "HTLLAAGGGG"),
    "db_fly" to AnimPicto(
        // Vista cenital: tumbado en el banco, mancuernas abren y cierran
        bg = listOf(Rc(26f, 6f, 12f, 46f, 3f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 38f),
            Pl(listOf(32f to 38f, 29f to 50f)), Pl(listOf(32f to 38f, 35f to 50f)),
            Pl(listOf(32f to 22f, 22f to 24f, 13f to 28f)),
            Pl(listOf(32f to 22f, 42f to 24f, 51f to 28f)),
            Ci(11f, 29f, 2.5f), Ci(53f, 29f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 38f),
            Pl(listOf(32f to 38f, 29f to 50f)), Pl(listOf(32f to 38f, 35f to 50f)),
            Pl(listOf(32f to 22f, 26f to 14f, 24f to 8f)),
            Pl(listOf(32f to 22f, 38f to 14f, 40f to 8f)),
            Ci(23f, 6f, 2.5f), Ci(41f, 6f, 2.5f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "dips" to AnimPicto(
        bg = listOf(
            Ln(12f, 26f, 24f, 26f), Ln(40f, 26f, 52f, 26f),
            Ln(15f, 26f, 15f, 54f), Ln(49f, 26f, 49f, 54f)
        ),
        a = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 38f),
            Ln(32f, 22f, 23f, 26f), Ln(32f, 22f, 41f, 26f),
            Pl(listOf(32f to 38f, 27f to 46f, 32f to 50f))
        ),
        b = listOf(
            Ci(32f, 20f, 3.5f), Ln(32f, 24f, 32f, 44f),
            Ln(32f, 28f, 23f, 26f), Ln(32f, 28f, 41f, 26f),
            Pl(listOf(32f to 44f, 27f to 52f, 32f to 56f))
        )
    , bp = "HTAAL"),
    "pullup" to AnimPicto(
        bg = listOf(Ln(12f, 11f, 52f, 11f)),
        a = listOf(
            Ci(32f, 22f, 3.5f), Ln(32f, 26f, 32f, 44f),
            Ln(32f, 28f, 24f, 11f), Ln(32f, 28f, 40f, 11f),
            Pl(listOf(32f to 44f, 27f to 52f, 32f to 56f))
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 35f),
            Ln(32f, 19f, 24f, 11f), Ln(32f, 19f, 40f, 11f),
            Pl(listOf(32f to 35f, 27f to 43f, 32f to 47f))
        )
    , bp = "HTAAL"),
    "row_bent" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(44f, 20f, 3.5f), Ln(41f, 23f, 23f, 33f), Ln(23f, 33f, 23f, 54f),
            Ln(34f, 28f, 36f, 43f), Ln(37f, 27f, 39f, 43f), Ln(24f, 43f, 48f, 43f),
            Ci(26f, 43f, 2.5f), Ci(46f, 43f, 2.5f)
        ),
        b = listOf(
            Ci(44f, 20f, 3.5f), Ln(41f, 23f, 23f, 33f), Ln(23f, 33f, 23f, 54f),
            Ln(34f, 28f, 34f, 33f), Ln(37f, 27f, 37f, 33f), Ln(22f, 33f, 46f, 33f),
            Ci(24f, 33f, 2.5f), Ci(44f, 33f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "pulldown" to AnimPicto(
        bg = listOf(Ln(28f, 7f, 36f, 7f), Ln(23f, 48f, 38f, 48f)),
        a = listOf(
            Ln(32f, 7f, 32f, 13f), Ln(19f, 13f, 45f, 13f), Ci(32f, 23f, 3.5f),
            Ln(32f, 27f, 32f, 42f), Ln(32f, 29f, 23f, 14f), Ln(32f, 29f, 41f, 14f),
            Pl(listOf(32f to 42f, 42f to 43f, 43f to 54f))
        ),
        b = listOf(
            Ln(32f, 7f, 32f, 27f), Ln(19f, 27f, 45f, 27f), Ci(32f, 23f, 3.5f),
            Ln(32f, 27f, 32f, 42f), Ln(32f, 29f, 23f, 28f), Ln(32f, 29f, 41f, 28f),
            Pl(listOf(32f to 42f, 42f to 43f, 43f to 54f))
        )
    , eq = setOf(0, 1), bp = "GGHTAAL"),
    "row_seated" to AnimPicto(
        bg = listOf(Ln(18f, 48f, 34f, 48f), Rc(53f, 24f, 7f, 14f, 1f)),
        a = listOf(
            Ci(26f, 20f, 3.5f), Ln(26f, 24f, 26f, 42f),
            Pl(listOf(26f to 42f, 40f to 44f, 46f to 52f)),
            Ln(26f, 30f, 42f, 32f), Ln(42f, 32f, 56f, 32f), Ln(42f, 28f, 42f, 36f)
        ),
        b = listOf(
            Ci(26f, 20f, 3.5f), Ln(26f, 24f, 26f, 42f),
            Pl(listOf(26f to 42f, 40f to 44f, 46f to 52f)),
            Ln(26f, 30f, 31f, 31f), Ln(31f, 32f, 56f, 32f), Ln(31f, 28f, 31f, 36f)
        )
    , eq = setOf(4, 5), bp = "HTLAGG"),
    "db_row" to AnimPicto(
        // Remo con mancuerna: rodilla y mano apoyadas en el banco
        bg = listOf(
            Ln(28f, 46f, 56f, 46f), Ln(32f, 46f, 32f, 54f), Ln(52f, 46f, 52f, 54f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(15f, 17f, 3.5f), Ln(18f, 20f, 38f, 28f), Ln(24f, 22f, 33f, 45f),
            Ln(38f, 28f, 45f, 44f), Ln(45f, 44f, 53f, 46f),
            Pl(listOf(38f to 28f, 36f to 42f, 35f to 54f)),
            Pl(listOf(22f to 23f, 20f to 33f, 19f to 42f)),
            Ci(19f, 45f, 2.5f)
        ),
        b = listOf(
            Ci(15f, 17f, 3.5f), Ln(18f, 20f, 38f, 28f), Ln(24f, 22f, 33f, 45f),
            Ln(38f, 28f, 45f, 44f), Ln(45f, 44f, 53f, 46f),
            Pl(listOf(38f to 28f, 36f to 42f, 35f to 54f)),
            Pl(listOf(22f to 23f, 21f to 30f, 21f to 33f)),
            Ci(21f, 36f, 2.5f)
        )
    , eq = setOf(7), bp = "HTALLLAG"),
    "deadlift" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(40f, 17f, 3.5f), Ln(38f, 20f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(34f, 26f, 35f, 44f), Ln(37f, 25f, 38f, 44f), Ln(20f, 44f, 49f, 44f),
            Ci(23f, 44f, 4f), Ci(46f, 44f, 4f)
        ),
        b = listOf(
            Ci(28f, 10f, 3.5f), Ln(27f, 14f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(27f, 20f, 29f, 31f), Ln(30f, 19f, 32f, 31f), Ln(15f, 31f, 44f, 31f),
            Ci(18f, 31f, 4f), Ci(41f, 31f, 4f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 10f, 3.5f), Ln(16f, 17f, 48f, 17f),
            Ci(18f, 17f, 2.5f), Ci(46f, 17f, 2.5f), Ln(32f, 17f, 31f, 33f),
            Ln(32f, 19f, 24f, 17f), Ln(32f, 19f, 40f, 17f),
            Pl(listOf(31f to 33f, 35f to 44f, 34f to 54f))
        ),
        b = listOf(
            Ci(32f, 15f, 3.5f), Ln(16f, 23f, 48f, 23f),
            Ci(18f, 23f, 2.5f), Ci(46f, 23f, 2.5f), Ln(32f, 23f, 29f, 37f),
            Ln(32f, 25f, 24f, 23f), Ln(32f, 25f, 40f, 23f),
            Pl(listOf(29f to 37f, 42f to 44f, 36f to 54f))
        )
    , eq = setOf(1, 2, 3), bp = "HGGGTAAL"),
    "leg_press" to AnimPicto(
        bg = listOf(Ln(8f, 30f, 13f, 44f), Ln(12f, 46f, 31f, 52f)),
        a = listOf(
            Ci(14f, 35f, 3.5f), Ln(17f, 38f, 29f, 46f), Ln(18f, 40f, 24f, 45f),
            Pl(listOf(29f to 46f, 34f to 40f, 39f to 29f)),
            Ln(34f, 21f, 45f, 34f)
        ),
        b = listOf(
            Ci(14f, 35f, 3.5f), Ln(17f, 38f, 29f, 46f), Ln(18f, 40f, 24f, 45f),
            Pl(listOf(29f to 46f, 38f to 36f, 46f to 27f)),
            Ln(41f, 19f, 52f, 32f)
        )
    , eq = setOf(4), bp = "HTALG"),
    "lunge" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 10f, 3.5f), Ln(30f, 14f, 30f, 31f),
            Pl(listOf(30f to 31f, 26f to 43f, 25f to 54f)),
            Pl(listOf(30f to 31f, 35f to 43f, 37f to 54f)),
            Ln(24f, 20f, 24f, 35f), Ln(36f, 20f, 36f, 35f),
            Ln(20f, 35f, 28f, 35f), Ln(32f, 35f, 40f, 35f)
        ),
        b = listOf(
            Ci(30f, 13f, 3.5f), Ln(30f, 17f, 30f, 34f),
            Pl(listOf(30f to 34f, 20f to 42f, 20f to 54f)),
            Pl(listOf(30f to 34f, 42f to 44f, 49f to 54f)),
            Ln(24f, 23f, 24f, 38f), Ln(36f, 23f, 36f, 38f),
            Ln(20f, 38f, 28f, 38f), Ln(32f, 38f, 40f, 38f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "leg_ext" to AnimPicto(
        bg = listOf(Ln(15f, 44f, 34f, 44f), Ln(19f, 44f, 19f, 54f), Ln(30f, 44f, 30f, 54f)),
        a = listOf(
            Ci(24f, 16f, 3.5f), Ln(24f, 20f, 24f, 38f), Ln(24f, 24f, 20f, 42f),
            Ln(24f, 38f, 27f, 51f),
            Pl(listOf(24f to 38f, 36f to 42f, 41f to 52f)), Ci(40f, 50f, 3f)
        ),
        b = listOf(
            Ci(24f, 16f, 3.5f), Ln(24f, 20f, 24f, 38f), Ln(24f, 24f, 20f, 42f),
            Ln(24f, 38f, 27f, 51f),
            Pl(listOf(24f to 38f, 38f to 40f, 52f to 34f)), Ci(50f, 36f, 3f)
        )
    , eq = setOf(5), bp = "HTALLG"),
    "leg_curl" to AnimPicto(
        bg = listOf(Ln(10f, 42f, 54f, 42f), Ln(14f, 42f, 14f, 52f), Ln(50f, 42f, 50f, 52f)),
        a = listOf(
            Ci(13f, 35f, 3.5f), Ln(17f, 37f, 38f, 38f), Ln(17f, 38f, 13f, 42f),
            Pl(listOf(38f to 38f, 47f to 39f, 55f to 41f)), Ci(53f, 40f, 3f)
        ),
        b = listOf(
            Ci(13f, 35f, 3.5f), Ln(17f, 37f, 38f, 38f), Ln(17f, 38f, 13f, 42f),
            Pl(listOf(38f to 38f, 46f to 38f, 44f to 24f)), Ci(44f, 26f, 3f)
        )
    , eq = setOf(4), bp = "HTALG"),
    "calf" to AnimPicto(
        bg = listOf(Rc(32f, 50f, 14f, 4f, 1f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 38f),
            Ln(32f, 20f, 29f, 31f), Ln(32f, 20f, 35f, 31f),
            Ln(32f, 38f, 33f, 46f), Ln(29f, 50f, 37f, 45f)
        ),
        b = listOf(
            Ci(32f, 7f, 3.5f), Ln(32f, 11f, 32f, 34f),
            Ln(32f, 16f, 29f, 27f), Ln(32f, 16f, 35f, 27f),
            Ln(32f, 34f, 33f, 42f), Ln(29f, 49f, 37f, 41f)
        )
    , bp = "HTAALL"),
    "hip_thrust" to AnimPicto(
        bg = listOf(Ln(8f, 30f, 20f, 30f), Ln(11f, 30f, 11f, 46f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 22f, 3.5f), Ln(15f, 26f, 32f, 36f), Ln(17f, 27f, 30f, 32f),
            Ci(32f, 31f, 3.5f),
            Pl(listOf(32f to 36f, 43f to 43f, 43f to 52f))
        ),
        b = listOf(
            Ci(12f, 22f, 3.5f), Ln(15f, 26f, 32f, 28f), Ln(17f, 27f, 30f, 24f),
            Ci(32f, 23f, 3.5f),
            Pl(listOf(32f to 28f, 43f to 38f, 43f to 52f))
        )
    , eq = setOf(3), bp = "HTAGL"),
    "kickback" to AnimPicto(
        bg = listOf(Ln(12f, 18f, 12f, 54f), Ci(12f, 52f, 1.8f)),
        a = listOf(
            Ci(24f, 17f, 3.5f), Ln(24f, 21f, 26f, 38f), Ln(24f, 26f, 13f, 29f),
            Ln(26f, 38f, 24f, 54f), Pl(listOf(26f to 38f, 31f to 46f, 33f to 54f)),
            Ln(33f, 54f, 57f, 51f), Ln(33f, 54f, 12f, 52f)
        ),
        b = listOf(
            Ci(24f, 17f, 3.5f), Ln(24f, 21f, 26f, 38f), Ln(24f, 26f, 13f, 29f),
            Ln(26f, 38f, 24f, 54f), Pl(listOf(26f to 38f, 38f to 44f, 50f to 40f)),
            Ln(50f, 40f, 57f, 51f), Ln(50f, 40f, 12f, 52f)
        )
    , bp = "HTALLLL"),
    "ohp" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 21f, 3.5f), Ln(32f, 25f, 32f, 42f),
            Pl(listOf(32f to 42f, 27f to 54f)), Pl(listOf(32f to 42f, 38f to 54f)),
            Ln(32f, 27f, 25f, 26f), Ln(32f, 27f, 39f, 26f), Ln(18f, 26f, 46f, 26f),
            Ci(20f, 26f, 2.5f), Ci(44f, 26f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 21f, 3.5f), Ln(32f, 25f, 32f, 42f),
            Pl(listOf(32f to 42f, 27f to 54f)), Pl(listOf(32f to 42f, 38f to 54f)),
            Ln(32f, 27f, 24f, 12f), Ln(32f, 27f, 40f, 12f), Ln(17f, 12f, 47f, 12f),
            Ci(19f, 12f, 2.5f), Ci(45f, 12f, 2.5f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    "seated_press" to AnimPicto(
        bg = listOf(Ln(21f, 44f, 34f, 44f), Ln(25f, 44f, 25f, 54f)),
        a = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Ln(30f, 23f, 22f, 20f), Ln(30f, 23f, 38f, 20f),
            Ln(18f, 18f, 25f, 22f), Ln(35f, 22f, 42f, 18f),
            Ci(17f, 17f, 2f), Ci(43f, 17f, 2f)
        ),
        b = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Ln(30f, 23f, 22f, 11f), Ln(30f, 23f, 38f, 11f),
            Ln(18f, 9f, 25f, 13f), Ln(35f, 13f, 42f, 9f),
            Ci(17f, 8f, 2f), Ci(43f, 8f, 2f)
        )
    , eq = setOf(5, 6, 7, 8), bp = "HTLAAGGGG"),
    "lateral" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Ln(32f, 23f, 21f, 35f), Ln(32f, 23f, 43f, 35f),
            Ln(19f, 33f, 19f, 40f), Ln(45f, 33f, 45f, 40f),
            Ci(19f, 36f, 2.2f), Ci(45f, 36f, 2.2f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f))
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Ln(32f, 23f, 14f, 21f), Ln(32f, 23f, 50f, 21f),
            Ln(12f, 18f, 12f, 25f), Ln(52f, 18f, 52f, 25f),
            Ci(12f, 21f, 2.2f), Ci(52f, 21f, 2.2f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f))
        )
    , eq = setOf(4, 5, 6, 7), bp = "HTAAGGGGLL"),
    "reverse_fly" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(38f, 16f, 3.5f), Ln(36f, 19f, 24f, 31f), Ln(24f, 31f, 24f, 54f),
            Ln(30f, 25f, 27f, 35f), Ln(32f, 23f, 35f, 35f),
            Ln(25f, 33f, 26f, 40f), Ln(33f, 33f, 34f, 40f),
            Ci(25.5f, 36.5f, 2f), Ci(33.5f, 36.5f, 2f)
        ),
        b = listOf(
            Ci(38f, 16f, 3.5f), Ln(36f, 19f, 24f, 31f), Ln(24f, 31f, 24f, 54f),
            Ln(30f, 25f, 16f, 18f), Ln(32f, 23f, 46f, 29f),
            Ln(14f, 15f, 15f, 22f), Ln(47f, 26f, 48f, 33f),
            Ci(14.5f, 18.5f, 2f), Ci(47.5f, 29.5f, 2f)
        )
    , eq = setOf(5, 6, 7, 8), bp = "HTLAAGGGG"),
    "face_pull" to AnimPicto(
        bg = listOf(Ci(56f, 15f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(25f, 19f, 3.5f), Ln(25f, 23f, 25f, 42f),
            Pl(listOf(25f to 42f, 21f to 54f)), Pl(listOf(25f to 42f, 31f to 54f)),
            Ln(25f, 25f, 43f, 18f), Ln(25f, 27f, 43f, 20f), Ln(43f, 18f, 54f, 16f),
            Ln(42f, 14f, 44f, 22f)
        ),
        b = listOf(
            Ci(25f, 19f, 3.5f), Ln(25f, 23f, 25f, 42f),
            Pl(listOf(25f to 42f, 21f to 54f)), Pl(listOf(25f to 42f, 31f to 54f)),
            Ln(25f, 25f, 32f, 21f), Ln(25f, 27f, 32f, 23f), Ln(32f, 21f, 54f, 16f),
            Ln(31f, 17f, 33f, 25f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 24f, 43f), Ln(28f, 32f, 27f, 43f), Ln(17f, 43f, 31f, 43f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 22f, 21f), Ln(28f, 32f, 25f, 22f), Ln(15f, 21f, 29f, 21f)
        )
    , eq = setOf(8), bp = "HTLLAAALG"),
    "preacher" to AnimPicto(
        bg = listOf(Ln(19f, 40f, 45f, 27f), Ln(32f, 34f, 32f, 54f)),
        a = listOf(
            Ci(26f, 15f, 3.5f), Ln(26f, 19f, 26f, 36f), Ln(26f, 23f, 36f, 31f),
            Ln(36f, 31f, 45f, 25f), Ln(43f, 22f, 47f, 28f)
        ),
        b = listOf(
            Ci(26f, 15f, 3.5f), Ln(26f, 19f, 26f, 36f), Ln(26f, 23f, 36f, 31f),
            Ln(36f, 31f, 34f, 20f), Ln(32f, 17f, 36f, 23f)
        )
    , eq = setOf(4), bp = "HTAAG"),
    "skull" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(30f, 38f, 30f, 26f), Ln(30f, 26f, 32f, 14f), Ln(28f, 11f, 36f, 15f)
        ),
        b = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(30f, 38f, 30f, 26f), Ln(30f, 26f, 21f, 21f), Ln(17f, 17f, 24f, 25f)
        )
    , eq = setOf(5), bp = "HTLAAG"),
    "pushdown" to AnimPicto(
        bg = listOf(Ln(41f, 6f, 47f, 6f), Ln(49f, 4f, 49f, 54f)),
        a = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 36f, 31f), Ln(36f, 31f, 39f, 24f),
            Ln(44f, 8f, 39f, 24f), Ln(34f, 25f, 44f, 23f)
        ),
        b = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 36f, 31f), Ln(36f, 31f, 40f, 40f),
            Ln(44f, 8f, 40f, 40f), Ln(35f, 41f, 45f, 39f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "plank" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(13f, 33f, 3.5f), Ln(17f, 36f, 44f, 42f), Ln(19f, 38f, 19f, 50f),
            Ln(19f, 50f, 28f, 50f), Ln(44f, 42f, 53f, 52f)
        ),
        b = listOf(
            Ci(13f, 31f, 3.5f), Ln(17f, 34f, 44f, 41f), Ln(19f, 36f, 19f, 50f),
            Ln(19f, 50f, 28f, 50f), Ln(44f, 41f, 53f, 52f)
        )
    , bp = "HTAAL"),
    "crunch" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(17f, 34f, 3.5f), Pl(listOf(19f to 36f, 25f to 40f, 30f to 42f)),
            Ln(21f, 37f, 15f, 32f),
            Pl(listOf(30f to 42f, 40f to 44f, 45f to 52f))
        ),
        b = listOf(
            Ci(25f, 25f, 3.5f), Pl(listOf(27f to 28f, 29f to 36f, 30f to 42f)),
            Ln(28f, 30f, 22f, 24f),
            Pl(listOf(30f to 42f, 40f to 44f, 45f to 52f))
        )
    , bp = "HTAL"),
    "leg_raise" to AnimPicto(
        bg = listOf(Ln(14f, 10f, 50f, 10f)),
        a = listOf(
            Ci(30f, 19f, 3.5f), Ln(30f, 23f, 30f, 38f),
            Ln(30f, 25f, 23f, 10f), Ln(30f, 25f, 37f, 10f), Ln(30f, 38f, 32f, 53f)
        ),
        b = listOf(
            Ci(30f, 19f, 3.5f), Ln(30f, 23f, 30f, 38f),
            Ln(30f, 25f, 23f, 10f), Ln(30f, 25f, 37f, 10f), Ln(30f, 38f, 45f, 35f)
        )
    , bp = "HTAAL"),
    "ab_wheel" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(18f, 27f, 3.5f), Ln(21f, 30f, 38f, 41f),
            Pl(listOf(38f to 41f, 43f to 47f, 41f to 54f)),
            Ci(15f, 47f, 5f), Ln(21f, 32f, 16f, 42f)
        ),
        b = listOf(
            Ci(14f, 33f, 3.5f), Ln(17f, 36f, 38f, 43f),
            Pl(listOf(38f to 43f, 43f to 48f, 41f to 54f)),
            Ci(8f, 49f, 5f), Ln(17f, 38f, 9f, 45f)
        )
    , eq = setOf(3), bp = "HTLGA"),
    "shrug" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 22f, 25f, 36f), Ln(32f, 22f, 39f, 36f), Ln(18f, 36f, 46f, 36f),
            Ci(20f, 36f, 2.5f), Ci(44f, 36f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 19f, 25f, 33f), Ln(32f, 19f, 39f, 33f), Ln(18f, 33f, 46f, 33f),
            Ci(20f, 33f, 2.5f), Ci(44f, 33f, 2.5f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
)

// ——— Animaciones propias (v2.22): ejercicios que antes reutilizaban
// una animación de otra familia y no se parecían al movimiento real ———
private fun animsPropias(): Map<String, AnimPicto> = mapOf(
    "pushup" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(11f, 26f, 3.5f), Ln(15f, 29f, 46f, 42f), Ln(46f, 42f, 53f, 52f),
            Pl(listOf(20f to 31f, 21f to 41f, 22f to 52f)),
            Pl(listOf(26f to 30f, 27f to 41f, 28f to 52f))
        ),
        b = listOf(
            Ci(11f, 38f, 3.5f), Ln(15f, 41f, 46f, 46f), Ln(46f, 46f, 53f, 52f),
            Pl(listOf(19f to 43f, 14f to 48f, 22f to 52f)),
            Pl(listOf(25f to 44f, 20f to 50f, 28f to 52f))
        )
    , bp = "HTLAA"),
    "upright_row" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 20f, 29f to 30f, 28f to 39f)),
            Pl(listOf(32f to 20f, 35f to 30f, 36f to 39f)),
            Ln(22f, 40f, 42f, 40f), Ci(20f, 40f, 2f), Ci(44f, 40f, 2f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 20f, 23f to 18f, 28f to 19f)),
            Pl(listOf(32f to 20f, 41f to 18f, 36f to 19f)),
            Ln(22f, 19f, 42f, 19f), Ci(20f, 19f, 2f), Ci(44f, 19f, 2f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    "hip_side" to AnimPicto(
        bg = listOf(Ln(24f, 46f, 40f, 46f), Ln(28f, 46f, 28f, 54f), Ln(36f, 46f, 36f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 36f),
            Ln(32f, 22f, 26f, 34f), Ln(32f, 22f, 38f, 34f),
            Ln(32f, 36f, 28f, 45f), Ln(28f, 45f, 28f, 54f),
            Ln(32f, 36f, 36f, 45f), Ln(36f, 45f, 36f, 54f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 36f),
            Ln(32f, 22f, 26f, 34f), Ln(32f, 22f, 38f, 34f),
            Ln(32f, 36f, 19f, 43f), Ln(19f, 43f, 17f, 54f),
            Ln(32f, 36f, 45f, 43f), Ln(45f, 43f, 47f, 54f)
        )
    , bp = "HTAALLLL"),
    "overhead_tri" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 26f to 54f)), Pl(listOf(30f to 42f, 35f to 54f)),
            Ln(30f, 22f, 36f, 12f), Ln(36f, 12f, 25f, 13f), Ln(23f, 9f, 24f, 17f),
            Ci(23.5f, 10f, 2f)
        ),
        b = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 26f to 54f)), Pl(listOf(30f to 42f, 35f to 54f)),
            Ln(30f, 22f, 36f, 12f), Ln(36f, 12f, 38f, 3f), Ln(34f, 2f, 42f, 3f),
            Ci(36f, 2.5f, 2f)
        )
    , eq = setOf(7), bp = "HTLLAAAG"),
    "tri_kickback" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(45f, 17f, 3.5f), Ln(42f, 20f, 26f, 30f),
            Pl(listOf(26f to 30f, 24f to 42f, 23f to 54f)),
            Pl(listOf(26f to 30f, 30f to 42f, 31f to 54f)),
            Ln(38f, 25f, 46f, 32f), Ln(46f, 32f, 44f, 43f), Ln(41f, 42f, 47f, 44f),
            Ci(44f, 43f, 2f)
        ),
        b = listOf(
            Ci(45f, 17f, 3.5f), Ln(42f, 20f, 26f, 30f),
            Pl(listOf(26f to 30f, 24f to 42f, 23f to 54f)),
            Pl(listOf(26f to 30f, 30f to 42f, 31f to 54f)),
            Ln(38f, 25f, 46f, 32f), Ln(46f, 32f, 57f, 29f), Ln(56f, 26f, 58f, 32f),
            Ci(57f, 29f, 2f)
        )
    , eq = setOf(7), bp = "HTLLAAAG"),
    "front_raise" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(26f, 12f, 3.5f), Ln(26f, 16f, 26f, 40f),
            Pl(listOf(26f to 40f, 22f to 54f)), Pl(listOf(26f to 40f, 31f to 54f)),
            Ln(26f, 20f, 31f, 36f), Ln(28f, 38f, 34f, 35f), Ci(31f, 36.5f, 2.2f)
        ),
        b = listOf(
            Ci(26f, 12f, 3.5f), Ln(26f, 16f, 26f, 40f),
            Pl(listOf(26f to 40f, 22f to 54f)), Pl(listOf(26f to 40f, 31f to 54f)),
            Ln(26f, 20f, 44f, 18f), Ln(44f, 14f, 45f, 22f), Ci(44.5f, 18f, 2.2f)
        )
    , eq = setOf(5, 6), bp = "HTLLAGG"),
    "straight_arm" to AnimPicto(
        bg = listOf(Ci(53f, 7f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(22f, 13f, 3.5f), Ln(22f, 17f, 22f, 42f),
            Pl(listOf(22f to 42f, 18f to 54f)), Pl(listOf(22f to 42f, 27f to 54f)),
            Ln(22f, 21f, 40f, 11f), Ln(38f, 8f, 42f, 14f), Ln(41f, 11f, 53f, 7f)
        ),
        b = listOf(
            Ci(22f, 13f, 3.5f), Ln(22f, 17f, 22f, 42f),
            Pl(listOf(22f to 42f, 18f to 54f)), Pl(listOf(22f to 42f, 27f to 54f)),
            Ln(22f, 21f, 38f, 41f), Ln(35f, 39f, 40f, 44f), Ln(39f, 41f, 53f, 7f)
        )
    , eq = setOf(5, 6), bp = "HTLLAGG"),
    "chop" to AnimPicto(
        bg = listOf(Ci(55f, 7f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 13f, 3.5f), Ln(30f, 17f, 30f, 40f),
            Pl(listOf(30f to 40f, 25f to 54f)), Pl(listOf(30f to 40f, 36f to 54f)),
            Ln(30f, 20f, 45f, 10f), Ln(30f, 22f, 46f, 13f), Ln(46f, 11f, 55f, 7f)
        ),
        b = listOf(
            Ci(30f, 13f, 3.5f), Ln(30f, 17f, 30f, 40f),
            Pl(listOf(30f to 40f, 25f to 54f)), Pl(listOf(30f to 40f, 36f to 54f)),
            Ln(30f, 20f, 15f, 36f), Ln(30f, 22f, 16f, 39f), Ln(16f, 37f, 55f, 7f)
        )
    , bp = "HTLLAAA"),
    "good_morning" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 9f, 3.5f), Ci(28f, 16f, 2.5f), Ln(30f, 13f, 30f, 34f),
            Ln(30f, 18f, 26f, 15f),
            Pl(listOf(30f to 34f, 28f to 44f, 28f to 54f)),
            Pl(listOf(30f to 34f, 33f to 44f, 33f to 54f))
        ),
        b = listOf(
            Ci(48f, 20f, 3.5f), Ci(42f, 23f, 2.5f), Ln(45f, 23f, 30f, 34f),
            Ln(43f, 26f, 39f, 23f),
            Pl(listOf(30f to 34f, 28f to 44f, 28f to 54f)),
            Pl(listOf(30f to 34f, 33f to 44f, 33f to 54f))
        )
    , eq = setOf(1), bp = "HGTALL"),
    "back_ext" to AnimPicto(
        bg = listOf(Ln(10f, 52f, 30f, 41f), Ln(20f, 54f, 20f, 47f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ln(14f, 50f, 30f, 40f), Ln(30f, 40f, 42f, 50f),
            Ci(45f, 53f, 3.5f), Ln(36f, 45f, 38f, 50f)
        ),
        b = listOf(
            Ln(14f, 50f, 30f, 40f), Ln(30f, 40f, 46f, 32f),
            Ci(49f, 29f, 3.5f), Ln(40f, 35f, 42f, 40f)
        )
    , bp = "LTHA"),
    "mountain" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 27f, 3.5f), Ln(16f, 30f, 46f, 42f), Ln(19f, 32f, 21f, 52f),
            Ln(46f, 42f, 54f, 52f),
            Pl(listOf(46f to 42f, 33f to 42f, 35f to 52f))
        ),
        b = listOf(
            Ci(12f, 27f, 3.5f), Ln(16f, 30f, 46f, 42f), Ln(19f, 32f, 21f, 52f),
            Ln(46f, 42f, 54f, 52f),
            Pl(listOf(46f to 42f, 51f to 47f, 57f to 53f))
        )
    , bp = "HTALL"),
    "twist" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(18f, 24f, 3.5f), Ln(29f, 44f, 21f, 28f),
            Pl(listOf(29f to 44f, 39f to 36f, 47f to 42f)),
            Ln(23f, 31f, 10f, 39f), Ci(9f, 41f, 2.5f)
        ),
        b = listOf(
            Ci(18f, 24f, 3.5f), Ln(29f, 44f, 21f, 28f),
            Pl(listOf(29f to 44f, 39f to 36f, 47f to 42f)),
            Ln(23f, 31f, 37f, 24f), Ci(39f, 23f, 2.5f)
        )
    , eq = setOf(4), bp = "HTLAG"),
    "inv_row" to AnimPicto(
        bg = listOf(Ln(14f, 24f, 46f, 24f), Ln(14f, 24f, 14f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(23f, 40f, 3.5f), Ln(27f, 41f, 52f, 50f),
            Ln(28f, 40f, 29f, 25f), Ln(33f, 40f, 34f, 25f)
        ),
        b = listOf(
            Ci(23f, 30f, 3.5f), Ln(27f, 31f, 52f, 50f),
            Ln(28f, 30f, 29f, 25f), Ln(33f, 30f, 34f, 25f)
        )
    , bp = "HTAA"),
    "nordic" to AnimPicto(
        bg = listOf(Rc(48f, 48f, 8f, 5f, 1f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ln(46f, 51f, 54f, 51f),
            Pl(listOf(46f to 51f, 42f to 36f, 38f to 24f)),
            Ci(37f, 20f, 3.5f), Ln(39f, 28f, 34f, 35f)
        ),
        b = listOf(
            Ln(46f, 51f, 54f, 51f),
            Pl(listOf(46f to 51f, 32f to 40f, 20f to 32f)),
            Ci(17f, 29f, 3.5f), Ln(23f, 34f, 14f, 43f)
        )
    , bp = "LTHA"),
    "deadbug" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(13f, 48f, 3.5f), Ln(17f, 50f, 42f, 50f),
            Ln(24f, 50f, 24f, 36f),
            Pl(listOf(38f to 50f, 38f to 40f, 45f to 40f))
        ),
        b = listOf(
            Ci(13f, 48f, 3.5f), Ln(17f, 50f, 42f, 50f),
            Ln(24f, 50f, 11f, 40f),
            Pl(listOf(38f to 50f, 46f to 44f, 54f to 42f))
        )
    , bp = "HTAL"),
    "sled" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(16f, 21f, 3.5f), Ln(18f, 24f, 28f, 38f), Ln(21f, 27f, 36f, 31f),
            Pl(listOf(28f to 38f, 22f to 46f, 16f to 54f)),
            Pl(listOf(28f to 38f, 30f to 47f, 28f to 54f)),
            Ln(38f, 20f, 36f, 44f), Ln(32f, 48f, 52f, 48f)
        ),
        b = listOf(
            Ci(23f, 21f, 3.5f), Ln(25f, 24f, 35f, 38f), Ln(28f, 27f, 43f, 31f),
            Pl(listOf(35f to 38f, 33f to 47f, 31f to 54f)),
            Pl(listOf(35f to 38f, 28f to 48f, 22f to 54f)),
            Ln(45f, 20f, 43f, 44f), Ln(39f, 48f, 59f, 48f)
        )
    , eq = setOf(5, 6), bp = "HTALLGG"),
    "renegade" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 27f, 3.5f), Ln(16f, 30f, 46f, 42f), Ln(46f, 42f, 54f, 52f),
            Ln(19f, 32f, 21f, 52f),
            Pl(listOf(25f to 31f, 26f to 41f, 27f to 49f)),
            Ln(24f, 50f, 31f, 50f), Ci(27.5f, 50f, 2f)
        ),
        b = listOf(
            Ci(12f, 27f, 3.5f), Ln(16f, 30f, 46f, 42f), Ln(46f, 42f, 54f, 52f),
            Ln(19f, 32f, 21f, 52f),
            Pl(listOf(25f to 31f, 29f to 36f, 31f to 38f)),
            Ln(28f, 39f, 35f, 39f), Ci(31.5f, 39f, 2f)
        )
    , eq = setOf(5, 6), bp = "HTLAAGG"),
    "birddog" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(16f, 32f, 3.5f), Ln(20f, 35f, 42f, 35f), Ln(22f, 35f, 22f, 52f),
            Pl(listOf(42f to 35f, 43f to 50f, 50f to 52f)),
            Ln(26f, 35f, 26f, 52f),
            Pl(listOf(40f to 35f, 39f to 50f, 46f to 52f))
        ),
        b = listOf(
            Ci(16f, 32f, 3.5f), Ln(20f, 35f, 42f, 35f), Ln(22f, 35f, 22f, 52f),
            Pl(listOf(42f to 35f, 43f to 50f, 50f to 52f)),
            Ln(26f, 35f, 10f, 28f),
            Pl(listOf(40f to 35f, 50f to 29f, 59f to 27f))
        )
    , bp = "HTALAL"),
    "side_plank" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(14f, 34f, 3.5f),
            Pl(listOf(18f to 37f, 34f to 49f, 51f to 51f)),
            Ln(20f, 41f, 25f, 52f)
        ),
        b = listOf(
            Ci(14f, 34f, 3.5f),
            Pl(listOf(18f to 37f, 35f to 44f, 51f to 51f)),
            Ln(20f, 41f, 25f, 52f)
        )
    , bp = "HTA"),
    "wall_sit" to AnimPicto(
        bg = listOf(Ln(13f, 8f, 13f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(19f, 13f, 3.5f), Ln(17f, 17f, 16f, 34f), Ln(16f, 34f, 26f, 42f),
            Ln(26f, 42f, 27f, 54f), Ln(17f, 23f, 23f, 31f)
        ),
        b = listOf(
            Ci(19f, 23f, 3.5f), Ln(17f, 27f, 16f, 42f), Ln(16f, 42f, 31f, 42f),
            Ln(31f, 42f, 31f, 54f), Ln(17f, 32f, 24f, 39f)
        )
    , bp = "HTLLA"),
    "step_up" to AnimPicto(
        bg = listOf(Rc(34f, 38f, 20f, 16f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(22f, 12f, 3.5f), Ln(22f, 16f, 22f, 34f),
            Pl(listOf(22f to 34f, 22f to 44f, 22f to 54f)),
            Pl(listOf(22f to 34f, 32f to 40f, 38f to 37f)),
            Ln(22f, 20f, 27f, 29f)
        ),
        b = listOf(
            Ci(41f, 6f, 3.5f), Ln(41f, 10f, 41f, 24f),
            Pl(listOf(41f to 24f, 36f to 32f, 34f to 38f)),
            Pl(listOf(41f to 24f, 44f to 31f, 44f to 38f)),
            Ln(41f, 14f, 46f, 21f)
        )
    , bp = "HTLLA"),
    "seated_calf" to AnimPicto(
        bg = listOf(Ln(16f, 44f, 32f, 44f), Ln(20f, 44f, 20f, 54f), Ln(29f, 44f, 29f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(22f, 15f, 3.5f), Ln(22f, 19f, 24f, 42f), Ln(24f, 42f, 40f, 41f),
            Rc(30f, 35f, 14f, 4f, 1f), Ln(40f, 41f, 41f, 51f), Ln(41f, 51f, 47f, 53f)
        ),
        b = listOf(
            Ci(22f, 15f, 3.5f), Ln(22f, 19f, 24f, 42f), Ln(24f, 42f, 40f, 37f),
            Rc(30f, 31f, 14f, 4f, 1f), Ln(40f, 37f, 42f, 48f), Ln(42f, 48f, 48f, 50f)
        )
    , eq = setOf(3), bp = "HTLGLL"),
    "pullover" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 22f), Ci(27f, 19f, 3f)
        ),
        b = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 11f, 29f), Ci(9f, 26f, 3f)
        )
    , eq = setOf(4), bp = "HTLAG"),
    "pistol" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(27f, 9f, 3.5f), Ln(27f, 13f, 27f, 31f),
            Pl(listOf(27f to 31f, 27f to 42f, 27f to 54f)),
            Pl(listOf(27f to 31f, 35f to 38f, 41f to 43f)),
            Ln(27f, 18f, 39f, 21f)
        ),
        b = listOf(
            Ci(25f, 23f, 3.5f), Ln(25f, 27f, 23f, 39f),
            Pl(listOf(23f to 39f, 36f to 43f, 29f to 54f)),
            Pl(listOf(23f to 39f, 36f to 38f, 49f to 38f)),
            Ln(25f, 31f, 39f, 30f)
        )
    , bp = "HTLLA"),
    "lateral_walk" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 15f, 3.5f), Ln(32f, 19f, 32f, 36f),
            Pl(listOf(32f to 36f, 28f to 45f, 27f to 54f)),
            Pl(listOf(32f to 36f, 36f to 45f, 37f to 54f)),
            Ln(27f, 48f, 37f, 48f)
        ),
        b = listOf(
            Ci(32f, 15f, 3.5f), Ln(32f, 19f, 32f, 36f),
            Pl(listOf(32f to 36f, 23f to 44f, 20f to 54f)),
            Pl(listOf(32f to 36f, 41f to 44f, 44f to 54f)),
            Ln(20f, 48f, 44f, 48f)
        )
    , eq = setOf(4), bp = "HTLLG"),
    "cable_crunch" to AnimPicto(
        bg = listOf(Ci(52f, 8f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ln(34f, 53f, 46f, 53f), Ln(34f, 53f, 31f, 41f),
            Ln(31f, 41f, 25f, 26f), Ci(23f, 21f, 3.5f),
            Ln(27f, 25f, 33f, 17f), Ln(33f, 17f, 52f, 8f)
        ),
        b = listOf(
            Ln(34f, 53f, 46f, 53f), Ln(34f, 53f, 31f, 41f),
            Ln(31f, 41f, 19f, 33f), Ci(16f, 29f, 3.5f),
            Ln(21f, 31f, 27f, 24f), Ln(27f, 24f, 52f, 8f)
        )
    , eq = setOf(5), bp = "LLTHAG"),
    "seal_row" to AnimPicto(
        bg = listOf(Ln(14f, 32f, 50f, 32f), Ln(19f, 32f, 19f, 54f), Ln(45f, 32f, 45f, 54f)),
        a = listOf(
            Ci(12f, 28f, 3.5f), Ln(16f, 29f, 42f, 29f), Ln(42f, 29f, 52f, 30f),
            Ln(26f, 30f, 26f, 45f), Ln(33f, 30f, 33f, 45f),
            Ln(20f, 45f, 40f, 45f), Ci(22f, 45f, 2.5f), Ci(38f, 45f, 2.5f)
        ),
        b = listOf(
            Ci(12f, 28f, 3.5f), Ln(16f, 29f, 42f, 29f), Ln(42f, 29f, 52f, 30f),
            Ln(26f, 30f, 26f, 36f), Ln(33f, 30f, 33f, 36f),
            Ln(20f, 36f, 40f, 36f), Ci(22f, 36f, 2.5f), Ci(38f, 36f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLALGGG"),
    "bench_dip" to AnimPicto(
        bg = listOf(Ln(8f, 36f, 22f, 36f), Ln(11f, 36f, 11f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(29f, 15f, 3.5f), Ln(29f, 19f, 27f, 38f), Ln(28f, 24f, 20f, 36f),
            Pl(listOf(27f to 38f, 39f to 47f, 50f to 51f))
        ),
        b = listOf(
            Ci(29f, 24f, 3.5f), Ln(29f, 28f, 27f, 45f), Ln(28f, 32f, 20f, 36f),
            Pl(listOf(27f to 45f, 39f to 50f, 50f to 52f))
        )
    , bp = "HTAL"),
    "seated_leg_curl" to AnimPicto(
        bg = listOf(Ln(13f, 20f, 13f, 42f), Ln(11f, 44f, 30f, 44f), Ln(22f, 44f, 22f, 54f)),
        a = listOf(
            Ci(19f, 16f, 3.5f), Ln(19f, 20f, 21f, 40f), Ln(21f, 40f, 39f, 39f),
            Ln(39f, 39f, 53f, 35f), Ci(51f, 36f, 3f)
        ),
        b = listOf(
            Ci(19f, 16f, 3.5f), Ln(19f, 20f, 21f, 40f), Ln(21f, 40f, 39f, 39f),
            Ln(39f, 39f, 45f, 53f), Ci(44f, 51f, 3f)
        )
    , eq = setOf(4), bp = "HTLLG"),
)

// ——— v2.24: cada ejercicio del catálogo tiene su PROPIA animación ———
private fun animsUnicas1(): Map<String, AnimPicto> = mapOf(
    // Bíceps: variantes de curl diferenciadas por equipo y trayectoria
    "db_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 23f, 42f), Ln(40f, 30f, 41f, 42f),
            Ci(23f, 45f, 2.5f), Ci(41f, 45f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 27f, 20f), Ln(40f, 30f, 37f, 20f),
            Ci(28f, 18f, 2.5f), Ci(36f, 18f, 2.5f)
        )
    , eq = setOf(8, 9), bp = "HTLLAAAAGG"),
    "hammer_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 23f, 42f), Ln(40f, 30f, 41f, 42f),
            Ln(23f, 40f, 23f, 47f), Ln(41f, 40f, 41f, 47f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 27f, 20f), Ln(40f, 30f, 37f, 20f),
            Ln(27f, 14f, 27f, 21f), Ln(37f, 14f, 37f, 21f)
        )
    , eq = setOf(8, 9), bp = "HTLLAAAAGG"),
    "incline_curl" to AnimPicto(
        bg = listOf(
            Ln(12f, 24f, 30f, 42f), Ln(30f, 42f, 40f, 44f),
            Ln(34f, 44f, 34f, 54f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(14f, 18f, 3.5f), Ln(17f, 22f, 30f, 40f),
            Pl(listOf(30f to 40f, 38f to 44f, 40f to 54f)),
            Ln(22f, 27f, 26f, 37f), Ln(26f, 37f, 27f, 47f), Ci(27f, 49.5f, 2.5f)
        ),
        b = listOf(
            Ci(14f, 18f, 3.5f), Ln(17f, 22f, 30f, 40f),
            Pl(listOf(30f to 40f, 38f to 44f, 40f to 54f)),
            Ln(22f, 27f, 26f, 37f), Ln(26f, 37f, 33f, 31f), Ci(35f, 30f, 2.5f)
        )
    , eq = setOf(5), bp = "HTLALG"),
    "cable_curl" to AnimPicto(
        bg = listOf(Ln(52f, 26f, 52f, 54f), Ci(52f, 52f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 13f, 3.5f), Ln(28f, 17f, 28f, 40f),
            Pl(listOf(28f to 40f, 23f to 54f)), Pl(listOf(28f to 40f, 34f to 54f)),
            Ln(28f, 21f, 34f, 30f), Ln(34f, 30f, 37f, 41f), Ln(37f, 41f, 52f, 52f)
        ),
        b = listOf(
            Ci(28f, 13f, 3.5f), Ln(28f, 17f, 28f, 40f),
            Pl(listOf(28f to 40f, 23f to 54f)), Pl(listOf(28f to 40f, 34f to 54f)),
            Ln(28f, 21f, 34f, 30f), Ln(34f, 30f, 33f, 20f), Ln(33f, 20f, 52f, 52f)
        )
    , eq = setOf(6), bp = "HTLLALG"),
    "ez_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 24f, 43f), Ln(28f, 32f, 27f, 43f),
            Pl(listOf(15f to 43f, 19f to 44.5f, 23f to 42f, 27f to 44.5f, 31f to 43f))
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 22f, 21f), Ln(28f, 32f, 25f, 22f),
            Pl(listOf(13f to 21f, 17f to 22.5f, 21f to 20f, 25f to 22.5f, 29f to 21f))
        )
    , eq = setOf(8), bp = "HTLLAAALG"),
    "rope_hammer" to AnimPicto(
        bg = listOf(Ln(52f, 26f, 52f, 54f), Ci(52f, 52f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 13f, 3.5f), Ln(28f, 17f, 28f, 40f),
            Pl(listOf(28f to 40f, 23f to 54f)), Pl(listOf(28f to 40f, 34f to 54f)),
            Ln(28f, 21f, 34f, 30f), Ln(34f, 30f, 37f, 41f),
            Ln(37f, 41f, 34f, 46f), Ln(37f, 41f, 40f, 46f), Ln(37f, 41f, 52f, 52f)
        ),
        b = listOf(
            Ci(28f, 13f, 3.5f), Ln(28f, 17f, 28f, 40f),
            Pl(listOf(28f to 40f, 23f to 54f)), Pl(listOf(28f to 40f, 34f to 54f)),
            Ln(28f, 21f, 34f, 30f), Ln(34f, 30f, 33f, 20f),
            Ln(33f, 20f, 30f, 25f), Ln(33f, 20f, 36f, 25f), Ln(33f, 20f, 52f, 52f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLALGGG"),
    "machine_curl" to AnimPicto(
        bg = listOf(
            Ln(19f, 40f, 45f, 27f), Ln(32f, 34f, 32f, 54f),
            Rc(53f, 30f, 7f, 12f, 1f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(26f, 15f, 3.5f), Ln(26f, 19f, 26f, 36f), Ln(26f, 23f, 36f, 31f),
            Ln(36f, 31f, 45f, 26f), Ln(43f, 23f, 47f, 29f), Ln(45f, 26f, 56f, 30f)
        ),
        b = listOf(
            Ci(26f, 15f, 3.5f), Ln(26f, 19f, 26f, 36f), Ln(26f, 23f, 36f, 31f),
            Ln(36f, 31f, 34f, 20f), Ln(32f, 17f, 36f, 23f), Ln(34f, 20f, 56f, 30f)
        )
    , eq = setOf(4, 5), bp = "HTAAGG"),
    "reverse_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 24f, 43f), Ln(28f, 32f, 27f, 43f), Ln(17f, 43f, 31f, 43f),
            Ln(20f, 40.5f, 20f, 43f), Ln(27f, 40.5f, 27f, 43f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 22f, 21f), Ln(28f, 32f, 25f, 22f), Ln(15f, 21f, 29f, 21f),
            Ln(18f, 18.5f, 18f, 21f), Ln(25f, 18.5f, 25f, 21f)
        )
    , eq = setOf(8), bp = "HTLLAAALGAL"),
    "curl_21" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 24f, 43f), Ln(28f, 32f, 27f, 43f), Ln(17f, 43f, 31f, 43f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 31f), Ln(34f, 21f, 28f, 32f),
            Ln(25f, 31f, 15f, 30f), Ln(28f, 32f, 18f, 31f), Ln(9f, 30f, 23f, 31f)
        )
    , eq = setOf(8), bp = "HTLLAAALG"),
    "drag_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 28f, 33f), Ln(28f, 33f, 28f, 43f), Ln(21f, 43f, 35f, 43f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 27f), Ln(24f, 27f, 28f, 29f), Ln(21f, 29f, 35f, 29f)
        )
    , eq = setOf(6), bp = "HTLLALG"),
    "zottman_curl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 23f, 42f), Ln(40f, 30f, 41f, 42f),
            Ln(20f, 45f, 26f, 45f), Ln(38f, 45f, 44f, 45f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 24f, 30f), Ln(32f, 21f, 40f, 30f),
            Ln(24f, 30f, 27f, 20f), Ln(40f, 30f, 37f, 20f),
            Ln(28f, 15f, 28f, 21f), Ln(36f, 15f, 36f, 21f)
        )
    , eq = setOf(8, 9), bp = "HTLLAAAAGG"),
    "bayesian_curl" to AnimPicto(
        bg = listOf(Ln(8f, 10f, 8f, 54f), Ci(8f, 30f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(40f, 13f, 3.5f), Ln(40f, 17f, 40f, 40f),
            Pl(listOf(40f to 40f, 35f to 54f)), Pl(listOf(40f to 40f, 46f to 54f)),
            Ln(40f, 21f, 33f, 29f), Ln(33f, 29f, 29f, 39f), Ln(29f, 39f, 8f, 30f)
        ),
        b = listOf(
            Ci(40f, 13f, 3.5f), Ln(40f, 17f, 40f, 40f),
            Pl(listOf(40f to 40f, 35f to 54f)), Pl(listOf(40f to 40f, 46f to 54f)),
            Ln(40f, 21f, 33f, 29f), Ln(33f, 29f, 38f, 21f), Ln(38f, 21f, 8f, 30f)
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    // Piernas: variantes de sentadilla
    "front_squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 11f, 3.5f), Ln(28f, 15f, 27f, 32f), Ci(35f, 17f, 2.8f),
            Ln(28f, 17f, 35f, 17f), Ln(35f, 17f, 40f, 11f),
            Pl(listOf(27f to 32f, 31f to 43f, 30f to 54f))
        ),
        b = listOf(
            Ci(28f, 16f, 3.5f), Ln(28f, 20f, 26f, 36f), Ci(35f, 22f, 2.8f),
            Ln(28f, 22f, 35f, 22f), Ln(35f, 22f, 40f, 16f),
            Pl(listOf(26f to 36f, 38f to 44f, 32f to 54f))
        )
    , eq = setOf(2), bp = "HTGAAL"),
    "smith_squat" to AnimPicto(
        bg = listOf(Ln(14f, 8f, 14f, 54f), Ln(50f, 8f, 50f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 10f, 3.5f), Ln(14f, 17f, 50f, 17f),
            Ci(18f, 17f, 2f), Ci(46f, 17f, 2f), Ln(32f, 17f, 31f, 33f),
            Ln(32f, 19f, 26f, 17f), Ln(32f, 19f, 38f, 17f),
            Pl(listOf(31f to 33f, 35f to 44f, 34f to 54f))
        ),
        b = listOf(
            Ci(32f, 15f, 3.5f), Ln(14f, 23f, 50f, 23f),
            Ci(18f, 23f, 2f), Ci(46f, 23f, 2f), Ln(32f, 23f, 29f, 37f),
            Ln(32f, 25f, 26f, 23f), Ln(32f, 25f, 38f, 23f),
            Pl(listOf(29f to 37f, 42f to 44f, 36f to 54f))
        )
    , eq = setOf(1, 2, 3), bp = "HGGGTAAL"),
    "goblet_squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 10f, 3.5f), Ln(30f, 14f, 29f, 31f), Ci(37f, 19f, 3f),
            Ln(30f, 17f, 35f, 18f), Ln(30f, 20f, 35f, 21f),
            Pl(listOf(29f to 31f, 33f to 43f, 32f to 54f))
        ),
        b = listOf(
            Ci(30f, 15f, 3.5f), Ln(30f, 19f, 27f, 36f), Ci(37f, 24f, 3f),
            Ln(30f, 22f, 35f, 23f), Ln(30f, 25f, 35f, 26f),
            Pl(listOf(27f to 36f, 40f to 44f, 34f to 54f))
        )
    , eq = setOf(2), bp = "HTGAAL"),
    "box_squat" to AnimPicto(
        bg = listOf(Rc(10f, 42f, 13f, 12f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 10f, 3.5f), Ln(30f, 14f, 29f, 31f), Ln(30f, 18f, 38f, 18f),
            Pl(listOf(29f to 31f, 31f to 43f, 30f to 54f))
        ),
        b = listOf(
            Ci(27f, 17f, 3.5f), Ln(27f, 21f, 21f, 39f), Ln(27f, 25f, 36f, 25f),
            Pl(listOf(21f to 39f, 30f to 44f, 28f to 54f))
        )
    , bp = "HTAL"),
    "sissy_squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 10f, 3.5f), Ln(30f, 14f, 30f, 32f),
            Pl(listOf(30f to 32f, 30f to 43f, 30f to 54f)),
            Ln(28f, 54f, 34f, 54f), Ln(30f, 18f, 36f, 20f)
        ),
        b = listOf(
            Ci(22f, 16f, 3.5f), Ln(23f, 20f, 32f, 36f),
            Pl(listOf(32f to 36f, 40f to 44f, 36f to 53f)),
            Ln(33f, 53f, 38f, 50f), Ln(24f, 24f, 31f, 27f)
        )
    , bp = "HTLLA"),
    "belt_squat" to AnimPicto(
        bg = listOf(
            Rc(18f, 50f, 10f, 4f, 1f), Rc(36f, 50f, 10f, 4f, 1f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 34f),
            Ln(32f, 34f, 32f, 44f), Ci(32f, 47f, 3f),
            Pl(listOf(32f to 34f, 24f to 42f, 23f to 50f)),
            Pl(listOf(32f to 34f, 40f to 42f, 41f to 50f))
        ),
        b = listOf(
            Ci(32f, 17f, 3.5f), Ln(32f, 21f, 32f, 38f),
            Ln(32f, 38f, 32f, 48f), Ci(32f, 51f, 3f),
            Pl(listOf(32f to 38f, 22f to 44f, 23f to 50f)),
            Pl(listOf(32f to 38f, 42f to 44f, 41f to 50f))
        )
    , eq = setOf(3), bp = "HTLGLL"),
    "jump_squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 18f, 3.5f), Ln(32f, 22f, 30f, 34f), Ln(32f, 25f, 24f, 32f),
            Pl(listOf(30f to 34f, 38f to 42f, 33f to 52f)),
            Pl(listOf(30f to 34f, 24f to 43f, 27f to 53f))
        ),
        b = listOf(
            Ci(32f, 8f, 3.5f), Ln(32f, 12f, 32f, 28f), Ln(32f, 15f, 38f, 6f),
            Pl(listOf(32f to 28f, 34f to 38f, 33f to 47f)),
            Pl(listOf(32f to 28f, 30f to 38f, 31f to 47f))
        )
    , bp = "HTALL"),
    "sumo_squat" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 30f),
            Ln(30f, 20f, 32f, 34f), Ln(34f, 20f, 32f, 34f), Ci(32f, 37f, 3f),
            Pl(listOf(32f to 30f, 20f to 36f, 18f to 54f)),
            Pl(listOf(32f to 30f, 44f to 36f, 46f to 54f))
        ),
        b = listOf(
            Ci(32f, 16f, 3.5f), Ln(32f, 20f, 32f, 34f),
            Ln(30f, 24f, 32f, 39f), Ln(34f, 24f, 32f, 39f), Ci(32f, 42f, 3f),
            Pl(listOf(32f to 34f, 18f to 40f, 18f to 54f)),
            Pl(listOf(32f to 34f, 46f to 40f, 46f to 54f))
        )
    , eq = setOf(4), bp = "HTAAGLL"),
    // Pecho: variantes de press plano
    "press_decline" to AnimPicto(
        bg = listOf(
            Ln(12f, 42f, 52f, 48f), Ln(18f, 43f, 18f, 52f), Ln(46f, 48f, 46f, 54f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(49f, 43f, 3.5f), Ln(45f, 44f, 28f, 42f),
            Pl(listOf(28f to 42f, 20f to 36f, 16f to 41f)),
            Ln(31f, 42f, 31f, 34f), Ln(37f, 43f, 37f, 35f),
            Ln(21f, 34f, 47f, 35f), Ci(23f, 34f, 2.5f), Ci(45f, 35f, 2.5f)
        ),
        b = listOf(
            Ci(49f, 43f, 3.5f), Ln(45f, 44f, 28f, 42f),
            Pl(listOf(28f to 42f, 20f to 36f, 16f to 41f)),
            Ln(31f, 42f, 31f, 26f), Ln(37f, 43f, 37f, 27f),
            Ln(21f, 26f, 47f, 27f), Ci(23f, 26f, 2.5f), Ci(45f, 27f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLLAGGG"),
    "db_bench" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 26f), Ln(33f, 38f, 33f, 26f),
            Ci(27f, 23f, 2.5f), Ci(33f, 23f, 2.5f)
        ),
        b = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 32f), Ln(33f, 38f, 33f, 32f),
            Ci(27f, 29f, 2.5f), Ci(33f, 29f, 2.5f)
        )
    , eq = setOf(5, 6), bp = "HTLALGG"),
    "machine_chest" to AnimPicto(
        bg = listOf(
            Ln(50f, 14f, 50f, 44f), Ln(44f, 44f, 56f, 44f), Ln(50f, 44f, 50f, 54f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(46f, 16f, 3.5f), Ln(46f, 20f, 47f, 40f),
            Pl(listOf(47f to 40f, 38f to 46f, 38f to 54f)),
            Ln(46f, 24f, 38f, 26f), Ln(38f, 26f, 32f, 26f), Ln(31f, 22f, 31f, 30f)
        ),
        b = listOf(
            Ci(46f, 16f, 3.5f), Ln(46f, 20f, 47f, 40f),
            Pl(listOf(47f to 40f, 38f to 46f, 38f to 54f)),
            Ln(46f, 24f, 36f, 25f), Ln(36f, 25f, 24f, 25f), Ln(23f, 21f, 23f, 29f)
        )
    , eq = setOf(5), bp = "HTLAAG"),
    "smith_bench" to AnimPicto(
        bg = listOf(
            Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f),
            Ln(22f, 8f, 22f, 40f), Ln(42f, 8f, 42f, 40f)
        ),
        a = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 24f), Ln(33f, 38f, 33f, 24f),
            Ln(22f, 24f, 42f, 24f), Ci(24f, 24f, 2f), Ci(40f, 24f, 2f)
        ),
        b = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(27f, 38f, 27f, 31f), Ln(33f, 38f, 33f, 31f),
            Ln(22f, 31f, 42f, 31f), Ci(24f, 31f, 2f), Ci(40f, 31f, 2f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLALGGG"),
    "floor_press" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(15f, 50f, 3.5f), Ln(19f, 50f, 38f, 50f),
            Pl(listOf(38f to 50f, 44f to 42f, 50f to 52f)),
            Ln(27f, 50f, 27f, 42f), Ln(33f, 50f, 33f, 42f),
            Ln(17f, 42f, 45f, 42f), Ci(19f, 42f, 2.5f), Ci(43f, 42f, 2.5f)
        ),
        b = listOf(
            Ci(15f, 50f, 3.5f), Ln(19f, 50f, 38f, 50f),
            Pl(listOf(38f to 50f, 44f to 42f, 50f to 52f)),
            Ln(27f, 50f, 27f, 32f), Ln(33f, 50f, 33f, 32f),
            Ln(17f, 32f, 45f, 32f), Ci(19f, 32f, 2.5f), Ci(43f, 32f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "decline_db" to AnimPicto(
        bg = listOf(
            Ln(12f, 42f, 52f, 48f), Ln(18f, 43f, 18f, 52f), Ln(46f, 48f, 46f, 54f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(49f, 43f, 3.5f), Ln(45f, 44f, 28f, 42f),
            Pl(listOf(28f to 42f, 20f to 36f, 16f to 41f)),
            Ln(31f, 42f, 31f, 33f), Ln(37f, 43f, 37f, 34f),
            Ci(31f, 30.5f, 2.5f), Ci(37f, 31.5f, 2.5f)
        ),
        b = listOf(
            Ci(49f, 43f, 3.5f), Ln(45f, 44f, 28f, 42f),
            Pl(listOf(28f to 42f, 20f to 36f, 16f to 41f)),
            Ln(31f, 42f, 31f, 27f), Ln(37f, 43f, 37f, 28f),
            Ci(31f, 24.5f, 2.5f), Ci(37f, 25.5f, 2.5f)
        )
    , eq = setOf(5, 6), bp = "HTLLAGG"),
    "close_grip" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(30f, 38f, 30f, 24f), Ln(33f, 38f, 33f, 24f),
            Ln(22f, 24f, 42f, 24f), Ci(24f, 24f, 2.5f), Ci(40f, 24f, 2.5f)
        ),
        b = listOf(
            Ci(15f, 37f, 3.5f), Ln(19f, 38f, 40f, 38f),
            Pl(listOf(40f to 38f, 46f to 44f, 50f to 40f)),
            Ln(30f, 38f, 30f, 31f), Ln(33f, 38f, 33f, 31f),
            Ln(22f, 31f, 42f, 31f), Ci(24f, 31f, 2.5f), Ci(40f, 31f, 2.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLALGGG"),
)

private fun animsUnicas2(): Map<String, AnimPicto> = mapOf(
    // Espalda/femoral: variantes de peso muerto
    "rack_pull" to AnimPicto(
        bg = listOf(
            Ln(20f, 28f, 20f, 54f), Ln(46f, 28f, 46f, 54f),
            Ln(17f, 44f, 23f, 44f), Ln(43f, 44f, 49f, 44f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(38f, 15f, 3.5f), Ln(36f, 18f, 27f, 30f), Ln(27f, 30f, 27f, 54f),
            Ln(33f, 23f, 33f, 44f), Ln(35f, 22f, 36f, 44f), Ln(22f, 44f, 44f, 44f),
            Ci(24f, 44f, 3.5f), Ci(42f, 44f, 3.5f)
        ),
        b = listOf(
            Ci(30f, 9f, 3.5f), Ln(29f, 13f, 27f, 30f), Ln(27f, 30f, 27f, 54f),
            Ln(29f, 18f, 31f, 31f), Ln(31f, 17f, 33f, 31f), Ln(20f, 31f, 42f, 31f),
            Ci(22f, 31f, 3.5f), Ci(40f, 31f, 3.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "trapbar_dl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 16f, 3.5f), Ln(32f, 20f, 32f, 34f),
            Pl(listOf(32f to 34f, 24f to 42f, 24f to 54f)),
            Pl(listOf(32f to 34f, 40f to 42f, 40f to 54f)),
            Ln(32f, 24f, 25f, 41f), Ln(32f, 24f, 39f, 41f),
            Pl(listOf(18f to 43f, 24f to 39f, 40f to 39f, 46f to 43f, 40f to 47f, 24f to 47f, 18f to 43f))
        ),
        b = listOf(
            Ci(32f, 10f, 3.5f), Ln(32f, 14f, 32f, 30f),
            Pl(listOf(32f to 30f, 26f to 40f, 26f to 54f)),
            Pl(listOf(32f to 30f, 38f to 40f, 38f to 54f)),
            Ln(32f, 18f, 25f, 35f), Ln(32f, 18f, 39f, 35f),
            Pl(listOf(18f to 37f, 24f to 33f, 40f to 33f, 46f to 37f, 40f to 41f, 24f to 41f, 18f to 37f))
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    "rdl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 10f, 3.5f), Ln(27f, 14f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(27f, 19f, 30f, 38f), Ln(29f, 18f, 33f, 38f), Ln(21f, 38f, 43f, 38f),
            Ci(24f, 38f, 3.5f), Ci(40f, 38f, 3.5f)
        ),
        b = listOf(
            Ci(42f, 21f, 3.5f), Ln(40f, 24f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(38f, 27f, 34f, 46f), Ln(40f, 26f, 37f, 46f), Ln(24f, 46f, 46f, 46f),
            Ci(27f, 46f, 3.5f), Ci(43f, 46f, 3.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "sumo_dl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 16f, 3.5f), Ln(32f, 20f, 32f, 32f),
            Pl(listOf(32f to 32f, 20f to 38f, 18f to 54f)),
            Pl(listOf(32f to 32f, 44f to 38f, 46f to 54f)),
            Ln(32f, 24f, 28f, 44f), Ln(32f, 24f, 36f, 44f),
            Ln(12f, 44f, 52f, 44f), Ci(15f, 44f, 4f), Ci(49f, 44f, 4f)
        ),
        b = listOf(
            Ci(32f, 9f, 3.5f), Ln(32f, 13f, 32f, 28f),
            Pl(listOf(32f to 28f, 22f to 36f, 20f to 54f)),
            Pl(listOf(32f to 28f, 42f to 36f, 44f to 54f)),
            Ln(32f, 17f, 28f, 34f), Ln(32f, 17f, 36f, 34f),
            Ln(12f, 34f, 52f, 34f), Ci(15f, 34f, 4f), Ci(49f, 34f, 4f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    "stiff_dl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 10f, 3.5f), Ln(27f, 14f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(27f, 19f, 30f, 40f), Ln(29f, 18f, 33f, 40f), Ln(22f, 40f, 44f, 40f),
            Ci(25f, 40f, 3.5f), Ci(41f, 40f, 3.5f)
        ),
        b = listOf(
            Ci(45f, 25f, 3.5f), Ln(43f, 27f, 26f, 33f), Ln(26f, 33f, 26f, 54f),
            Ln(41f, 29f, 36f, 50f), Ln(43f, 28f, 39f, 50f), Ln(26f, 50f, 48f, 50f),
            Ci(29f, 50f, 3.5f), Ci(45f, 50f, 3.5f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "single_rdl" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(28f, 10f, 3.5f), Ln(28f, 14f, 27f, 33f), Ln(27f, 33f, 27f, 54f),
            Pl(listOf(27f to 33f, 31f to 42f, 33f to 50f)),
            Ln(28f, 18f, 29f, 40f), Ci(29f, 42.5f, 2.5f)
        ),
        b = listOf(
            Ci(41f, 22f, 3.5f), Ln(39f, 25f, 27f, 33f), Ln(27f, 33f, 27f, 54f),
            Pl(listOf(27f to 33f, 16f to 31f, 8f to 30f)),
            Ln(40f, 28f, 36f, 46f), Ci(36f, 48.5f, 2.5f)
        )
    , eq = setOf(5), bp = "HTLLAG"),
    "pull_through" to AnimPicto(
        bg = listOf(Ln(56f, 20f, 56f, 54f), Ci(56f, 52f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(20f, 18f, 3.5f), Ln(22f, 21f, 32f, 32f),
            Pl(listOf(32f to 32f, 31f to 43f, 31f to 54f)),
            Ln(24f, 25f, 35f, 44f), Ln(35f, 44f, 56f, 52f)
        ),
        b = listOf(
            Ci(19f, 10f, 3.5f), Ln(21f, 14f, 30f, 32f),
            Pl(listOf(30f to 32f, 30f to 43f, 30f to 54f)),
            Ln(24f, 18f, 32f, 40f), Ln(32f, 40f, 56f, 52f)
        )
    , eq = setOf(4), bp = "HTLAG"),
    // Piernas: variantes de zancada
    "bulgarian" to AnimPicto(
        bg = listOf(Rc(40f, 40f, 16f, 6f, 1f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(26f, 10f, 3.5f), Ln(26f, 14f, 26f, 32f),
            Pl(listOf(26f to 32f, 24f to 43f, 24f to 54f)),
            Pl(listOf(26f to 32f, 36f to 38f, 44f to 41f))
        ),
        b = listOf(
            Ci(26f, 16f, 3.5f), Ln(26f, 20f, 26f, 36f),
            Pl(listOf(26f to 36f, 22f to 45f, 23f to 54f)),
            Pl(listOf(26f to 36f, 34f to 44f, 44f to 41f))
        )
    , bp = "HTLL"),
    "walking_lunge" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(26f, 13f, 3.5f), Ln(26f, 17f, 26f, 34f),
            Pl(listOf(26f to 34f, 18f to 44f, 17f to 54f)),
            Pl(listOf(26f to 34f, 36f to 45f, 42f to 54f))
        ),
        b = listOf(
            Ci(34f, 11f, 3.5f), Ln(34f, 15f, 34f, 33f),
            Pl(listOf(34f to 33f, 33f to 44f, 33f to 54f)),
            Pl(listOf(34f to 33f, 42f to 38f, 41f to 46f))
        )
    , bp = "HTLL"),
    "reverse_lunge" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 10f, 3.5f), Ln(30f, 14f, 30f, 32f),
            Pl(listOf(30f to 32f, 29f to 43f, 29f to 54f)),
            Pl(listOf(30f to 32f, 31f to 43f, 32f to 54f))
        ),
        b = listOf(
            Ci(30f, 14f, 3.5f), Ln(30f, 18f, 30f, 36f),
            Pl(listOf(30f to 36f, 26f to 44f, 26f to 54f)),
            Pl(listOf(30f to 36f, 40f to 50f, 46f to 54f))
        )
    , bp = "HTLL"),
    "curtsy_lunge" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 34f),
            Pl(listOf(32f to 34f, 28f to 44f, 28f to 54f)),
            Pl(listOf(32f to 34f, 36f to 44f, 36f to 54f))
        ),
        b = listOf(
            Ci(32f, 15f, 3.5f), Ln(32f, 19f, 32f, 36f),
            Pl(listOf(32f to 36f, 28f to 45f, 28f to 54f)),
            Pl(listOf(32f to 36f, 38f to 44f, 22f to 52f))
        )
    , bp = "HTLL"),
    // Core: variantes de crunch
    "situp" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(14f, 47f, 3.5f), Ln(31f, 49f, 18f, 48f), Ln(22f, 46f, 26f, 44f),
            Pl(listOf(31f to 49f, 38f to 42f, 44f to 52f))
        ),
        b = listOf(
            Ci(29f, 27f, 3.5f), Ln(31f, 49f, 30f, 31f), Ln(30f, 40f, 34f, 37f),
            Pl(listOf(31f to 49f, 38f to 42f, 44f to 52f))
        )
    , bp = "HTAL"),
    "machine_crunch" to AnimPicto(
        bg = listOf(
            Ln(28f, 44f, 44f, 44f), Ln(36f, 44f, 36f, 54f),
            Rc(52f, 26f, 7f, 12f, 1f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(30f, 15f, 3.5f), Ln(30f, 19f, 34f, 42f),
            Pl(listOf(34f to 42f, 27f to 48f, 27f to 54f)),
            Ln(30f, 23f, 25f, 17f), Ln(25f, 17f, 52f, 28f)
        ),
        b = listOf(
            Ci(26f, 25f, 3.5f), Ln(26f, 29f, 34f, 42f),
            Pl(listOf(34f to 42f, 27f to 48f, 27f to 54f)),
            Ln(27f, 32f, 22f, 27f), Ln(22f, 27f, 52f, 28f)
        )
    , bp = "HTLAA"),
    "decline_situp" to AnimPicto(
        bg = listOf(
            Ln(12f, 34f, 48f, 50f), Ln(20f, 38f, 20f, 54f), Ci(12f, 30f, 2.2f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(45f, 44f, 3.5f), Ln(42f, 45f, 22f, 38f), Ln(36f, 42f, 32f, 39f),
            Pl(listOf(22f to 38f, 15f to 32f, 12f to 33f))
        ),
        b = listOf(
            Ci(33f, 24f, 3.5f), Ln(31f, 27f, 22f, 38f), Ln(28f, 31f, 24f, 28f),
            Pl(listOf(22f to 38f, 15f to 32f, 12f to 33f))
        )
    , bp = "HTAL"),
    "bicycle_crunch" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(14f, 42f, 3.5f), Ln(18f, 44f, 32f, 48f), Ln(19f, 40f, 25f, 38f),
            Pl(listOf(32f to 48f, 27f to 40f, 21f to 39f)),
            Pl(listOf(32f to 48f, 42f to 45f, 52f to 43f))
        ),
        b = listOf(
            Ci(16f, 40f, 3.5f), Ln(20f, 42f, 32f, 48f), Ln(21f, 38f, 15f, 33f),
            Pl(listOf(32f to 48f, 42f to 41f, 50f to 37f)),
            Pl(listOf(32f to 48f, 28f to 41f, 22f to 41f))
        )
    , bp = "HTALL"),
    // Pecho: variantes de aperturas
    "pec_deck" to AnimPicto(
        bg = listOf(Ln(24f, 46f, 40f, 46f), Ln(32f, 46f, 32f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 40f),
            Pl(listOf(32f to 40f, 25f to 47f, 25f to 54f)),
            Pl(listOf(32f to 40f, 39f to 47f, 39f to 54f)),
            Ln(32f, 20f, 20f, 24f), Ln(32f, 20f, 44f, 24f),
            Ln(20f, 24f, 17f, 12f), Ln(44f, 24f, 47f, 12f),
            Ln(14f, 10f, 20f, 13f), Ln(44f, 13f, 50f, 10f)
        ),
        b = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 40f),
            Pl(listOf(32f to 40f, 25f to 47f, 25f to 54f)),
            Pl(listOf(32f to 40f, 39f to 47f, 39f to 54f)),
            Ln(32f, 20f, 25f, 22f), Ln(32f, 20f, 39f, 22f),
            Ln(25f, 22f, 26f, 9f), Ln(39f, 22f, 38f, 9f),
            Ln(23f, 7f, 29f, 10f), Ln(35f, 10f, 41f, 7f)
        )
    , eq = setOf(8, 9), bp = "HTLLAAAAGG"),
    "low_fly" to AnimPicto(
        bg = listOf(
            Ln(8f, 8f, 8f, 54f), Ln(56f, 8f, 56f, 54f),
            Ci(8f, 52f, 1.8f), Ci(56f, 52f, 1.8f)
        ),
        a = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 22f to 32f, 15f to 42f)),
            Pl(listOf(32f to 24f, 42f to 32f, 49f to 42f)),
            Ln(13f, 44f, 17f, 40f), Ln(51f, 44f, 47f, 40f),
            Ln(15f, 42f, 8f, 52f), Ln(49f, 42f, 56f, 52f)
        ),
        b = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 25f to 14f, 28f to 7f)),
            Pl(listOf(32f to 24f, 39f to 14f, 36f to 7f)),
            Ln(26f, 8f, 30f, 5f), Ln(38f, 8f, 34f, 5f),
            Ln(28f, 7f, 8f, 52f), Ln(36f, 7f, 56f, 52f)
        )
    , eq = setOf(6, 7, 8, 9), bp = "HTLLAAGGGG"),
    "crossover" to AnimPicto(
        bg = listOf(
            Ln(8f, 8f, 8f, 54f), Ln(56f, 8f, 56f, 54f),
            Ci(8f, 10f, 1.8f), Ci(56f, 10f, 1.8f)
        ),
        a = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 22f to 18f, 14f to 12f)),
            Pl(listOf(32f to 24f, 42f to 18f, 50f to 12f)),
            Ln(12f, 14f, 16f, 10f), Ln(52f, 14f, 48f, 10f),
            Ln(14f, 12f, 8f, 10f), Ln(50f, 12f, 56f, 10f)
        ),
        b = listOf(
            Ci(32f, 14f, 3.5f), Ln(32f, 18f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 24f, 26f to 36f, 29f to 44f)),
            Pl(listOf(32f to 24f, 38f to 36f, 35f to 44f)),
            Ln(27f, 46f, 31f, 42f), Ln(37f, 46f, 33f, 42f),
            Ln(29f, 44f, 8f, 10f), Ln(35f, 44f, 56f, 10f)
        )
    , eq = setOf(6, 7, 8, 9), bp = "HTLLAAGGGG"),
    // Espalda: variantes de remo con barra
    "tbar_row" to AnimPicto(
        bg = listOf(Ci(10f, 52f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(38f, 14f, 3.5f), Ln(36f, 17f, 26f, 29f),
            Pl(listOf(26f to 29f, 24f to 44f, 26f to 54f)),
            Ln(35f, 20f, 39f, 40f), Ln(37f, 19f, 41f, 40f),
            Ln(10f, 52f, 40f, 42f), Ci(41f, 40f, 4f), Ci(41f, 40f, 2.2f)
        ),
        b = listOf(
            Ci(38f, 14f, 3.5f), Ln(36f, 17f, 26f, 29f),
            Pl(listOf(26f to 29f, 24f to 44f, 26f to 54f)),
            Ln(35f, 20f, 37f, 31f), Ln(37f, 19f, 39f, 31f),
            Ln(10f, 52f, 38f, 32f), Ci(39f, 30f, 4f), Ci(39f, 30f, 2.2f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "pendlay_row" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(46f, 24f, 3.5f), Ln(43f, 26f, 23f, 32f), Ln(23f, 32f, 23f, 54f),
            Ln(33f, 29f, 35f, 50f), Ln(36f, 28f, 38f, 50f), Ln(24f, 50f, 48f, 50f),
            Ci(26f, 50f, 3.8f), Ci(46f, 50f, 3.8f)
        ),
        b = listOf(
            Ci(44f, 20f, 3.5f), Ln(41f, 23f, 23f, 32f), Ln(23f, 32f, 23f, 54f),
            Ln(33f, 28f, 34f, 35f), Ln(36f, 27f, 37f, 35f), Ln(22f, 35f, 46f, 35f),
            Ci(24f, 35f, 3.8f), Ci(44f, 35f, 3.8f)
        )
    , eq = setOf(5, 6, 7), bp = "HTLAAGGG"),
    "meadows_row" to AnimPicto(
        bg = listOf(Ci(8f, 52f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(36f, 14f, 3.5f), Ln(34f, 17f, 24f, 28f),
            Pl(listOf(24f to 28f, 22f to 42f, 24f to 54f)),
            Pl(listOf(24f to 28f, 30f to 44f, 33f to 54f)),
            Ln(33f, 20f, 30f, 40f), Ln(8f, 52f, 30f, 40f), Ci(27f, 42f, 3f)
        ),
        b = listOf(
            Ci(36f, 14f, 3.5f), Ln(34f, 17f, 24f, 28f),
            Pl(listOf(24f to 28f, 22f to 42f, 24f to 54f)),
            Pl(listOf(24f to 28f, 30f to 44f, 33f to 54f)),
            Ln(33f, 20f, 32f, 28f), Ln(8f, 52f, 32f, 28f), Ci(29f, 31f, 3f)
        )
    , eq = setOf(5, 6), bp = "HTLLAGG"),
    // Glúteo: variantes de hip thrust
    "glute_bridge" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 50f, 3.5f), Ln(16f, 50f, 32f, 46f),
            Pl(listOf(32f to 46f, 43f to 38f, 45f to 52f)),
            Ln(20f, 50f, 26f, 48f)
        ),
        b = listOf(
            Ci(12f, 50f, 3.5f), Ln(16f, 50f, 32f, 38f),
            Pl(listOf(32f to 38f, 43f to 36f, 45f to 52f)),
            Ln(20f, 48f, 26f, 44f)
        )
    , bp = "HTLL"),
    "frog_pump" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 50f, 3.5f), Ln(16f, 50f, 30f, 48f),
            Pl(listOf(30f to 48f, 40f to 36f, 47f to 48f)),
            Pl(listOf(30f to 48f, 38f to 43f, 47f to 48f))
        ),
        b = listOf(
            Ci(12f, 50f, 3.5f), Ln(16f, 50f, 30f, 41f),
            Pl(listOf(30f to 41f, 40f to 32f, 47f to 48f)),
            Pl(listOf(30f to 41f, 38f to 39f, 47f to 48f))
        )
    , bp = "HTLL"),
    "single_hip_thrust" to AnimPicto(
        bg = listOf(Ln(8f, 30f, 20f, 30f), Ln(11f, 30f, 11f, 46f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(12f, 22f, 3.5f), Ln(15f, 26f, 32f, 36f),
            Pl(listOf(32f to 36f, 43f to 43f, 43f to 52f)),
            Ln(32f, 36f, 49f, 31f)
        ),
        b = listOf(
            Ci(12f, 22f, 3.5f), Ln(15f, 26f, 32f, 28f),
            Pl(listOf(32f to 28f, 43f to 38f, 43f to 52f)),
            Ln(32f, 28f, 51f, 24f)
        )
    , bp = "HTLL"),
    // Hombro: variantes de press militar
    "landmine_press" to AnimPicto(
        bg = listOf(Ci(8f, 52f, 2f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 14f, 3.5f), Ln(30f, 18f, 30f, 40f),
            Pl(listOf(30f to 40f, 25f to 54f)), Pl(listOf(30f to 40f, 36f to 54f)),
            Ln(30f, 22f, 25f, 19f), Ln(8f, 52f, 25f, 19f), Ci(23f, 22f, 2.5f)
        ),
        b = listOf(
            Ci(30f, 14f, 3.5f), Ln(30f, 18f, 30f, 40f),
            Pl(listOf(30f to 40f, 25f to 54f)), Pl(listOf(30f to 40f, 36f to 54f)),
            Ln(30f, 22f, 19f, 8f), Ln(8f, 52f, 19f, 8f), Ci(18f, 11f, 2.5f)
        )
    , eq = setOf(5, 6), bp = "HTLLAGG"),
    "push_press" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 19f, 3.5f), Ln(32f, 23f, 31f, 38f),
            Pl(listOf(31f to 38f, 27f to 46f, 29f to 54f)),
            Pl(listOf(31f to 38f, 36f to 46f, 33f to 54f)),
            Ln(32f, 25f, 25f, 24f), Ln(32f, 25f, 39f, 24f),
            Ln(18f, 24f, 46f, 24f), Ci(20f, 24f, 2.5f), Ci(44f, 24f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 34f),
            Pl(listOf(32f to 34f, 29f to 44f, 29f to 53f)),
            Pl(listOf(32f to 34f, 35f to 44f, 35f to 53f)),
            Ln(32f, 19f, 24f, 7f), Ln(32f, 19f, 40f, 7f),
            Ln(17f, 7f, 47f, 7f), Ci(19f, 7f, 2.5f), Ci(45f, 7f, 2.5f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    "smith_ohp" to AnimPicto(
        bg = listOf(Ln(16f, 6f, 16f, 54f), Ln(48f, 6f, 48f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 21f, 3.5f), Ln(32f, 25f, 32f, 42f),
            Pl(listOf(32f to 42f, 27f to 54f)), Pl(listOf(32f to 42f, 38f to 54f)),
            Ln(32f, 27f, 25f, 26f), Ln(32f, 27f, 39f, 26f),
            Ln(16f, 26f, 48f, 26f), Ci(19f, 26f, 2f), Ci(45f, 26f, 2f)
        ),
        b = listOf(
            Ci(32f, 21f, 3.5f), Ln(32f, 25f, 32f, 42f),
            Pl(listOf(32f to 42f, 27f to 54f)), Pl(listOf(32f to 42f, 38f to 54f)),
            Ln(32f, 27f, 24f, 11f), Ln(32f, 27f, 40f, 11f),
            Ln(16f, 11f, 48f, 11f), Ci(19f, 11f, 2f), Ci(45f, 11f, 2f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    // Hombro: variantes de elevación lateral
    "cable_lateral" to AnimPicto(
        bg = listOf(Ln(8f, 16f, 8f, 54f), Ci(8f, 52f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(38f, 13f, 3.5f), Ln(38f, 17f, 38f, 40f),
            Pl(listOf(38f to 40f, 33f to 54f)), Pl(listOf(38f to 40f, 44f to 54f)),
            Ln(38f, 23f, 30f, 38f), Ln(30f, 38f, 8f, 52f)
        ),
        b = listOf(
            Ci(38f, 13f, 3.5f), Ln(38f, 17f, 38f, 40f),
            Pl(listOf(38f to 40f, 33f to 54f)), Pl(listOf(38f to 40f, 44f to 54f)),
            Ln(38f, 23f, 54f, 19f), Ln(54f, 19f, 8f, 52f)
        )
    , eq = setOf(5), bp = "HTLLAG"),
    "machine_lateral" to AnimPicto(
        bg = listOf(Ln(26f, 46f, 38f, 46f), Ln(32f, 46f, 32f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 25f to 47f, 25f to 54f)),
            Pl(listOf(32f to 40f, 39f to 47f, 39f to 54f)),
            Ln(32f, 22f, 24f, 34f), Ln(32f, 22f, 40f, 34f),
            Rc(19f, 31f, 7f, 4f, 1f), Rc(38f, 31f, 7f, 4f, 1f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 25f to 47f, 25f to 54f)),
            Pl(listOf(32f to 40f, 39f to 47f, 39f to 54f)),
            Ln(32f, 22f, 16f, 24f), Ln(32f, 22f, 48f, 24f),
            Rc(12f, 21f, 7f, 4f, 1f), Rc(45f, 21f, 7f, 4f, 1f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "y_raise" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 23f, 26f, 38f), Ln(32f, 23f, 38f, 38f),
            Ci(25f, 40f, 1.8f), Ci(39f, 40f, 1.8f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 23f, 18f, 9f), Ln(32f, 23f, 46f, 9f),
            Ci(16f, 7f, 1.8f), Ci(48f, 7f, 1.8f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    // Tríceps: variantes de press francés
    "jm_press" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(29f, 38f, 29f, 24f), Ln(34f, 38f, 34f, 24f), Ln(21f, 24f, 42f, 24f)
        ),
        b = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(29f, 38f, 23f, 28f), Ln(34f, 38f, 27f, 27f), Ln(15f, 29f, 33f, 26f)
        )
    , eq = setOf(5), bp = "HTLALG"),
    "db_skull" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(29f, 38f, 30f, 26f), Ln(33f, 38f, 34f, 26f),
            Ln(30f, 26f, 32f, 15f), Ln(34f, 26f, 36f, 16f),
            Ci(32f, 13f, 2f), Ci(36f, 14f, 2f)
        ),
        b = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Ln(29f, 38f, 30f, 26f), Ln(33f, 38f, 34f, 26f),
            Ln(30f, 26f, 21f, 20f), Ln(34f, 26f, 25f, 21f),
            Ci(19f, 19f, 2f), Ci(23f, 20f, 2f)
        )
    , eq = setOf(7, 8), bp = "HTLAAAAGG"),
    "tate_press" to AnimPicto(
        bg = listOf(Ln(10f, 44f, 54f, 44f), Ln(16f, 44f, 16f, 52f), Ln(48f, 44f, 48f, 52f)),
        a = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Pl(listOf(29f to 38f, 28f to 30f, 28f to 22f)),
            Pl(listOf(34f to 38f, 35f to 30f, 35f to 22f)),
            Ci(28f, 20f, 2f), Ci(35f, 20f, 2f)
        ),
        b = listOf(
            Ci(16f, 37f, 3.5f), Ln(20f, 38f, 42f, 38f),
            Pl(listOf(42f to 38f, 48f to 44f)),
            Pl(listOf(29f to 38f, 22f to 32f, 30f to 35f)),
            Pl(listOf(34f to 38f, 41f to 32f, 33f to 35f)),
            Ci(30f, 34f, 2f), Ci(33f, 34f, 2f)
        )
    , eq = setOf(5, 6), bp = "HTLALGG"),
)

private fun animsUnicas3(): Map<String, AnimPicto> = mapOf(
    // Pecho: variantes de press inclinado
    "incline_db" to AnimPicto(
        bg = listOf(Ln(11f, 29f, 28f, 47f), Ln(34f, 42f, 34f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 23f, 23f), Ln(25f, 37f, 28f, 27f),
            Ci(23f, 20.5f, 2.5f), Ci(28f, 24.5f, 2.5f)
        ),
        b = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 26f, 16f), Ln(25f, 37f, 31f, 20f),
            Ci(27f, 13.5f, 2.5f), Ci(32f, 17.5f, 2.5f)
        )
    , eq = setOf(5, 6), bp = "HTLALGG"),
    "incline_machine" to AnimPicto(
        bg = listOf(
            Ln(11f, 29f, 28f, 47f), Ln(34f, 42f, 34f, 54f),
            Rc(50f, 32f, 7f, 12f, 1f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 23f, 23f), Ln(25f, 37f, 28f, 27f),
            Ln(20f, 21f, 32f, 26f), Ln(32f, 26f, 52f, 36f)
        ),
        b = listOf(
            Ci(13f, 22f, 3.5f), Ln(15f, 26f, 30f, 44f),
            Pl(listOf(30f to 44f, 40f to 46f, 42f to 54f)),
            Ln(20f, 32f, 26f, 16f), Ln(25f, 37f, 31f, 20f),
            Ln(23f, 14f, 35f, 19f), Ln(35f, 19f, 52f, 36f)
        )
    , eq = setOf(5, 6), bp = "HTLALGG"),
    // Pecho: variantes de flexiones
    "weighted_pushup" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(11f, 26f, 3.5f), Ln(15f, 29f, 46f, 42f), Ln(46f, 42f, 53f, 52f),
            Pl(listOf(20f to 31f, 21f to 41f, 22f to 52f)),
            Pl(listOf(26f to 30f, 27f to 41f, 28f to 52f)),
            Ci(27f, 27f, 3.2f)
        ),
        b = listOf(
            Ci(11f, 38f, 3.5f), Ln(15f, 41f, 46f, 46f), Ln(46f, 46f, 53f, 52f),
            Pl(listOf(19f to 43f, 14f to 48f, 22f to 52f)),
            Pl(listOf(25f to 44f, 20f to 50f, 28f to 52f)),
            Ci(27f, 39f, 3.2f)
        )
    , eq = setOf(5), bp = "HTLAAG"),
    "diamond_pushup" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(11f, 26f, 3.5f), Ln(15f, 29f, 46f, 42f), Ln(46f, 42f, 53f, 52f),
            Pl(listOf(20f to 31f, 22f to 41f, 23f to 52f)),
            Pl(listOf(26f to 30f, 25f to 41f, 24f to 52f)),
            Ln(21f, 50f, 23f, 48f), Ln(26f, 50f, 24f, 48f)
        ),
        b = listOf(
            Ci(11f, 38f, 3.5f), Ln(15f, 41f, 46f, 46f), Ln(46f, 46f, 53f, 52f),
            Pl(listOf(19f to 43f, 21f to 48f, 23f to 52f)),
            Pl(listOf(25f to 44f, 24f to 48f, 24f to 52f)),
            Ln(21f, 50f, 23f, 48f), Ln(26f, 50f, 24f, 48f)
        )
    , bp = "HTLAAAA"),
    // Espalda: variantes de dominadas
    "assist_pullup" to AnimPicto(
        bg = listOf(Ln(12f, 11f, 52f, 11f), Ln(14f, 11f, 14f, 54f), Ln(50f, 11f, 50f, 54f)),
        a = listOf(
            Ci(32f, 22f, 3.5f), Ln(32f, 26f, 32f, 40f),
            Ln(32f, 28f, 24f, 11f), Ln(32f, 28f, 40f, 11f),
            Pl(listOf(32f to 40f, 29f to 46f, 37f to 47f)),
            Rc(26f, 46f, 12f, 4f, 1f)
        ),
        b = listOf(
            Ci(32f, 13f, 3.5f), Ln(32f, 17f, 32f, 31f),
            Ln(32f, 19f, 24f, 11f), Ln(32f, 19f, 40f, 11f),
            Pl(listOf(32f to 31f, 29f to 37f, 37f to 38f)),
            Rc(26f, 37f, 12f, 4f, 1f)
        )
    , eq = setOf(5), bp = "HTAALG"),
    "chinup" to AnimPicto(
        bg = listOf(Ln(12f, 11f, 52f, 11f)),
        a = listOf(
            Ci(32f, 22f, 3.5f), Ln(32f, 26f, 32f, 44f),
            Ln(32f, 28f, 27f, 11f), Ln(32f, 28f, 37f, 11f),
            Pl(listOf(32f to 44f, 27f to 52f, 32f to 56f)),
            Ci(27f, 11f, 1.5f), Ci(37f, 11f, 1.5f)
        ),
        b = listOf(
            Ci(32f, 11f, 3.5f), Ln(32f, 15f, 32f, 33f),
            Ln(32f, 17f, 27f, 11f), Ln(32f, 17f, 37f, 11f),
            Pl(listOf(32f to 33f, 27f to 41f, 32f to 45f)),
            Ci(27f, 11f, 1.5f), Ci(37f, 11f, 1.5f)
        )
    , bp = "HTAALAA"),
    // Espalda: variantes de remo sentado
    "machine_row" to AnimPicto(
        bg = listOf(Ln(16f, 48f, 30f, 48f), Ln(36f, 22f, 36f, 44f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 29f, 42f),
            Pl(listOf(29f to 42f, 38f to 46f, 42f to 52f)),
            Pl(listOf(30f to 25f, 38f to 26f, 45f to 27f)),
            Ln(45f, 23f, 45f, 31f)
        ),
        b = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 29f, 42f),
            Pl(listOf(29f to 42f, 38f to 46f, 42f to 52f)),
            Pl(listOf(30f to 25f, 26f to 31f, 39f to 28f)),
            Ln(39f, 24f, 39f, 32f)
        )
    , eq = setOf(4), bp = "HTLAG"),
    "chest_row" to AnimPicto(
        bg = listOf(Ln(16f, 26f, 38f, 44f), Ln(30f, 40f, 30f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(14f, 21f, 3.5f), Ln(17f, 24f, 34f, 40f),
            Pl(listOf(34f to 40f, 42f to 46f, 46f to 54f)),
            Ln(22f, 29f, 21f, 43f), Ln(27f, 33f, 26f, 47f),
            Ci(21f, 45.5f, 2.5f), Ci(26f, 49.5f, 2.5f)
        ),
        b = listOf(
            Ci(14f, 21f, 3.5f), Ln(17f, 24f, 34f, 40f),
            Pl(listOf(34f to 40f, 42f to 46f, 46f to 54f)),
            Ln(22f, 29f, 24f, 34f), Ln(27f, 33f, 29f, 38f),
            Ci(24f, 36.5f, 2.5f), Ci(29f, 40.5f, 2.5f)
        )
    , eq = setOf(5, 6), bp = "HTLALGG"),
    // Pierna: variantes de gemelo
    "press_calf" to AnimPicto(
        bg = listOf(Ln(8f, 30f, 13f, 44f), Ln(12f, 46f, 31f, 52f)),
        a = listOf(
            Ci(14f, 35f, 3.5f), Ln(17f, 38f, 29f, 46f), Ln(18f, 40f, 24f, 45f),
            Pl(listOf(29f to 46f, 38f to 36f, 45f to 28f)),
            Ln(41f, 20f, 51f, 32f), Ln(44f, 26f, 47f, 30f)
        ),
        b = listOf(
            Ci(14f, 35f, 3.5f), Ln(17f, 38f, 29f, 46f), Ln(18f, 40f, 24f, 45f),
            Pl(listOf(29f to 46f, 38f to 36f, 47f to 26f)),
            Ln(43f, 18f, 53f, 30f), Ln(46f, 24f, 49f, 28f)
        )
    , bp = "HTALLL"),
    "donkey_calf" to AnimPicto(
        bg = listOf(
            Rc(6f, 32f, 10f, 6f, 1f), Rc(36f, 50f, 14f, 4f, 1f), Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(12f, 24f, 3.5f), Ln(16f, 27f, 36f, 30f), Ln(18f, 29f, 13f, 34f),
            Ln(36f, 30f, 38f, 46f), Ln(35f, 50f, 41f, 45f)
        ),
        b = listOf(
            Ci(12f, 22f, 3.5f), Ln(16f, 25f, 36f, 26f), Ln(18f, 27f, 13f, 34f),
            Ln(36f, 26f, 38f, 42f), Ln(35f, 47f, 41f, 41f)
        )
    , bp = "HTALL"),
    // Hombro: variantes de press sentado
    "arnold_press" to AnimPicto(
        bg = listOf(Ln(21f, 44f, 34f, 44f), Ln(25f, 44f, 25f, 54f)),
        a = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Pl(listOf(30f to 23f, 24f to 22f, 26f to 15f)),
            Pl(listOf(30f to 23f, 36f to 22f, 34f to 15f)),
            Ci(26f, 13f, 2f), Ci(34f, 13f, 2f)
        ),
        b = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Pl(listOf(30f to 23f, 23f to 17f, 23f to 10f)),
            Pl(listOf(30f to 23f, 37f to 17f, 37f to 10f)),
            Ci(23f, 8f, 2f), Ci(37f, 8f, 2f)
        )
    , eq = setOf(5, 6), bp = "HTLAAGG"),
    "machine_shoulder" to AnimPicto(
        bg = listOf(
            Ln(21f, 44f, 34f, 44f), Ln(25f, 44f, 25f, 54f),
            Ln(48f, 8f, 48f, 54f), Rc(50f, 22f, 7f, 12f, 1f)
        ),
        a = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Ln(30f, 23f, 24f, 20f), Ln(30f, 23f, 38f, 20f),
            Ln(20f, 20f, 42f, 20f), Ln(42f, 20f, 48f, 17f)
        ),
        b = listOf(
            Ci(30f, 17f, 3.5f), Ln(30f, 21f, 30f, 38f),
            Pl(listOf(30f to 38f, 42f to 40f, 44f to 52f)),
            Ln(30f, 23f, 24f, 8f), Ln(30f, 23f, 38f, 8f),
            Ln(20f, 8f, 42f, 8f), Ln(42f, 8f, 48f, 12f)
        )
    , eq = setOf(5), bp = "HTLAAGA"),
    // Hombro: variantes de pájaros
    "reverse_pec" to AnimPicto(
        bg = listOf(
            Ln(20f, 46f, 34f, 46f), Ln(27f, 46f, 27f, 54f), Ln(18f, 20f, 18f, 42f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(24f, 14f, 3.5f), Ln(24f, 18f, 25f, 42f),
            Pl(listOf(25f to 42f, 33f to 46f, 35f to 53f)),
            Ln(24f, 23f, 10f, 25f), Ln(25f, 26f, 10f, 29f)
        ),
        b = listOf(
            Ci(24f, 14f, 3.5f), Ln(24f, 18f, 25f, 42f),
            Pl(listOf(25f to 42f, 33f to 46f, 35f to 53f)),
            Ln(24f, 23f, 40f, 21f), Ln(25f, 26f, 41f, 27f)
        )
    , bp = "HTLAA"),
    "band_pull_apart" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 25f, 22f), Ln(32f, 21f, 39f, 22f), Ln(25f, 24f, 39f, 24f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 21f, 14f, 20f), Ln(32f, 21f, 50f, 20f), Ln(14f, 22f, 50f, 22f)
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    // Bíceps: variantes de curl apoyado
    "concentration_curl" to AnimPicto(
        bg = listOf(
            Ln(30f, 42f, 46f, 42f), Ln(33f, 42f, 33f, 52f), Ln(43f, 42f, 43f, 52f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(34f, 13f, 3.5f), Ln(34f, 17f, 36f, 40f),
            Ln(36f, 40f, 24f, 44f), Ln(24f, 44f, 24f, 54f),
            Ln(34f, 21f, 28f, 39f), Ln(28f, 39f, 26f, 49f), Ci(26f, 51.5f, 2.5f)
        ),
        b = listOf(
            Ci(34f, 13f, 3.5f), Ln(34f, 17f, 36f, 40f),
            Ln(36f, 40f, 24f, 44f), Ln(24f, 44f, 24f, 54f),
            Ln(34f, 21f, 28f, 39f), Ln(28f, 39f, 33f, 31f), Ci(35f, 29.5f, 2.5f)
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    "spider_curl" to AnimPicto(
        bg = listOf(Ln(18f, 24f, 40f, 44f), Ln(32f, 38f, 32f, 54f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(15f, 19f, 3.5f), Ln(18f, 22f, 33f, 34f),
            Pl(listOf(33f to 34f, 42f to 42f, 46f to 52f)),
            Ln(24f, 27f, 23f, 36f), Ln(23f, 36f, 22f, 45f), Ln(18f, 46f, 26f, 44f)
        ),
        b = listOf(
            Ci(15f, 19f, 3.5f), Ln(18f, 22f, 33f, 34f),
            Pl(listOf(33f to 34f, 42f to 42f, 46f to 52f)),
            Ln(24f, 27f, 23f, 36f), Ln(23f, 36f, 29f, 30f), Ln(25f, 31f, 33f, 29f)
        )
    , eq = setOf(5), bp = "HTLAAG"),
    // Tríceps: variantes de extensión en polea
    "rope_pushdown" to AnimPicto(
        bg = listOf(Ln(41f, 6f, 47f, 6f), Ln(49f, 4f, 49f, 54f)),
        a = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 36f, 31f), Ln(36f, 31f, 38f, 25f),
            Ln(44f, 8f, 38f, 25f), Ln(38f, 25f, 35f, 30f), Ln(38f, 25f, 41f, 30f)
        ),
        b = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 36f, 31f), Ln(36f, 31f, 39f, 40f),
            Ln(44f, 8f, 39f, 40f), Ln(39f, 40f, 34f, 46f), Ln(39f, 40f, 44f, 46f)
        )
    , eq = setOf(6, 7, 8), bp = "HTLLAAGGG"),
    "one_arm_pushdown" to AnimPicto(
        bg = listOf(Ln(41f, 6f, 47f, 6f), Ln(49f, 4f, 49f, 54f)),
        a = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 24f, 33f), Ln(27f, 23f, 36f, 31f),
            Ln(36f, 31f, 39f, 24f), Ln(44f, 8f, 39f, 24f)
        ),
        b = listOf(
            Ci(27f, 15f, 3.5f), Ln(27f, 19f, 27f, 42f),
            Pl(listOf(27f to 42f, 23f to 54f)), Pl(listOf(27f to 42f, 33f to 54f)),
            Ln(27f, 23f, 24f, 33f), Ln(27f, 23f, 36f, 31f),
            Ln(36f, 31f, 40f, 40f), Ln(44f, 8f, 40f, 40f)
        )
    , eq = setOf(7), bp = "HTLLAAAG"),
    // Máquinas y variantes sueltas
    "machine_dip" to AnimPicto(
        bg = listOf(
            Ln(18f, 46f, 32f, 46f), Ln(25f, 46f, 25f, 54f),
            Ln(48f, 10f, 48f, 54f), Rc(50f, 20f, 7f, 10f, 1f)
        ),
        a = listOf(
            Ci(26f, 14f, 3.5f), Ln(26f, 18f, 27f, 44f),
            Pl(listOf(27f to 44f, 20f to 48f, 20f to 54f)),
            Pl(listOf(26f to 22f, 34f to 22f, 38f to 28f)),
            Ln(36f, 28f, 42f, 28f), Ln(42f, 28f, 48f, 24f)
        ),
        b = listOf(
            Ci(26f, 14f, 3.5f), Ln(26f, 18f, 27f, 44f),
            Pl(listOf(27f to 44f, 20f to 48f, 20f to 54f)),
            Pl(listOf(26f to 22f, 34f to 28f, 38f to 38f)),
            Ln(36f, 38f, 42f, 38f), Ln(42f, 38f, 48f, 34f)
        )
    , eq = setOf(4, 5), bp = "HTLAGG"),
    "close_pulldown" to AnimPicto(
        bg = listOf(Ln(28f, 7f, 36f, 7f), Ln(23f, 48f, 38f, 48f)),
        a = listOf(
            Ln(32f, 7f, 32f, 13f), Ci(32f, 23f, 3.5f), Ln(32f, 27f, 32f, 42f),
            Ln(32f, 29f, 29f, 15f), Ln(32f, 29f, 35f, 15f),
            Ln(29f, 13f, 32f, 15f), Ln(35f, 13f, 32f, 15f),
            Pl(listOf(32f to 42f, 42f to 43f, 43f to 54f))
        ),
        b = listOf(
            Ln(32f, 7f, 32f, 26f), Ci(32f, 23f, 3.5f), Ln(32f, 27f, 32f, 42f),
            Ln(32f, 29f, 29f, 28f), Ln(32f, 29f, 35f, 28f),
            Ln(29f, 26f, 32f, 28f), Ln(35f, 26f, 32f, 28f),
            Pl(listOf(32f to 42f, 42f to 43f, 43f to 54f))
        )
    , eq = setOf(0, 5, 6), bp = "GHTAAGGL"),
    "machine_pullover" to AnimPicto(
        bg = listOf(
            Ln(24f, 44f, 38f, 44f), Ln(31f, 44f, 31f, 54f), Ci(44f, 20f, 2f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(28f, 16f, 3.5f), Ln(28f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 24f to 48f, 24f to 54f)),
            Pl(listOf(28f to 22f, 30f to 15f, 30f to 9f)),
            Ln(44f, 20f, 30f, 9f)
        ),
        b = listOf(
            Ci(28f, 16f, 3.5f), Ln(28f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 24f to 48f, 24f to 54f)),
            Pl(listOf(28f to 22f, 25f to 26f, 26f to 31f)),
            Ln(44f, 20f, 26f, 31f)
        )
    , eq = setOf(4), bp = "HTLAG"),
    "hack_squat" to AnimPicto(
        bg = listOf(Ln(46f, 10f, 20f, 48f), Ln(12f, 48f, 30f, 48f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(42f, 13f, 3.5f), Ln(40f, 17f, 32f, 29f), Ln(38f, 19f, 43f, 15f),
            Pl(listOf(32f to 29f, 27f to 39f, 18f to 46f)),
            Pl(listOf(32f to 29f, 29f to 40f, 22f to 47f))
        ),
        b = listOf(
            Ci(35f, 23f, 3.5f), Ln(33f, 27f, 26f, 37f), Ln(31f, 29f, 36f, 25f),
            Pl(listOf(26f to 37f, 30f to 44f, 18f to 46f)),
            Pl(listOf(26f to 37f, 32f to 45f, 22f to 47f))
        )
    , eq = setOf(2), bp = "HTGLL"),
    "machine_kickback" to AnimPicto(
        bg = listOf(
            Ln(18f, 18f, 18f, 54f), Ln(18f, 24f, 28f, 24f), Rc(14f, 50f, 14f, 4f, 1f),
            Ln(8f, 54f, 56f, 54f)
        ),
        a = listOf(
            Ci(24f, 13f, 3.5f), Ln(24f, 17f, 26f, 32f), Ln(24f, 21f, 19f, 26f),
            Ln(26f, 32f, 24f, 50f),
            Pl(listOf(26f to 32f, 30f to 41f, 30f to 49f)),
            Ln(27f, 51f, 33f, 49f)
        ),
        b = listOf(
            Ci(24f, 13f, 3.5f), Ln(24f, 17f, 26f, 32f), Ln(24f, 21f, 19f, 26f),
            Ln(26f, 32f, 24f, 50f),
            Pl(listOf(26f to 32f, 37f to 38f, 47f to 36f)),
            Ln(45f, 33f, 50f, 39f)
        )
    , eq = setOf(5), bp = "HTALLG"),
    "hip_adduction" to AnimPicto(
        bg = listOf(Ln(24f, 46f, 40f, 46f), Ln(28f, 46f, 28f, 54f), Ln(36f, 46f, 36f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 36f),
            Ln(32f, 22f, 26f, 34f), Ln(32f, 22f, 38f, 34f),
            Ln(32f, 36f, 19f, 43f), Ln(19f, 43f, 17f, 54f),
            Ln(32f, 36f, 45f, 43f), Ln(45f, 43f, 47f, 54f),
            Ci(20f, 44f, 2f), Ci(44f, 44f, 2f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 36f),
            Ln(32f, 22f, 26f, 34f), Ln(32f, 22f, 38f, 34f),
            Ln(32f, 36f, 28f, 45f), Ln(28f, 45f, 28f, 54f),
            Ln(32f, 36f, 36f, 45f), Ln(36f, 45f, 36f, 54f),
            Ci(28.5f, 46f, 2f), Ci(35.5f, 46f, 2f)
        )
    , eq = setOf(8, 9), bp = "HTAALLLLGG"),
    "plate_raise" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(26f, 12f, 3.5f), Ln(26f, 16f, 26f, 40f),
            Pl(listOf(26f to 40f, 22f to 54f)), Pl(listOf(26f to 40f, 31f to 54f)),
            Ln(26f, 20f, 30f, 35f), Ln(27f, 21f, 33f, 34f), Ci(33f, 38f, 4f)
        ),
        b = listOf(
            Ci(26f, 12f, 3.5f), Ln(26f, 16f, 26f, 40f),
            Pl(listOf(26f to 40f, 22f to 54f)), Pl(listOf(26f to 40f, 31f to 54f)),
            Ln(26f, 20f, 42f, 17f), Ln(27f, 21f, 44f, 20f), Ci(46f, 19f, 4f)
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    "db_shrug" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 22f, 25f, 36f), Ln(32f, 22f, 39f, 36f),
            Ci(25f, 39f, 2.5f), Ci(39f, 39f, 2.5f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Ln(32f, 19f, 25f, 33f), Ln(32f, 19f, 39f, 33f),
            Ci(25f, 36f, 2.5f), Ci(39f, 36f, 2.5f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "db_upright" to AnimPicto(
        bg = listOf(Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 20f, 29f to 30f, 28f to 39f)),
            Pl(listOf(32f to 20f, 35f to 30f, 36f to 39f)),
            Ci(28f, 42f, 2.2f), Ci(36f, 42f, 2.2f)
        ),
        b = listOf(
            Ci(32f, 12f, 3.5f), Ln(32f, 16f, 32f, 40f),
            Pl(listOf(32f to 40f, 27f to 54f)), Pl(listOf(32f to 40f, 38f to 54f)),
            Pl(listOf(32f to 20f, 23f to 18f, 28f to 19f)),
            Pl(listOf(32f to 20f, 41f to 18f, 36f to 19f)),
            Ci(28f, 22f, 2.2f), Ci(36f, 22f, 2.2f)
        )
    , eq = setOf(6, 7), bp = "HTLLAAGG"),
    "overhead_cable" to AnimPicto(
        bg = listOf(Ln(52f, 20f, 52f, 54f), Ci(52f, 50f, 1.8f), Ln(8f, 54f, 56f, 54f)),
        a = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 26f to 54f)), Pl(listOf(30f to 42f, 35f to 54f)),
            Ln(30f, 22f, 36f, 12f), Ln(36f, 12f, 25f, 13f), Ln(25f, 13f, 52f, 50f)
        ),
        b = listOf(
            Ci(30f, 16f, 3.5f), Ln(30f, 20f, 30f, 42f),
            Pl(listOf(30f to 42f, 26f to 54f)), Pl(listOf(30f to 42f, 35f to 54f)),
            Ln(30f, 22f, 36f, 12f), Ln(36f, 12f, 38f, 3f), Ln(38f, 3f, 52f, 50f)
        )
    , eq = setOf(6), bp = "HTLLAAG"),
    "generic" to AnimPicto(
        bg = listOf(),
        a = listOf(
            Ln(20f, 33f, 44f, 31f),
            Rc(11f, 24f, 7f, 18f, 2f), Rc(46f, 22f, 7f, 18f, 2f)
        ),
        b = listOf(
            Ln(20f, 31f, 44f, 33f),
            Rc(11f, 22f, 7f, 18f, 2f), Rc(46f, 24f, 7f, 18f, 2f)
        )
    , bp = "XXX")
)

/*
 * Ejercicios cuya animación difiere del pictograma estático que usan.
 * Desde v2.24 CADA ejercicio del catálogo resuelve a una animación ÚNICA
 * (ningún par de ejercicios comparte clave de ANIM).
 */
private val ANIM_KEY: Map<String, String> = mapOf(
    // Trapecio y hombro
    "shrug" to "shrug", "dbshrug" to "db_shrug",
    "uprightrow" to "upright_row", "dbuprightrow" to "db_upright",
    "frontraise" to "front_raise", "platefrontraise" to "plate_raise",
    "cablelateral" to "cable_lateral", "lateralmachine" to "machine_lateral",
    "yraise" to "y_raise",
    "arnold" to "arnold_press", "machinesp" to "machine_shoulder",
    "landminepress" to "landmine_press", "pushpress" to "push_press",
    "smithpress" to "smith_ohp",
    "reversepec" to "reverse_pec", "bandpullapart" to "band_pull_apart",
    // Pecho
    "dbfly" to "db_fly", "pecdeck" to "pec_deck",
    "lowcablefly" to "low_fly", "crossover" to "crossover",
    "declinebench" to "press_decline", "dbpress" to "db_bench",
    "machinepress" to "machine_chest", "smithbench" to "smith_bench",
    "floorpress" to "floor_press", "declinedb" to "decline_db",
    "inclinedb" to "incline_db", "inclinemachine" to "incline_machine",
    "pushup" to "pushup", "weightedpushup" to "weighted_pushup",
    "diamondpushup" to "diamond_pushup",
    "machinedip" to "machine_dip",
    // Espalda
    "dbrow" to "db_row", "tbarrow" to "tbar_row",
    "pendlayrow" to "pendlay_row", "meadowsrow" to "meadows_row",
    "machinerow" to "machine_row", "chestrow" to "chest_row",
    "assistpullup" to "assist_pullup", "chinup" to "chinup",
    "closegrippulldown" to "close_pulldown",
    "straightarm" to "straight_arm", "machinepullover" to "machine_pullover",
    "rackpull" to "rack_pull", "trapbardeadlift" to "trapbar_dl",
    "rdl" to "rdl", "sumodeadlift" to "sumo_dl",
    "stiffdeadlift" to "stiff_dl", "singlelegrdl" to "single_rdl",
    "invrow" to "inv_row", "sealrow" to "seal_row",
    "goodmorning" to "good_morning", "backext" to "back_ext",
    // Piernas
    "frontsquat" to "front_squat", "smithsquat" to "smith_squat",
    "gobletsquat" to "goblet_squat", "boxsquat" to "box_squat",
    "sissysquat" to "sissy_squat", "beltsquat" to "belt_squat",
    "jumpsquat" to "jump_squat", "sumosquat" to "sumo_squat",
    "hacksquat" to "hack_squat", "pistolsquat" to "pistol",
    "wallsit" to "wall_sit", "stepup" to "step_up",
    "bulgarian" to "bulgarian", "walkinglunge" to "walking_lunge",
    "reverselunge" to "reverse_lunge", "curtsylunge" to "curtsy_lunge",
    "nordiccurl" to "nordic", "seatedlegcurl" to "seated_leg_curl",
    "seatedcalf" to "seated_calf", "presscalf" to "press_calf",
    "donkeycalf" to "donkey_calf", "sledpush" to "sled",
    // Glúteo
    "glutebridge" to "glute_bridge", "frogpump" to "frog_pump",
    "singlehipthrust" to "single_hip_thrust",
    "kickbackmachine" to "machine_kickback",
    "abduction" to "hip_side", "adduction" to "hip_adduction",
    "pullthrough" to "pull_through", "lateralwalk" to "lateral_walk",
    // Bíceps
    "dbcurl" to "db_curl", "hammer" to "hammer_curl",
    "inclinecurl" to "incline_curl", "cablecurl" to "cable_curl",
    "ezcurl" to "ez_curl", "cablehammer" to "rope_hammer",
    "machinecurl" to "machine_curl", "reversecurl" to "reverse_curl",
    "curl21s" to "curl_21", "dragcurl" to "drag_curl",
    "zottman" to "zottman_curl", "bayesiancurl" to "bayesian_curl",
    "concentration" to "concentration_curl", "spidercurl" to "spider_curl",
    // Tríceps
    "overheadtri" to "overhead_cable", "overheaddb" to "overhead_tri",
    "kickbacktri" to "tri_kickback",
    "ropepushdown" to "rope_pushdown", "onearmpushdown" to "one_arm_pushdown",
    "closegrip" to "close_grip",
    "jmpress" to "jm_press", "dbskull" to "db_skull", "tatepress" to "tate_press",
    "benchdip" to "bench_dip",
    // Core
    "pullover" to "pullover", "woodchopper" to "chop",
    "mountainclimber" to "mountain", "russiantwist" to "twist",
    "deadbug" to "deadbug", "renegaderow" to "renegade",
    "birddog" to "birddog", "sideplank" to "side_plank",
    "cablecrunch" to "cable_crunch",
    "situp" to "situp", "machinecrunch" to "machine_crunch",
    "declinesitup" to "decline_situp", "bicyclecrunch" to "bicycle_crunch"
)

private fun l(a: Float, b: Float, t: Float) = a + (b - a) * t

/** Interpola dos listas de elementos estructuralmente idénticas. */
private fun lerpEls(a: List<El>, b: List<El>, t: Float): List<El> =
    a.zip(b) { x, y ->
        when {
            x is Ln && y is Ln ->
                Ln(l(x.x1, y.x1, t), l(x.y1, y.y1, t), l(x.x2, y.x2, t), l(x.y2, y.y2, t))
            x is Ci && y is Ci ->
                Ci(l(x.cx, y.cx, t), l(x.cy, y.cy, t), l(x.r, y.r, t))
            x is Pl && y is Pl ->
                Pl(x.pts.zip(y.pts) { p, q -> l(p.first, q.first, t) to l(p.second, q.second, t) })
            x is Rc && y is Rc ->
                Rc(l(x.x, y.x, t), l(x.y, y.y, t), l(x.w, y.w, t), l(x.h, y.h, t), l(x.rx, y.rx, t))
            else -> x
        }
    }

private fun animKeyFor(exercise: String): String {
    if (exercise.startsWith("c:")) return "generic"
    ANIM_KEY[exercise]?.let { return it }
    return EX_PICTO[exercise] ?: "generic"
}

/** Puntos candidatos de un elemento para medir cuánto se mueve entre poses. */
private fun candPoints(e: El): List<Offset> = when (e) {
    is Ln -> listOf(Offset(e.x1, e.y1), Offset(e.x2, e.y2))
    is Ci -> listOf(Offset(e.cx, e.cy))
    is Pl -> e.pts.map { Offset(it.first, it.second) }
    is Rc -> listOf(Offset(e.x + e.w / 2f, e.y + e.h / 2f))
    else -> emptyList()
}

private val axisCache = HashMap<AnimPicto, Pair<Offset, Offset>?>()

/**
 * Eje del movimiento: el recorrido del punto que MÁS se desplaza entre la
 * pose inicial y la final (la barra, la mano, el pie...). Sobre él se dibuja
 * la flecha de doble punta que enseña hacia dónde va el ejercicio.
 */
private fun motionAxis(pic: AnimPicto): Pair<Offset, Offset>? = axisCache.getOrPut(pic) {
    var best: Pair<Offset, Offset>? = null
    var bestDist = 0f
    for (i in pic.a.indices) {
        if (i >= pic.b.size) break
        val pa = candPoints(pic.a[i])
        val pb = candPoints(pic.b[i])
        for (j in pa.indices) {
            if (j >= pb.size) break
            val d = (pb[j] - pa[j]).getDistance()
            if (d > bestDist) {
                bestDist = d
                best = pa[j] to pb[j]
            }
        }
    }
    // Solo los verdaderamente estáticos (plancha, genérico) quedan sin flecha
    if (bestDist >= 2.5f) best else null
}

private fun DrawScope.drawMotionArrow(pic: AnimPicto, color: Color, w: Float) {
    val (p0, q0) = motionAxis(pic) ?: return
    val dir = q0 - p0
    val len = dir.getDistance()
    if (len < 1f) return
    val u = Offset(dir.x / len, dir.y / len)
    var n = Offset(-u.y, u.x)

    // La flecha se anota AL LADO del recorrido (como en los diagramas de
    // gimnasio), corrida por la normal que apunta LEJOS del centro de la
    // figura para no quedar enterrada bajo el muñeco.
    var cx = 0f
    var cy = 0f
    var cnt = 0
    pic.a.forEach { e -> candPoints(e).forEach { cx += it.x; cy += it.y; cnt++ } }
    val centroid = if (cnt > 0) Offset(cx / cnt, cy / cnt) else Offset(32f, 32f)
    val mid = Offset((p0.x + q0.x) / 2f, (p0.y + q0.y) / 2f)
    val out = mid - centroid
    if (out.x * n.x + out.y * n.y < 0f) n = Offset(-n.x, -n.y)
    // Recorridos muy cortos (gemelos, encogimientos) se estiran a un largo
    // mínimo legible: la flecha señala la dirección, no la amplitud exacta.
    val visLen = kotlin.math.max(len, 7f)
    var p = mid - u * (visLen / 2f) + n * 4.5f
    var q = mid + u * (visLen / 2f) + n * 4.5f

    // Si el corrimiento la saca del lienzo, se empuja de vuelta adentro
    var sx = 0f
    var sy = 0f
    if (kotlin.math.min(p.x, q.x) < 2f) sx = 2f - kotlin.math.min(p.x, q.x)
    if (kotlin.math.max(p.x, q.x) > 62f) sx = 62f - kotlin.math.max(p.x, q.x)
    if (kotlin.math.min(p.y, q.y) < 2f) sy = 2f - kotlin.math.min(p.y, q.y)
    if (kotlin.math.max(p.y, q.y) > 62f) sy = 62f - kotlin.math.max(p.y, q.y)
    p += Offset(sx, sy)
    q += Offset(sx, sy)

    val c = color.copy(alpha = 0.75f)
    val h = kotlin.math.min(3.6f, visLen * 0.35f).coerceAtLeast(2.4f)
    drawLine(c, p, q, strokeWidth = w, cap = StrokeCap.Round)
    drawLine(c, q, q - u * h + n * (h * 0.7f), strokeWidth = w, cap = StrokeCap.Round)
    drawLine(c, q, q - u * h - n * (h * 0.7f), strokeWidth = w, cap = StrokeCap.Round)
    drawLine(c, p, p + u * h + n * (h * 0.7f), strokeWidth = w, cap = StrokeCap.Round)
    drawLine(c, p, p + u * h - n * (h * 0.7f), strokeWidth = w, cap = StrokeCap.Round)
}

/**
 * Reloj de animación compartido: un solo `withFrameNanos` alimenta a todas
 * las figuras a la vez (la lista del selector no crea un bucle por fila).
 * Devuelve el progreso 0→1→0 de una repetición, con PAUSA en cada extremo
 * para que se lean bien la postura inicial y la final. Va a mano, sin el
 * sistema de animación de Compose, para moverse aunque el sistema tenga el
 * ahorro de batería o "eliminar animaciones" activados.
 */
@Composable
private fun rememberRepPhase(periodMs: Float = 2600f): androidx.compose.runtime.State<Float> {
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { now ->
                val p = ((now / 1_000_000L) % periodMs.toLong()) / periodMs
                // 0..0.12 pausa abajo · sube · 0.5..0.62 pausa arriba · baja
                val tri = when {
                    p < 0.12f -> 0f
                    p < 0.5f -> (p - 0.12f) / 0.38f
                    p < 0.62f -> 1f
                    else -> 1f - (p - 0.62f) / 0.38f
                }
                phase.floatValue = tri * tri * (3f - 2f * tri) // suavizado
            }
        }
    }
    return phase
}

/*
 * Paleta FIJA del muñeco (v2.30, motor de rig anatómico): cuerpo CELESTE
 * de silueta limpia con contorno fino, SHORTS oscuros como prenda, y el
 * músculo que trabaja como INSERTO naranja brasa dentro de la silueta,
 * con halo. El equipo es sólido: gris muy oscuro el fijo (banco, torres,
 * suelo) y gris medio la carga móvil, dibujada DELANTE del cuerpo. El
 * color del grupo muscular sigue en el fondo del chip y en los textos.
 */
private val BodyFill = Color(0xFF8BCBEA)
private val BodyEdge = Color(0xFF2C6082)
private val ShortsFill = Color(0xFF343946)
private val ShortsEdge = Color(0xFF181A20)
private val MuscleFill = Color(0xFFFF7A42)
private val GearFixFill = Color(0xFF3A3E4A)
private val GearFixEdge = Color(0xFF181A20)
private val GearMovFill = Color(0xFF6C7384)
private val GearMovEdge = Color(0xFF1E2028)
private val ArrowGreen = Color(0xFF48E060)

/*
 * Proporciones del esqueleto (unidades del lienzo 64, para escala 1):
 * el muñeco se RECONSTRUYE sobre los datos viejos — de ellos solo se
 * toman los anclajes (columna, cabeza, manos, pies) y el equipo; las
 * longitudes de los huesos y los grosores son SIEMPRE estos, así todos
 * los ejercicios comparten la misma anatomía.
 */
private const val RIG_NECK = 2.1f
private const val RIG_HEADR = 3.4f
private const val RIG_TORSO = 16.5f
private const val RIG_ARM_U = 8.6f
private const val RIG_ARM_F = 8.0f
private const val RIG_LEG_U = 10.6f
private const val RIG_LEG_F = 9.6f
private const val RIG_FOOT = 4.2f
private const val RIG_SH_SEP = 4.2f
private const val RIG_HIP_SEP = 2.2f

private fun elPoints(el: El): List<Offset> = when (el) {
    is Ln -> listOf(Offset(el.x1, el.y1), Offset(el.x2, el.y2))
    is Pl -> el.pts.map { Offset(it.first, it.second) }
    is Ci -> listOf(Offset(el.cx, el.cy))
    else -> emptyList()
}

/** (distancia mínima a la polilínea, posición s 0..1 a lo largo de ella). */
private fun polyDistS(p: Offset, pts: List<Offset>): Pair<Float, Float> {
    if (pts.isEmpty()) return Float.MAX_VALUE to 0f
    if (pts.size == 1) return (p - pts[0]).getDistance() to 0f
    var total = 0f
    for (k in 0 until pts.size - 1) total += (pts[k + 1] - pts[k]).getDistance()
    if (total < 1e-6f) total = 1e-6f
    var bestD = Float.MAX_VALUE
    var bestS = 0f
    var acc = 0f
    for (k in 0 until pts.size - 1) {
        val a = pts[k]
        val b = pts[k + 1]
        val d = b - a
        val len = d.getDistance()
        val len2 = len * len
        val t = if (len2 < 1e-6f) 0f
        else (((p.x - a.x) * d.x + (p.y - a.y) * d.y) / len2).coerceIn(0f, 1f)
        val proj = Offset(a.x + d.x * t, a.y + d.y * t)
        val dist = (p - proj).getDistance()
        if (dist < bestD) {
            bestD = dist
            bestS = (acc + t * len) / total
        }
        acc += len
    }
    return bestD to bestS
}

/** Punto de la polilínea en la posición s 0..1 de su recorrido. */
private fun pointAt(pts: List<Offset>, s: Float): Offset {
    if (pts.size == 1) return pts[0]
    var total = 0f
    for (k in 0 until pts.size - 1) total += (pts[k + 1] - pts[k]).getDistance()
    if (total < 1e-6f) return pts[0]
    val goal = s.coerceIn(0f, 1f) * total
    var acc = 0f
    for (k in 0 until pts.size - 1) {
        val len = (pts[k + 1] - pts[k]).getDistance()
        if (acc + len >= goal || k == pts.size - 2) {
            val t = if (len < 1e-6f) 0f else ((goal - acc) / len).coerceIn(0f, 1f)
            return Offset(
                pts[k].x + (pts[k + 1].x - pts[k].x) * t,
                pts[k].y + (pts[k + 1].y - pts[k].y) * t
            )
        }
        acc += len
    }
    return pts.last()
}

private fun chainLen(pts: List<Offset>): Float {
    var total = 0f
    for (k in 0 until pts.size - 1) total += (pts[k + 1] - pts[k]).getDistance()
    return total
}

/** Cápsula con ancho distinto en cada extremo (el torso en V). */
private fun DrawScope.capsuleTaper(p0: Offset, p1: Offset, w0: Float, w1: Float, c: Color) {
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

/** Equipo SÓLIDO: contorno + relleno (los discos y bancos van macizos). */
private fun DrawScope.drawGearSolid(els: List<El>, fill: Color, edge: Color, w: Float) {
    for (pass in 0..1) {
        val c = if (pass == 0) edge else fill
        val ww = if (pass == 0) w + 1.6f else w
        val e = (ww - w) / 2f
        els.forEach { el ->
            when (el) {
                is Ln -> drawLine(c, Offset(el.x1, el.y1), Offset(el.x2, el.y2), strokeWidth = ww, cap = StrokeCap.Round)
                is Ci -> drawCircle(c, el.r + e, Offset(el.cx, el.cy))
                is Pl -> {
                    val pts = elPoints(el)
                    for (s in 0 until pts.size - 1)
                        drawLine(c, pts[s], pts[s + 1], strokeWidth = ww, cap = StrokeCap.Round)
                }
                is Pa -> drawPath(pathFor(el.d), c, style = Stroke(ww, cap = StrokeCap.Round, join = StrokeJoin.Round))
                is Rc -> drawRoundRect(
                    c, Offset(el.x - e, el.y - e), Size(el.w + 2 * e, el.h + 2 * e),
                    CornerRadius(el.rx + e, el.rx + e)
                )
            }
        }
    }
}

/*
 * ============================ MOTOR DE RIG ============================
 * De los datos viejos (poses a palitos) solo se toman los ANCLAJES: la
 * columna, la cabeza, las manos y los pies (que es donde vive el equipo).
 * Sobre ellos se reconstruye un esqueleto con proporciones humanas fijas
 * (IK de 2 huesos por miembro) y se dibuja con cápsulas suaves. El plan
 * (estructura de cadenas) se calcula UNA vez por animación; por frame
 * solo se resuelven posiciones.
 */

/** Una cadena de elementos (miembro): segmentos + propiedades fijas. */
private class ChainInfo(
    val segs: List<Pair<Int, Boolean>>,  // (índice del elemento, invertido)
    val mv: Int,          // vértice del codo/rodilla real en el dato (-1 si no hay)
    val straight: Boolean, // el dato nunca lo dobla: se dibuja recto exacto
    val sepOn: Boolean,   // vista frontal: anclaje separado del eje
    val sgn: Float,       // lado de la separación (fijo para toda la animación)
    val foot: Boolean     // el último tramo es un pie (el efector es el tobillo)
)

private class RigPlan(
    val headIdx: Int,
    val torsoIdx: List<Int>,
    val armChains: List<ChainInfo>,
    val legChains: List<ChainInfo>,
    val xIdx: List<Int>,
    val sk: Float
)

private class RigLimb(val anchor: Offset, val elbow: Offset, val eff: Offset, val toe: Offset?)

private class Rig(
    val axis: List<Offset>,
    val neck: Offset,
    val hip: Offset,
    val head: Offset,
    val headR: Float,
    val sk: Float,
    val arms: List<RigLimb>,
    val legs: List<RigLimb>,
    val xs: List<El>
)

/** Concatena los elementos del torso y orienta el eje del cuello a la cadera. */
private fun torsoAxis(torsoIdx: List<Int>, frame: List<El>, headPos: Offset): List<Offset> {
    val segs = torsoIdx.map { elPoints(frame[it]) }.filter { it.size >= 2 }
    if (segs.isEmpty()) return emptyList()
    var axis = segs[0].toMutableList()
    for (k in 1 until segs.size) {
        val spts = segs[k]
        val fwd = spts
        val rev = spts.reversed()
        when {
            (axis.last() - fwd.first()).getDistance() < 2f -> axis.addAll(fwd.drop(1))
            (axis.first() - fwd.last()).getDistance() < 2f -> axis = (fwd.dropLast(1) + axis).toMutableList()
            (axis.last() - rev.first()).getDistance() < 2f -> axis.addAll(rev.drop(1))
            (axis.first() - rev.last()).getDistance() < 2f -> axis = (rev.dropLast(1) + axis).toMutableList()
            else -> axis.addAll(spts)
        }
    }
    if ((axis.last() - headPos).getDistance() < (axis.first() - headPos).getDistance())
        axis.reverse()
    return axis
}

/** Puntos de una cadena [(idx, flip)] sobre un frame cualquiera. */
private fun chainPtsOf(segs: List<Pair<Int, Boolean>>, frame: List<El>): List<Offset> {
    val pts = ArrayList<Offset>()
    segs.forEach { (idx, flip) ->
        var p = elPoints(frame[idx])
        if (flip) p = p.reversed()
        if (pts.isEmpty()) pts.addAll(p)
        else if ((pts.last() - p.first()).getDistance() < 1.6f) pts.addAll(p.drop(1))
        else pts.addAll(p)
    }
    return pts
}

/** Agrupa elementos de una parte (A o L) en cadenas conectadas, pose A. */
private fun chainsIdx(elsIdx: List<Int>, frame: List<El>, axis: List<Offset>): List<List<Pair<Int, Boolean>>> {
    val segs = elsIdx.mapNotNull { i ->
        val pts = elPoints(frame[i])
        if (pts.size >= 2) i to pts else null
    }
    val used = BooleanArray(segs.size)
    val chains = ArrayList<List<Pair<Int, Boolean>>>()
    fun nearAxis(p: Offset) = axis.isNotEmpty() && polyDistS(p, axis).first < 2.2f
    for (i in segs.indices) {
        if (used[i]) continue
        used[i] = true
        val chain = ArrayList<Pair<Int, Boolean>>()
        chain.add(segs[i].first to false)
        var headP = segs[i].second.first()
        var tailP = segs[i].second.last()
        var grew = true
        while (grew) {
            grew = false
            for (j in segs.indices) {
                if (used[j]) continue
                var done = false
                for (flip in listOf(false, true)) {
                    val pts = if (flip) segs[j].second.reversed() else segs[j].second
                    if ((tailP - pts.first()).getDistance() < 1.6f &&
                        !(nearAxis(tailP) && nearAxis(pts.first()))
                    ) {
                        chain.add(segs[j].first to flip)
                        tailP = pts.last()
                        used[j] = true
                        grew = true
                        done = true
                        break
                    }
                    if ((headP - pts.last()).getDistance() < 1.6f &&
                        !(nearAxis(headP) && nearAxis(pts.last()))
                    ) {
                        chain.add(0, segs[j].first to flip)
                        headP = pts.first()
                        used[j] = true
                        grew = true
                        done = true
                        break
                    }
                }
                if (done) break
            }
        }
        // el anclaje (extremo más cercano al eje) va primero
        if (axis.isNotEmpty() && polyDistS(tailP, axis).first < polyDistS(headP, axis).first) {
            val flipped = chain.reversed().map { it.first to !it.second }
            chains.add(flipped)
        } else chains.add(chain)
    }
    return chains
}

private val rigPlanCache = HashMap<AnimPicto, RigPlan?>()

private fun rigPlanFor(pic: AnimPicto): RigPlan? = rigPlanCache.getOrPut(pic) { buildRigPlan(pic) }

private fun buildRigPlan(pic: AnimPicto): RigPlan? {
    val a = pic.a
    val bp = pic.bp
    if (bp.length != a.size) return null
    val bodyIdx = a.indices.filter { it !in pic.eq }
    val hIdx = bodyIdx.filter { bp[it] == 'H' }
    val tIdx = bodyIdx.filter { bp[it] == 'T' }
    val aIdx = bodyIdx.filter { bp[it] == 'A' }
    val lIdx = bodyIdx.filter { bp[it] == 'L' }
    val xIdx = bodyIdx.filter { bp[it] == 'X' }
    if (hIdx.isEmpty() || tIdx.isEmpty()) return null
    val head = elPoints(a[hIdx[0]]).firstOrNull() ?: return null
    val axis = torsoAxis(tIdx, a, head)
    if (axis.size < 2) return null
    val b = pic.b

    fun midVertex(pts: List<Offset>): Int {
        if (pts.size < 3) return -1
        val half = chainLen(pts) / 2f
        var best = -1
        var bd = Float.MAX_VALUE
        var acc = 0f
        for (i in 1 until pts.size - 1) {
            acc += (pts[i] - pts[i - 1]).getDistance()
            if (kotlin.math.abs(acc - half) < bd) {
                bd = kotlin.math.abs(acc - half)
                best = i
            }
        }
        return best
    }

    fun chainInfo(segsList: List<List<Pair<Int, Boolean>>>, part: Char): List<ChainInfo> {
        val anchorsA = segsList.map { chainPtsOf(it, a).first() }
        val u = axis.last() - axis.first()
        val ul = u.getDistance().coerceAtLeast(1e-6f)
        val n = Offset(-u.y / ul, u.x / ul)
        return segsList.mapIndexed { ci, c ->
            val pa = chainPtsOf(c, a)
            val pb = chainPtsOf(c, b)
            val foot = part == 'L' && pa.size >= 3 &&
                (pa[pa.size - 1] - pa[pa.size - 2]).getDistance() < 5.6f && chainLen(pa) > 12f
            val paCore = if (foot) pa.dropLast(1) else pa
            val pbCore = if (foot) pb.dropLast(1) else pb
            val mv = midVertex(paCore)
            var straight = true
            for (pts in listOf(paCore, pbCore)) {
                if (pts.size >= 3) {
                    for (i in 1 until pts.size - 1) {
                        if (polyDistS(pts[i], listOf(pts.first(), pts.last())).first > 0.9f)
                            straight = false
                    }
                }
            }
            var omin = Float.MAX_VALUE
            anchorsA.forEachIndexed { j, o -> if (j != ci) omin = minOf(omin, (pa[0] - o).getDistance()) }
            val sepOn = omin < 2.6f
            val base = pointAt(axis, polyDistS(pa[0], axis).second.coerceIn(0f, 1f))
            var side = 0f
            for (pts in listOf(paCore, pbCore)) {
                val probe = if (mv >= 0) pts[mv] else pts.last()
                side += (probe.x - base.x) * n.x + (probe.y - base.y) * n.y
                side += (pts.last().x - base.x) * n.x + (pts.last().y - base.y) * n.y
            }
            ChainInfo(c, mv, straight, sepOn, if (side >= 0f) 1f else -1f, foot)
        }
    }

    val armChains = chainInfo(chainsIdx(aIdx, a, axis), 'A')
    val legChains = chainInfo(chainsIdx(lIdx, a, axis), 'L')
    // escala del muñeco: el torso manda (los miembros viejos varían mucho)
    val ratios = ArrayList<Float>()
    repeat(3) { ratios.add(chainLen(axis) / RIG_TORSO) }
    armChains.forEach { ratios.add(chainLen(chainPtsOf(it.segs, a)) / (RIG_ARM_U + RIG_ARM_F)) }
    legChains.forEach { ratios.add(chainLen(chainPtsOf(it.segs, a)) / (RIG_LEG_U + RIG_LEG_F + 2f)) }
    ratios.sort()
    val sk = ratios[ratios.size / 2].coerceIn(0.62f, 1.30f)
    return RigPlan(hIdx[0], tIdx, armChains, legChains, xIdx, sk)
}

/** Resuelve el esqueleto sobre un frame interpolado (posiciones finales). */
private fun solveRig(plan: RigPlan, frame: List<El>): Rig? {
    val sk = plan.sk
    val headOld = elPoints(frame[plan.headIdx]).firstOrNull() ?: return null
    val axis = torsoAxis(plan.torsoIdx, frame, headOld)
    if (axis.size < 2) return null
    val neck = axis.first()
    val hip = axis.last()
    // cabeza "chibi": escala menos que el cuerpo (más legible y amigable)
    val headR = RIG_HEADR * (0.55f * sk + 0.45f)
    val dOld = (headOld - neck).getDistance().coerceAtLeast(1e-4f)
    val std = RIG_NECK * sk + headR
    val dNew = dOld.coerceIn(std * 0.85f, std * 1.25f)
    val head = Offset(
        neck.x + (headOld.x - neck.x) / dOld * dNew,
        neck.y + (headOld.y - neck.y) / dOld * dNew
    )

    fun limb(info: ChainInfo, luStd: Float, lfStd: Float, sMin: Float, sMax: Float, sep: Float): RigLimb {
        var chain = chainPtsOf(info.segs, frame)
        var toe: Offset? = null
        if (info.foot && chain.size >= 3) {
            val t = chain.last() - chain[chain.size - 2]
            val tl = t.getDistance().coerceAtLeast(1e-6f)
            toe = Offset(t.x / tl, t.y / tl)
            chain = chain.dropLast(1)   // el efector del IK es el TOBILLO
        }
        var eff = chain.last()
        val hint = if (info.mv in 1 until chain.size - 1) chain[info.mv] else pointAt(chain, 0.5f)
        var s = polyDistS(chain[0], axis).second.coerceIn(sMin, sMax)
        if (info.sepOn && sMin < 0.5f) s = maxOf(s, 0.06f)
        val base = pointAt(axis, s)
        var anchor = base
        var outN: Offset? = null
        if (info.sepOn) {
            val u = axis.last() - axis.first()
            val ul = u.getDistance().coerceAtLeast(1e-6f)
            val n = Offset(-u.y / ul, u.x / ul)
            anchor = Offset(base.x + n.x * sep * sk * info.sgn, base.y + n.y * sep * sk * info.sgn)
            outN = Offset(n.x * info.sgn, n.y * info.sgn)
        }
        var lu = luStd * sk
        var lf = lfStd * sk
        var d = (eff - anchor).getDistance()
        if (d < 1e-4f) {
            eff = Offset(anchor.x + 0.1f, anchor.y)
            d = 0.1f
        }
        if (info.straight || d > lu + lf) {
            // recto exacto, o la mano/pie viejos mandan (el hueso estira)
            val f = d / (lu + lf)
            lu *= f
            lf *= f
        }
        val aa = (lu * lu - lf * lf + d * d) / (2f * d)
        val h2 = lu * lu - aa * aa
        val h = if (h2 > 0f) kotlin.math.sqrt(h2) else 0f
        val ux = (eff.x - anchor.x) / d
        val uy = (eff.y - anchor.y) / d
        val bx = anchor.x + ux * aa
        val by = anchor.y + uy * aa
        val e1 = Offset(bx - uy * h, by + ux * h)
        val e2 = Offset(bx + uy * h, by - ux * h)
        val elbow = if (outN != null && polyDistS(hint, axis).first < 1.6f) {
            // pista pegada al eje (brazos rectos frontales): codo hacia FUERA
            val s1 = (e1.x - bx) * outN.x + (e1.y - by) * outN.y
            if (s1 >= 0f) e1 else e2
        } else {
            if ((e1 - hint).getDistance() <= (e2 - hint).getDistance()) e1 else e2
        }
        return RigLimb(anchor, elbow, eff, toe)
    }

    val arms = plan.armChains.map { limb(it, RIG_ARM_U, RIG_ARM_F, 0f, 0.14f, RIG_SH_SEP) }
    val legs = plan.legChains.map { limb(it, RIG_LEG_U, RIG_LEG_F, 0.90f, 1f, RIG_HIP_SEP) }
    return Rig(axis, neck, hip, head, headR, sk, arms, legs, plan.xIdx.map { frame[it] })
}

/** Forma del cuerpo: cápsula con taper o círculo (p1 = p0, w0 = radio). */
private class RigShape(
    val cap: Boolean,
    val p0: Offset,
    val p1: Offset,
    val w0: Float,
    val w1: Float,
    val muscle: Boolean
)

private fun capShape(p0: Offset, p1: Offset, w0: Float, w1: Float, muscle: Boolean) =
    RigShape(true, p0, p1, w0, w1, muscle)

private fun cirShape(c: Offset, r: Float, muscle: Boolean) =
    RigShape(false, c, c, r, r, muscle)

/** Formas del cuerpo y de los shorts para un rig resuelto. */
private fun rigShapes(rig: Rig, group: String): Pair<List<RigShape>, List<RigShape>> {
    val sk = rig.sk
    val axis = rig.axis
    val shapes = ArrayList<RigShape>()
    // franja del músculo de torso (s a lo largo de la columna)
    val tgtz = when (group) {
        "Pecho" -> 0.02f to 0.40f
        "Espalda" -> 0.02f to 0.66f
        "Core" -> 0.30f to 0.82f
        "Glúteos" -> 0.80f to 1.0f
        else -> null
    }
    // torso: cápsulas con taper hombros -> cadera
    val wS = 8.8f * sk
    val wH = 6.2f * sk
    val total = chainLen(axis).coerceAtLeast(1e-6f)
    var acc = 0f
    val torCaps = ArrayList<FloatArray>()   // [i, s0, s1, w0, w1]
    for (i in 0 until axis.size - 1) {
        val len = (axis[i + 1] - axis[i]).getDistance()
        val s0 = acc / total
        val s1 = (acc + len) / total
        val w0 = wS + (wH - wS) * s0
        val w1 = wS + (wH - wS) * s1
        shapes.add(capShape(axis[i], axis[i + 1], w0, w1, false))
        torCaps.add(floatArrayOf(i.toFloat(), s0, s1, w0, w1))
        acc += len
    }
    // cuello
    shapes.add(capShape(rig.neck, rig.head, 2.4f * sk, 2.4f * sk, false))
    // brazos
    val armMus = group == "Bíceps" || group == "Tríceps"
    val deltMus = group == "Hombros"
    val deltR = (if (deltMus) 2.8f else 2.4f) * sk
    rig.arms.forEach { l ->
        shapes.add(cirShape(l.anchor, deltR, deltMus))
        shapes.add(capShape(l.anchor, l.elbow, 3.1f * sk, 2.6f * sk, armMus))
        shapes.add(capShape(l.elbow, l.eff, 2.6f * sk, 2.0f * sk, false))
        shapes.add(cirShape(l.eff, 1.6f * sk, false))
    }
    // piernas
    val legMus = group == "Piernas"
    rig.legs.forEach { l ->
        shapes.add(capShape(l.anchor, l.elbow, 4.4f * sk, 3.5f * sk, legMus))
        shapes.add(capShape(l.elbow, l.eff, 3.4f * sk, 2.2f * sk, legMus))
        var toe = l.toe
        if (toe == null) {
            // sin dato: el pie apunta perpendicular a la pantorrilla, hacia abajo
            val d = l.eff - l.elbow
            val dl = d.getDistance().coerceAtLeast(1e-6f)
            val dx = d.x / dl
            val dy = d.y / dl
            toe = if (dx > 0.2f) Offset(-dy, dx)
            else if (dx < -0.2f) Offset(dy, -dx)
            else Offset(1f, 0f)
        }
        val tip = Offset(l.eff.x + toe.x * RIG_FOOT * sk, l.eff.y + toe.y * RIG_FOOT * sk)
        shapes.add(capShape(l.eff, tip, 2.1f * sk, 2.1f * sk, false))
    }
    // franja de torso encendida (Pecho/Espalda/Core/Glúteos)
    if (tgtz != null) {
        val (lo, hi) = tgtz
        torCaps.forEach { tc ->
            val i = tc[0].toInt()
            val s0 = tc[1]
            val s1 = tc[2]
            val aF = maxOf(lo, s0)
            val bF = minOf(hi, s1)
            if (bF > aF + 0.01f && s1 > s0 + 1e-5f) {
                val fa = (aF - s0) / (s1 - s0)
                val fb = (bF - s0) / (s1 - s0)
                val p0 = axis[i]
                val p1 = axis[i + 1]
                val pa = Offset(p0.x + (p1.x - p0.x) * fa, p0.y + (p1.y - p0.y) * fa)
                val pb = Offset(p0.x + (p1.x - p0.x) * fb, p0.y + (p1.y - p0.y) * fb)
                val wa = tc[3] + (tc[4] - tc[3]) * fa
                val wb = tc[3] + (tc[4] - tc[3]) * fb
                shapes.add(capShape(pa, pb, wa, wb, true))
            }
        }
        if (group == "Glúteos") {
            rig.legs.forEach { l ->
                val mid = Offset(
                    l.anchor.x + (l.elbow.x - l.anchor.x) * 0.30f,
                    l.anchor.y + (l.elbow.y - l.anchor.y) * 0.30f
                )
                shapes.add(capShape(l.anchor, mid, 4.4f * sk, 4.0f * sk, true))
            }
        }
    }
    // extras sin clasificar
    rig.xs.forEach { e ->
        val pts = elPoints(e)
        for (i in 0 until pts.size - 1)
            shapes.add(capShape(pts[i], pts[i + 1], 2.4f * sk, 2.4f * sk, false))
    }
    // shorts (prenda: cadera + arranque de cada muslo)
    val shorts = ArrayList<RigShape>()
    if (rig.legs.isNotEmpty()) {
        shorts.add(capShape(pointAt(axis, 0.88f), rig.hip, 6.4f * sk, 6.6f * sk, false))
        rig.legs.forEach { l ->
            val mid = Offset(
                l.anchor.x + (l.elbow.x - l.anchor.x) * 0.38f,
                l.anchor.y + (l.elbow.y - l.anchor.y) * 0.38f
            )
            shorts.add(capShape(l.anchor, mid, 5.0f * sk, 4.7f * sk, false))
        }
    }
    return shapes to shorts
}

private fun DrawScope.drawShape(s: RigShape, color: Color, grow: Float = 0f, shrink: Float = 1f) {
    if (s.cap) capsuleTaper(s.p0, s.p1, s.w0 * shrink + grow, s.w1 * shrink + grow, color)
    else drawCircle(color, s.w0 * shrink + grow / 2f, s.p0)
}

/** Dibuja el muñeco por capas: halo, contorno, relleno, shorts, músculo, cabeza. */
private fun DrawScope.drawRig(rig: Rig, group: String, ghost: Boolean = false) {
    val (shapes, shorts) = rigShapes(rig, group)

    if (ghost) {
        // postura final en fantasma (una sola capa translúcida uniforme)
        drawContext.canvas.withSaveLayer(
            Rect(-12f, -12f, 76f, 76f),
            Paint().apply { alpha = 0.15f }
        ) {
            shapes.forEach { drawShape(it, BodyFill) }
            drawCircle(BodyFill, rig.headR, rig.head)
        }
        return
    }

    val mus = shapes.filter { it.muscle }
    // 1) halo del músculo que trabaja (capa aparte: el solape no se suma)
    if (mus.isNotEmpty()) {
        drawContext.canvas.withSaveLayer(
            Rect(-12f, -12f, 76f, 76f),
            Paint().apply { alpha = 0.33f }
        ) {
            mus.forEach { drawShape(it, MuscleFill, grow = 2.6f) }
        }
    }
    val edgeG = 1.9f * maxOf(0.85f, rig.sk)
    // 2) contorno fino de la silueta completa (cuerpo + cabeza)
    shapes.forEach { drawShape(it, BodyEdge, grow = edgeG) }
    drawCircle(BodyEdge, rig.headR + edgeG / 2f, rig.head)
    // 3) relleno celeste
    shapes.forEach { drawShape(it, BodyFill) }
    // 4) shorts (ropa sobre el cuerpo, contorno fino propio)
    shorts.forEach { drawShape(it, ShortsEdge, grow = 1.1f) }
    shorts.forEach { drawShape(it, ShortsFill) }
    // 5) músculo objetivo: inserto naranja DENTRO de la silueta
    mus.forEach { drawShape(it, MuscleFill, shrink = 0.72f) }
    // 6) cabeza SIEMPRE encima
    drawCircle(BodyEdge, rig.headR + edgeG / 2f, rig.head)
    drawCircle(BodyFill, rig.headR, rig.head)
}

private fun DrawScope.drawAnimFrame(
    pic: AnimPicto,
    t: Float,
    group: String,
    detail: Boolean = false,
    gridColor: Color = Color.Unspecified
) {
    // Cuadrícula sutil de fondo (solo en la vista grande)
    if (detail && gridColor != Color.Unspecified) {
        var g = 8f
        while (g < 64f) {
            drawLine(gridColor, Offset(g, 0f), Offset(g, 64f), strokeWidth = 0.5f)
            drawLine(gridColor, Offset(0f, g), Offset(64f, g), strokeWidth = 0.5f)
            g += 8f
        }
    }
    // Equipo FIJO (banco, torre, suelo): sólido gris oscuro con contorno
    if (pic.bg.isNotEmpty()) drawGearSolid(pic.bg, GearFixFill, GearFixEdge, 2.4f)
    val frame = lerpEls(pic.a, pic.b, t)
    val gear = if (pic.eq.isEmpty()) emptyList() else frame.filterIndexed { i, _ -> i in pic.eq }
    val plan = rigPlanFor(pic)
    if (plan == null) {
        // sin humano (la pesa "generic" de personalizados): todo equipo sólido
        drawGearSolid(frame, GearMovFill, GearMovEdge, 2.6f)
        return
    }
    if (detail) {
        // Vista grande: la postura FINAL queda en fantasma para que se vea el
        // rango completo del movimiento. En los chips pequeños sería ruido.
        val gb = if (pic.eq.isEmpty()) emptyList<El>() else pic.b.filterIndexed { i, _ -> i in pic.eq }
        if (gb.isNotEmpty()) drawPicto(gb, GearMovFill.copy(alpha = 0.25f), 2.5f)
        solveRig(plan, pic.b)?.let { drawRig(it, group, ghost = true) }
    }
    val rig = solveRig(plan, frame)
    if (rig == null) {
        drawGearSolid(frame, GearMovFill, GearMovEdge, 2.6f)
        return
    }
    drawRig(rig, group)
    // La CARGA (barra, mancuernas, cuerda) va DELANTE del cuerpo, como en
    // las apps de referencia: sólida, gris medio, con contorno
    if (gear.isNotEmpty()) drawGearSolid(gear, GearMovFill, GearMovEdge, 2.6f)
    if (detail) {
        // Encima de todo: flecha verde de doble punta con el recorrido
        drawMotionArrow(pic, ArrowGreen, 1.9f)
    }
}

/**
 * Encuadre de la ZONA que trabaja: caja de las formas encendidas del rig
 * en ambas poses, con margen. Devuelve (escala, centro), o null si
 * acercarse no aporta (la zona ocupa casi todo el lienzo).
 */
private fun focusRigBox(pic: AnimPicto, group: String): Pair<Float, Offset>? {
    val plan = rigPlanFor(pic) ?: return null
    var x0 = Float.MAX_VALUE
    var y0 = Float.MAX_VALUE
    var x1 = -Float.MAX_VALUE
    var y1 = -Float.MAX_VALUE
    var found = false
    listOf(pic.a, pic.b).forEach { pose ->
        val rig = solveRig(plan, pose) ?: return@forEach
        val (shapes, _) = rigShapes(rig, group)
        shapes.forEach { s ->
            if (!s.muscle) return@forEach
            val w = maxOf(s.w0, s.w1) / (if (s.cap) 2f else 1f)
            listOf(s.p0, s.p1).forEach { p ->
                x0 = minOf(x0, p.x - w); y0 = minOf(y0, p.y - w)
                x1 = maxOf(x1, p.x + w); y1 = maxOf(y1, p.y + w)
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

/**
 * Figura GRANDE animada que demuestra el movimiento del ejercicio: va y
 * vuelve entre la pose inicial y la final (una "repetición" continua) con
 * la silueta en trazo grueso, el músculo que trabaja encendido, el equipo
 * tenue detrás, la postura final en fantasma y la flecha del recorrido.
 * Con `focus = true` la cámara se acerca suavemente a la zona que trabaja.
 */
@Composable
fun AnimatedExercisePicto(
    exercise: String,
    size: Dp,
    modifier: Modifier = Modifier,
    focus: Boolean = false
) {
    val fig = remember(exercise) { forjaFigFor(exercise) }
    val pic = ANIM.getValue(animKeyFor(exercise))
    val scene = remember(exercise) { if (fig == null) hevySceneFor(exercise) else null }
    val group = ExerciseCatalog.groupOf(exercise)
    val color = ExerciseCatalog.groupColor(group)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fb = remember(exercise) {
        when {
            fig != null -> forjaFocusBox(fig)
            scene != null -> hevyFocusBox(scene)
            else -> focusRigBox(pic, group)
        }
    }
    val t by rememberRepPhase()

    // Acercamiento manual (mismo espíritu que rememberRepPhase: se mueve
    // aunque el sistema tenga las animaciones desactivadas)
    var zt by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(focus, fb) {
        if (fb == null) return@LaunchedEffect
        val goal = if (focus) 1f else 0f
        var last = 0L
        while (zt != goal) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0.016f else ((now - last) / 1e9f).coerceAtMost(0.05f)
                last = now
                val step = dt * 3.6f
                zt = if (goal > zt) (zt + step).coerceAtMost(1f) else (zt - step).coerceAtLeast(0f)
            }
        }
    }

    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size * 0.82f)) {
            val s = this.size.minDimension / 64f
            withTransform({ scale(s, s, Offset.Zero) }) {
                if (fb != null && zt > 0f) {
                    val e = zt * zt * (3f - 2f * zt)
                    val zs = 1f + (fb.first - 1f) * e
                    val cx = 32f + (fb.second.x - 32f) * e
                    val cy = 32f + (fb.second.y - 32f) * e
                    withTransform({
                        translate(32f - cx * zs, 32f - cy * zs)
                        scale(zs, zs, Offset.Zero)
                    }) {
                        if (fig != null) drawForjaFrame(fig, t, dark, detail = true, gridColor = gridColor)
                        else if (scene != null) drawHevyFrame(scene, t, group, detail = true, gridColor = gridColor)
                        else drawAnimFrame(pic, t, group, detail = true, gridColor = gridColor)
                    }
                } else {
                    if (fig != null) drawForjaFrame(fig, t, dark, detail = true, gridColor = gridColor)
                    else if (scene != null) drawHevyFrame(scene, t, group, detail = true, gridColor = gridColor)
                    else drawAnimFrame(pic, t, group, detail = true, gridColor = gridColor)
                }
            }
        }
    }
}

/**
 * Mini dibujo del ejercicio dentro de un chip del color del grupo muscular.
 * Por defecto es estático (chips de listas); con `animated = true` reproduce
 * el movimiento usando el reloj compartido (p. ej. el selector de ejercicio,
 * para confirmar de un vistazo qué ejercicio se va a hacer).
 * Al TOCAR el chip se abre la animación en grande (diálogo de zoom) con el
 * NOMBRE del ejercicio, su grupo muscular y un botón de lupa que acerca la
 * cámara a la zona que trabaja.
 */
@Composable
fun ExercisePicto(
    exercise: String,
    size: Dp,
    modifier: Modifier = Modifier,
    animated: Boolean = false
) {
    val group = ExerciseCatalog.groupOf(exercise)
    val color = ExerciseCatalog.groupColor(group)
    var zoomed by remember { mutableStateOf(false) }

    if (zoomed) {
        val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
            ?: java.util.Locale.getDefault()
        Dialog(onDismissRequest = { zoomed = false }) {
            Surface(shape = RoundedCornerShape(28.dp), tonalElevation = 6.dp) {
                androidx.compose.foundation.layout.Column(
                    Modifier.clickable { zoomed = false }.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    androidx.compose.material3.Text(
                        ExerciseCatalog.nameOf(exercise, locale),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    androidx.compose.material3.Text(
                        ExerciseCatalog.groupLabel(group, locale),
                        style = MaterialTheme.typography.labelMedium,
                        color = color
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
                    // Figura grande ESTÁTICA: sirve para reconocer el ejercicio,
                    // ya no para demostrar cómo se hace.
                    val zImg = rememberExerciseImage(exercise)
                    Box(
                        Modifier
                            .size(256.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (zImg != null) Color.White else color.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (zImg != null) {
                            androidx.compose.foundation.Image(
                                bitmap = zImg,
                                contentDescription = null,
                                modifier = Modifier.size(256.dp * 0.88f),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        } else Canvas(Modifier.size(256.dp * 0.82f)) {
                            val s = this.size.minDimension / 64f
                            withTransform({ scale(s, s, Offset.Zero) }) {
                                val key = if (exercise.startsWith("c:")) {
                                    "generic"
                                } else EX_PICTO[exercise] ?: "generic"
                                drawPicto(PICTOS.getValue(key), color)
                            }
                        }
                    }
                }
            }
        }
    }

    // v3.3: ilustración everkinetic sobre tarjeta blanca con borde del color
    // del grupo; si el ejercicio no tiene, el pictograma simple de siempre.
    val img = rememberExerciseImage(exercise)
    if (img != null) {
        Box(
            modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.5.dp, color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .clickable { zoomed = true },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Image(
                bitmap = img,
                contentDescription = null,
                modifier = Modifier.size(size * 0.86f),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
        return
    }
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.13f))
            .clickable { zoomed = true },
        contentAlignment = Alignment.Center
    ) {
        val key = if (exercise.startsWith("c:")) "generic" else EX_PICTO[exercise] ?: "generic"
        val els = PICTOS.getValue(key)
        Canvas(Modifier.size(size * 0.8f)) {
            val s = this.size.minDimension / 64f
            withTransform({ scale(s, s, Offset.Zero) }) {
                drawPicto(els, color)
            }
        }
    }
}
