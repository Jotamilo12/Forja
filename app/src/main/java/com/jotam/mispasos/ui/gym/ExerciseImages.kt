package com.jotam.mispasos.ui.gym

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/*
 * Ilustraciones de ejercicios (v3.3): dibujos de línea de la biblioteca libre
 * Everkinetic (https://everkinetic.com, licencia CC BY-SA 4.0; crédito en
 * Ajustes). Van empaquetadas en assets/exfig/<id>.webp con el id everkinetic
 * como nombre; EXFIG traduce el id estable de FORJA al fichero. Los ejercicios
 * sin entrada (y los personalizados "c:") caen al pictograma simple de siempre.
 */

/** id FORJA -> nombre de fichero everkinetic (sin extensión) en assets/exfig. */
private val EXFIG: Map<String, String> = mapOf(
    // Pecho
    "bench" to "0042", "incline" to "0043", "declinebench" to "0051", "dbpress" to "0055",
    "machinepress" to "0066", "cablefly" to "0057", "dips" to "0054", "pushup" to "0077",
    "smithbench" to "0078", "inclinedb" to "0080", "dbfly" to "0056", "crossover" to "0048",
    "lowcablefly" to "0060", "floorpress" to "0070", "pullover" to "0079",
    "weightedpushup" to "0077", "declinedb" to "0052",
    // Espalda
    "latpulldown" to "0095", "pullup" to "0087", "chinup" to "0090", "assistpullup" to "0087",
    "cablerow" to "0025", "machinerow" to "0025", "bbrow" to "0026", "pendlayrow" to "0026",
    "tbarrow" to "0029", "deadlift" to "0099", "backext" to "0103", "straightarm" to "0092",
    "invrow" to "0086", "closegrippulldown" to "0096", "goodmorning" to "0101",
    // Piernas
    "squat" to "0122", "frontsquat" to "0138", "smithsquat" to "0124", "hacksquat" to "0123",
    "legpress" to "0127", "lunge" to "0115", "legext" to "0142", "legcurl" to "0117",
    "seatedlegcurl" to "0119", "rdl" to "0118", "stiffdeadlift" to "0118",
    "gobletsquat" to "0130", "calf" to "0282", "seatedcalf" to "0279", "stepup" to "0137",
    "walkinglunge" to "0121", "presscalf" to "0273", "boxsquat" to "0133",
    "sissysquat" to "0158", "reverselunge" to "0129", "donkeycalf" to "0275",
    // Glúteos
    "glutebridge" to "0109", "kickback" to "0112", "abduction" to "0156",
    "adduction" to "0157", "sumosquat" to "0152",
    // Hombros
    "ohp" to "0004", "seateddb" to "0038", "lateral" to "0018", "lateralmachine" to "0018",
    "frontraise" to "0033", "platefrontraise" to "0033", "shrug" to "0030",
    "uprightrow" to "0014", "dbshrug" to "0005", "dbuprightrow" to "0016",
    "reversefly" to "0032",
    // Bíceps
    "bbcurl" to "0211", "ezcurl" to "0226", "dbcurl" to "0224", "hammer" to "0227",
    "preacher" to "0239", "cablecurl" to "0212", "inclinecurl" to "0228",
    "concentration" to "0220", "spidercurl" to "0245", "cablehammer" to "0216",
    "machinecurl" to "0253", "reversecurl" to "0257", "curl21s" to "0211",
    "dragcurl" to "0222", "zottman" to "0251",
    // Tríceps
    "pushdown" to "0205", "ropepushdown" to "0206", "skull" to "0183",
    "overheadtri" to "0178", "overheaddb" to "0198", "closegrip" to "0049",
    "benchdip" to "0162", "kickbacktri" to "0204", "machinedip" to "0171",
    "diamondpushup" to "0188", "onearmpushdown" to "0166", "jmpress" to "0175",
    "dbskull" to "0182", "tatepress" to "0203",
    // Core
    "sideplank" to "0113", "crunch" to "0291", "cablecrunch" to "0288",
    "legraise" to "0021", "abwheel" to "0285", "declinesitup" to "0292",
    "bicyclecrunch" to "0289", "reversecrunch" to "0287",
    // Casa: peso corporal (v3.9)
    "kneepushup" to "0077", "declinepushup" to "0075", "superman" to "0105",
    "bwsquat" to "0130", "bwlunge" to "0115", "standingkickback" to "0111",
    // Casa: banda elástica (v3.9)
    "bandchestpress" to "0044", "bandcrossover" to "0050", "bandrow" to "0094",
    "bandpullapart" to "0020", "bandcurl" to "0261", "bandsquat" to "0155",
    "bandcalf" to "0274"
)

/**
 * ¿Este ejercicio tiene ilustración? Desde v3.4 el selector y el wizard solo
 * ofrecen ejercicios con imagen (petición del usuario); los ids sin imagen
 * siguen en LIBRARY para que el historial/rutinas viejas conserven su nombre.
 */
fun hasExerciseImage(exercise: String): Boolean = EXFIG.containsKey(exercise)

/** Caché en memoria: ~108 webp de ~12 KB decodificados bajo demanda. */
private val exfigCache = HashMap<String, ImageBitmap?>()

private fun loadExfig(context: Context, asset: String): ImageBitmap? =
    exfigCache.getOrPut(asset) {
        runCatching {
            context.assets.open("exfig/$asset.webp").use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        }.getOrNull()
    }

/** La ilustración del ejercicio, o null si no hay (usar el pictograma). */
@Composable
fun rememberExerciseImage(exercise: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(exercise) {
        EXFIG[exercise]?.let { loadExfig(context.applicationContext, it) }
    }
}
