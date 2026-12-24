package com.jotam.mispasos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WalkTimeTest {
    private val night = LocalDateTime.parse("2026-12-22T23:20:40")
    private val day = LocalDate.parse("2026-12-22").toEpochDay()

    @Test fun duracion() {
        assertEquals(1, walkMinutes(1))
        assertEquals(1, walkMinutes(100))
        assertEquals(66, walkMinutes(6_579))
        assertEquals(1_440, walkMinutes(200_000))
    }

    @Test fun porDefectoTerminaAhora() {
        val start = walkStart(night, 66, null, null)
        assertEquals(WalkStart(day, 22 * 60 + 14), start)
        assertFalse(walkEndsInFuture(start, 66, night))
        // Ningún paso cae en el día siguiente
        assertTrue(walkSlices(start.day, start.startMin, 6_579).all { it.day == day })
    }

    @Test fun pasadaLaMedianocheEmpiezaAyer() {
        val now = LocalDateTime.parse("2026-12-22T00:20:00")
        val start = walkStart(now, 66, null, null)
        assertEquals(WalkStart(day - 1, 23 * 60 + 14), start)
        assertFalse(walkEndsInFuture(start, 66, now))
    }

    @Test fun hoyElegidoPeroNoCabeSeRechaza() {
        val now = LocalDateTime.parse("2026-12-22T00:20:00")
        val start = walkStart(now, 66, day, null)
        assertEquals(WalkStart(day, 0), start)
        assertTrue(walkEndsInFuture(start, 66, now))
    }

    @Test fun laHoraElegidaManda() {
        assertEquals(WalkStart(day, 600), walkStart(night, 66, null, 600))
        assertTrue(walkEndsInFuture(walkStart(night, 66, null, 23 * 60), 66, night))
        // La misma hora, pero ayer, sí vale aunque cruce la medianoche
        val yesterday = walkStart(night, 66, day - 1, 23 * 60 + 30)
        assertFalse(walkEndsInFuture(yesterday, 66, night))
    }

    @Test fun otroDiaSinHoraUsaLaMismaHoraDelReloj() =
        assertEquals(WalkStart(day - 5, 22 * 60 + 14), walkStart(night, 66, day - 5, null))
}
