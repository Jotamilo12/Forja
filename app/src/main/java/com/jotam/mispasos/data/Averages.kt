package com.jotam.mispasos.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/* Cuentas de los promedios, compartidas por Inicio, Reportes y los widgets. */

/** Primer día del período de la meta que contiene a [today]. */
fun periodStart(period: Int, today: LocalDate): LocalDate = when (period) {
    Prefs.PERIOD_WEEKLY -> today.with(DayOfWeek.MONDAY)
    Prefs.PERIOD_MONTHLY -> today.withDayOfMonth(1)
    Prefs.PERIOD_YEARLY -> today.withDayOfYear(1)
    else -> today
}

/**
 * Días de [from]..[to] que cuentan para un promedio: ni los que aún no llegan ni
 * los anteriores al primer día con pasos ([firstDay]). Quien instaló la app en
 * julio no arrastra medio año de ceros. Nunca menos de 1.
 */
fun countedDays(from: Long, to: Long, today: Long, firstDay: Long?): Long =
    (minOf(to, today) - maxOf(from, firstDay ?: from) + 1).coerceAtLeast(1L)

/** Lo mismo, en meses, para el promedio mensual del reporte de un año. */
fun countedMonths(year: Int, today: LocalDate, firstDay: Long?): Long {
    val first = firstDay?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }
    val from = YearMonth.of(year, 1).let { if (first != null && first > it) first else it }
    val to = YearMonth.of(year, 12).let { minOf(it, YearMonth.from(today)) }
    return (ChronoUnit.MONTHS.between(from, to) + 1).coerceAtLeast(1L)
}

/** Porcentaje de la meta sin redondear hacia arriba: 100 % solo si se cumplió. */
fun goalPercent(value: Long, goal: Int): Int =
    (value * 100 / goal.coerceAtLeast(1)).coerceIn(0L, 99_999L).toInt()

/** Promedio diario de pasos del período en curso. */
suspend fun StepDao.goalAverage(period: Int, todayEpoch: Long): Long {
    val from = periodStart(period, LocalDate.ofEpochDay(todayEpoch)).toEpochDay()
    val sum = dailyTotals(from, todayEpoch).sumOf { it.steps }
    return sum / countedDays(from, todayEpoch, todayEpoch, firstDayWithSteps())
}
