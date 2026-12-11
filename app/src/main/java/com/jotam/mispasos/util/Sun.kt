package com.jotam.mispasos.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Amanecer y atardecer locales con el algoritmo del Almanaque Náutico
 * (Ed Williams). Todo se calcula en el dispositivo; no necesita internet.
 */
object Sun {

    /** Devuelve (amanecer, atardecer) en hora local, o null en latitudes polares. */
    fun sunriseSunset(
        lat: Double,
        lon: Double,
        date: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): Pair<LocalTime, LocalTime>? {
        val sunrise = calc(lat, lon, date, zone, rising = true) ?: return null
        val sunset = calc(lat, lon, date, zone, rising = false) ?: return null
        return sunrise to sunset
    }

    private fun calc(
        lat: Double,
        lon: Double,
        date: LocalDate,
        zone: ZoneId,
        rising: Boolean
    ): LocalTime? {
        val n = date.dayOfYear
        val lngHour = lon / 15.0
        val t = n + ((if (rising) 6.0 else 18.0) - lngHour) / 24.0

        // Anomalía media y longitud verdadera del Sol
        val m = 0.9856 * t - 3.289
        var l = m + 1.916 * sin(Math.toRadians(m)) + 0.020 * sin(Math.toRadians(2 * m)) + 282.634
        l = ((l % 360.0) + 360.0) % 360.0

        // Ascensión recta, llevada al mismo cuadrante que L
        var ra = Math.toDegrees(atan(0.91764 * tan(Math.toRadians(l))))
        ra = ((ra % 360.0) + 360.0) % 360.0
        ra += floor(l / 90.0) * 90.0 - floor(ra / 90.0) * 90.0
        ra /= 15.0

        // Declinación solar y ángulo horario
        val sinDec = 0.39782 * sin(Math.toRadians(l))
        val cosDec = cos(asin(sinDec))
        val zenith = 90.833 // amanecer/atardecer oficial
        val cosH = (cos(Math.toRadians(zenith)) - sinDec * sin(Math.toRadians(lat))) /
            (cosDec * cos(Math.toRadians(lat)))
        if (cosH > 1.0 || cosH < -1.0) return null

        var h = if (rising) 360.0 - Math.toDegrees(acos(cosH)) else Math.toDegrees(acos(cosH))
        h /= 15.0

        // Hora media local → UTC → hora de la zona del teléfono
        val meanT = h + ra - 0.06571 * t - 6.622
        var ut = meanT - lngHour
        ut = ((ut % 24.0) + 24.0) % 24.0

        val utcSeconds = (ut * 3600.0).toLong().coerceIn(0L, 86_399L)
        val utcTime = LocalTime.ofSecondOfDay(utcSeconds)
        val offsetSeconds = zone.rules
            .getOffset(date.atTime(utcTime).toInstant(ZoneOffset.UTC))
            .totalSeconds
        val localSeconds = (((utcSeconds + offsetSeconds) % 86_400L) + 86_400L) % 86_400L
        return LocalTime.ofSecondOfDay(localSeconds)
    }
}
