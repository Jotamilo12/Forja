package com.jotam.mispasos.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AveragesTest {
    private fun day(s: String) = LocalDate.parse(s).toEpochDay()
    private val today = LocalDate.parse("2026-12-22") // martes

    @Test fun inicioDelPeriodo() {
        assertEquals(LocalDate.parse("2026-12-21"), periodStart(Prefs.PERIOD_WEEKLY, today))
        assertEquals(LocalDate.parse("2026-12-01"), periodStart(Prefs.PERIOD_MONTHLY, today))
        assertEquals(LocalDate.parse("2026-01-01"), periodStart(Prefs.PERIOD_YEARLY, today))
        assertEquals(today, periodStart(Prefs.PERIOD_DAILY, today))
    }

    private fun counted(from: String, to: String, first: String?) =
        countedDays(day(from), day(to), today.toEpochDay(), first?.let(::day))

    @Test fun noCuentaDiasAntesDelPrimerDato() {
        assertEquals(175L, counted("2026-01-01", "2026-12-31", "2026-07-01"))
        assertEquals(356L, counted("2026-01-01", "2026-12-31", "2025-03-01"))
        assertEquals(356L, counted("2026-01-01", "2026-12-31", null))
    }

    @Test fun periodosPasadosYBordes() {
        assertEquals(7L, counted("2026-12-07", "2026-12-13", "2026-07-01"))
        assertEquals(3L, counted("2026-12-07", "2026-12-13", "2026-12-11"))
        assertEquals(1L, counted("2026-12-07", "2026-12-13", "2026-12-20")) // antes de todo dato
        assertEquals(1L, counted("2026-12-22", "2026-12-22", "2026-12-22"))
    }

    @Test fun mesesContados() {
        assertEquals(6L, countedMonths(2026, today, day("2026-07-15")))
        assertEquals(12L, countedMonths(2026, today, day("2024-07-15")))
        assertEquals(12L, countedMonths(2025, today, null))
        assertEquals(6L, countedMonths(2025, today, day("2025-07-15")))
        assertEquals(1L, countedMonths(2024, today, day("2025-07-15")))
    }

    @Test fun porcentajeSinRedondearHaciaArriba() {
        assertEquals(99, goalPercent(7_999, 8_000))
        assertEquals(100, goalPercent(8_000, 8_000))
        assertEquals(150, goalPercent(12_000, 8_000))
        assertEquals(0, goalPercent(0, 0))
    }
}
