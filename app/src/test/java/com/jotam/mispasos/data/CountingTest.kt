package com.jotam.mispasos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountingTest {
    private val min = 60L * 1000 * 1_000_000   // ns
    private val nowNanos = 5_000 * min
    private val nowMs = 1_800_000_000_000L

    private fun reading(
        counter: Long, nanos: Long = nowNanos, boot: Int = 7, device: String = "a"
    ) = SensorReading(counter, boot, device, nanos)

    private fun saved(
        counter: Long, nanos: Long = nowNanos - 30 * min, boot: Int = 7, device: String = "a"
    ) = SensorState(counter = counter, boot = boot, nanos = nanos, device = device)

    private fun timeOf(prev: SensorState?, nanos: Long) =
        readingTimeMs(prev, reading(100, nanos), nowNanos, nowMs)

    @Test fun primeraLecturaSoloFijaLaBase() =
        assertEquals(0L, stepsToAdd(null, reading(4_000), legacyCounter = -1))

    @Test fun sumaLaDiferencia() =
        assertEquals(250L, stepsToAdd(saved(1_000), reading(1_250), -1))

    @Test fun lecturaHeredadaDePreferencias() {
        assertEquals(50L, stepsToAdd(null, reading(1_050), 1_000))
        assertEquals(20L, stepsToAdd(null, reading(20), 1_000))
    }

    @Test fun reinicioCuentaDesdeCero() {
        assertEquals(30L, stepsToAdd(saved(1_000), reading(30, boot = 8), -1))
        // Aunque el contador nuevo ya supere al viejo
        assertEquals(1_500L, stepsToAdd(saved(1_000), reading(1_500, boot = 8), -1))
    }

    @Test fun otroTelefonoSoloTomaLaBase() {
        assertEquals(0L, stepsToAdd(saved(1_000), reading(40_000, boot = 3, device = "b"), -1))
        assertEquals(0L, stepsToAdd(saved(1_000), reading(40_000, device = "b"), -1))
    }

    @Test fun estadoAnteriorSinIdentificadorSigueContando() {
        val old = saved(1_000, nanos = 0, device = "")
        assertEquals(10L, stepsToAdd(old, reading(1_010), -1))
        assertEquals("a", nextSensorState(old, reading(1_010), nowNanos).device)
        // Y si un día no se pudiera leer, no se borra el que había
        assertEquals("a", nextSensorState(saved(1), reading(2, device = ""), nowNanos).device)
    }

    @Test fun bajadaSinReiniciarSeIgnoraHastaConfirmarla() {
        assertEquals(READING_IGNORED, stepsToAdd(saved(1_000), reading(40), -1))
        assertEquals(40L, stepsToAdd(saved(1_000), reading(40), -1, resetConfirmed = true))
    }

    @Test fun usaLaHoraDelSensor() {
        assertEquals(nowMs - 25 * 60_000L, timeOf(saved(1), nowNanos - 25 * min))
        assertEquals(nowMs - 25 * 60_000L, timeOf(null, nowNanos - 25 * min))
    }

    @Test fun marcasIncreiblesUsanLaHoraActual() {
        assertEquals(nowMs, timeOf(saved(1), 0L))
        assertEquals(nowMs, timeOf(saved(1), -5L))
        assertEquals(nowMs, timeOf(saved(1), nowNanos + min))
        assertEquals(nowMs, timeOf(saved(1), nowNanos - 31 * min))      // antes de la última
        assertEquals(nowMs, timeOf(null, nowNanos - 25 * 60 * min))     // más de un día
    }

    @Test fun laMarcaDeOtroArranqueNoLimita() {
        val before = saved(1, nanos = nowNanos * 3, boot = 6)
        assertEquals(nowMs - 60_000L, timeOf(before, nowNanos - min))
    }

    @Test fun unaMarcaFuturaNoSeGuarda() {
        assertEquals(0L, nextSensorState(null, reading(1, nowNanos + 1), nowNanos).nanos)
        assertEquals(nowNanos, nextSensorState(null, reading(1), nowNanos).nanos)
    }

    @Test fun vigilanteConfirmaSoloSiPersiste() {
        val watch = ResetWatch()
        assertFalse(watch.onLower(5, nowNanos))
        assertFalse(watch.onLower(60, nowNanos + 9 * min))
        assertTrue(watch.onLower(80, nowNanos + 10 * min))
    }

    @Test fun vigilanteEmpiezaDeNuevoSiVuelveABajarOSeLimpia() {
        val watch = ResetWatch()
        watch.onLower(50, nowNanos)
        assertFalse(watch.onLower(3, nowNanos + 11 * min))
        assertTrue(watch.onLower(9, nowNanos + 21 * min))
        watch.clear()
        assertFalse(watch.onLower(9, nowNanos + 60 * min))
    }

    @Test fun vigilanteNoConfirmaSinMarcaDeTiempo() {
        val watch = ResetWatch()
        repeat(5) { assertFalse(watch.onLower(it.toLong(), 0L)) }
    }
}
