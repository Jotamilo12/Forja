package com.jotam.mispasos.service

import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.SleepNight
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Detección automática del sueño a partir de los eventos de pantalla del
 * teléfono, sin usar ningún permiso especial:
 *
 *  - El último apagado de pantalla de la noche marca la hora de acostarse.
 *  - El primer encendido o desbloqueo de la mañana marca la hora de despertar
 *    (basta con encender la pantalla para mirar la hora).
 *
 * Se alimenta de ACTION_SCREEN_ON / ACTION_SCREEN_OFF / ACTION_USER_PRESENT,
 * que el servicio en primer plano escucha mientras la app rastrea pasos.
 */
object SleepTracker {

    private const val MIN_SLEEP_MIN = 180        // 3 h: sueño mínimo plausible
    private const val MAX_SLEEP_MIN = 14 * 60    // 14 h: máximo plausible

    // Ventana en que un apagado cuenta como "acostarse" (19:00–02:59).
    private fun isNightHour(hour: Int): Boolean = hour >= 19 || hour < 3

    // Ventana en que un encendido cuenta como "despertar" (04:00–11:59).
    private fun isMorningHour(hour: Int): Boolean = hour in 4..11

    /**
     * Registra un evento de pantalla y, si se completa una noche de sueño,
     * actualiza las horas de acostarse/despertar del perfil.
     *
     * @param screenOn true para encendido/desbloqueo, false para apagado.
     * @return la noche detectada, para que quien llama la guarde en el
     *         historial; null si este evento no cerró ninguna noche.
     */
    fun onScreenEvent(
        prefs: Prefs,
        screenOn: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): SleepNight? {
        if (!prefs.sleepAutoDetect) return null

        val zone = ZoneId.systemDefault()
        val nowDt = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMs), zone)
        val hour = nowDt.hour

        if (!screenOn) {
            // Pantalla apagada: posible momento de acostarse (solo de noche).
            if (isNightHour(hour)) prefs.sleepBedCandidateMs = nowMs
            prefs.sleepLastScreenMs = nowMs
            return null
        }

        // Pantalla encendida o desbloqueo: posible despertar.
        val prev = prefs.sleepLastScreenMs
        val bedMs = prefs.sleepBedCandidateMs
        prefs.sleepLastScreenMs = nowMs
        if (prev < 0 || bedMs < 0) return null

        val gapMin = ((nowMs - prev) / 60_000L).toInt()
        val wakeDay = nowDt.toLocalDate().toEpochDay()
        if (gapMin < MIN_SLEEP_MIN || gapMin > MAX_SLEEP_MIN) return null
        if (!isMorningHour(hour)) return null
        if (wakeDay == prefs.sleepWakeDay) return null   // ya se detectó hoy

        val bedDt = LocalDateTime.ofInstant(Instant.ofEpochMilli(bedMs), zone)
        val bedTod = bedDt.hour * 60 + bedDt.minute
        val wakeTod = nowDt.hour * 60 + nowDt.minute
        val durMin = ((wakeTod - bedTod) + 1440) % 1440
        if (durMin < MIN_SLEEP_MIN || durMin > MAX_SLEEP_MIN) return null

        prefs.bedMinutes = bedTod
        prefs.wakeMinutes = wakeTod
        prefs.sleepWakeDay = wakeDay
        prefs.sleepBedWakeAuto = true
        prefs.sleepBedCandidateMs = -1L             // consumido
        return SleepNight(
            day = wakeDay,
            bedMin = bedTod,
            wakeMin = wakeTod,
            durMin = durMin,
            auto = true
        )
    }
}
