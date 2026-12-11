package com.jotam.mispasos.ui.gym

import java.util.Locale
import kotlin.math.roundToInt

/*
 * Equivalencias curiosas del volumen levantado: "hoy moviste ≈ 2,4
 * elefantes". La unidad se elige de forma determinista por entrenamiento
 * (seed), así cada sesión tiene su propia comparación y no cambia al
 * volver a mirarla.
 */

private data class VolUnit(
    val kg: Double,
    val es: String, val esPl: String,
    val en: String, val enPl: String,
    val emoji: String
)

private val UNITS = listOf(
    VolUnit(70.0, "persona promedio", "personas promedio", "average person", "average people", "🧍"),
    VolUnit(180.0, "cerdo bien alimentado", "cerdos bien alimentados", "well-fed pig", "well-fed pigs", "🐖"),
    VolUnit(400.0, "mula", "mulas", "mule", "mules", "🐴"),
    VolUnit(700.0, "vaca", "vacas", "cow", "cows", "🐄"),
    VolUnit(1_300.0, "auto", "autos", "car", "cars", "🚗"),
    VolUnit(2_500.0, "camioneta", "camionetas", "pickup truck", "pickup trucks", "🛻"),
    VolUnit(6_000.0, "elefante", "elefantes", "elephant", "elephants", "🐘"),
    VolUnit(12_000.0, "bus", "buses", "bus", "buses", "🚌"),
    VolUnit(30_000.0, "ballena jorobada", "ballenas jorobadas", "humpback whale", "humpback whales", "🐋"),
    VolUnit(41_000.0, "Boeing 737 vacío", "Boeing 737 vacíos", "empty Boeing 737", "empty Boeing 737s", "✈️"),
    VolUnit(80_000.0, "casa pequeña", "casas pequeñas", "small house", "small houses", "🏠"),
    VolUnit(150_000.0, "ballena azul", "ballenas azules", "blue whale", "blue whales", "🐳"),
    VolUnit(600_000.0, "edificio de 3 pisos", "edificios de 3 pisos", "3-story building", "3-story buildings", "🏢")
)

/** "≈ 2,4 elefantes 🐘", o null si el volumen es muy pequeño. */
fun volumeEquivalent(volumeKg: Double, seed: Long, locale: Locale): String? {
    if (volumeKg < UNITS.first().kg) return null
    // Unidades que caben al menos 1 vez; se prefieren cuentas legibles (≤ 40)
    val candidates = UNITS.filter { volumeKg / it.kg >= 1.0 }
    val nice = candidates.filter { volumeKg / it.kg <= 40.0 }.ifEmpty { listOf(candidates.last()) }
    val u = nice[(((seed % nice.size) + nice.size) % nice.size).toInt()]
    val count = volumeKg / u.kg
    val countTxt =
        if (count >= 10) count.roundToInt().toString()
        else String.format(locale, "%.1f", count)
    val single = count < 1.05
    val name = if (locale.language == "en") {
        if (single) u.en else u.enPl
    } else {
        if (single) u.es else u.esPl
    }
    return "≈ $countTxt $name ${u.emoji}"
}
