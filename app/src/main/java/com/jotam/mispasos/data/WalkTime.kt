package com.jotam.mispasos.data

import java.time.LocalDate
import java.time.LocalDateTime

/** Minutos que ocupa una caminata a la cadencia media, como mucho un día. */
fun walkMinutes(steps: Long): Int =
    ((steps + Prefs.CADENCE_STEPS_PER_MIN - 1) / Prefs.CADENCE_STEPS_PER_MIN)
        .coerceIn(1L, 24L * 60).toInt()

/** Día (epochDay) y minuto en que empieza una caminata. */
data class WalkStart(val day: Long, val startMin: Int)

/**
 * Inicio de la caminata que se está anotando. Lo que el usuario no ha elegido
 * ([chosenDay] o [chosenMin] nulos) se propone suponiendo que acaba de volver:
 * ahora menos lo que duró. Pasada la medianoche eso puede ser el día anterior.
 */
fun walkStart(now: LocalDateTime, minutes: Int, chosenDay: Long?, chosenMin: Int?): WalkStart {
    val today = now.toLocalDate().toEpochDay()
    if (chosenMin != null) return WalkStart(chosenDay ?: today, chosenMin)
    val back = now.minusMinutes(minutes.toLong())
    val backDay = back.toLocalDate().toEpochDay()
    val backMin = back.hour * 60 + back.minute
    return when {
        chosenDay == null -> WalkStart(backDay, backMin)
        // No cabe en lo que va de hoy: se avisa en pantalla, no se cambia el día
        chosenDay == today && backDay < today -> WalkStart(chosenDay, 0)
        else -> WalkStart(chosenDay, backMin)
    }
}

/** true si la caminata terminaría después de [now]. */
fun walkEndsInFuture(start: WalkStart, minutes: Int, now: LocalDateTime): Boolean =
    LocalDate.ofEpochDay(start.day).atStartOfDay()
        .plusMinutes(start.startMin.toLong() + minutes)
        .isAfter(now)
