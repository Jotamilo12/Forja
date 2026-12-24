package com.jotam.mispasos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.zip.CRC32

class BackupCodecTest {
    private val empty = BackupData(
        createdAt = 1_800_000_000_000L, profile = emptyMap(), hourlySteps = emptyList(),
        manualWalks = emptyList(), sleepNights = emptyList(), weights = emptyList(),
        intakes = emptyList(), workouts = emptyList(), workoutSets = emptyList(),
        routines = emptyList(), routineExercises = emptyList(), customExercises = emptyList()
    )
    private val full = empty.copy(
        profile = mapOf(
            "daily_goal" to 9_500, "theme_mode" to "light", "user_name" to "Ñandú\t\"a\\b\"\n@end 🙂",
            "user_lat" to -12.0432f, "user_lon" to Float.NaN, "user_weight_kg" to 71.3f,
            "profile_done" to true, "bed_minutes" to -1, "intake_day" to 20_800L
        ),
        hourlySteps = listOf(HourlySteps(20_800, 0, 12), HourlySteps(20_800, 23, 5_000)),
        manualWalks = listOf(ManualWalk(20_800, 1_394, 6_579, 5_000, 1_799_999_999_999L, id = 4)),
        sleepNights = listOf(SleepNight(20_801, 1_380, 390, 450, true)),
        weights = listOf(WeightEntry(20_800, 71.30000305175781)),
        intakes = listOf(IntakeEntry(20_800, 2_200)),
        workouts = listOf(Workout(3, "Pierna\r\npesada", 1_700_000_000_000L, 0)),
        workoutSets = listOf(WorkoutSet(9, 3, 20_000, "c:Mi ejercicio", "legs", 82.5, 8, true, 1_002)),
        routines = listOf(Routine(1, "")),
        routineExercises = listOf(RoutineExercise(2, 1, "squat", "legs", 4, 0)),
        customExercises = listOf(CustomExercise(1, "Mi ejercicio", "legs"))
    )

    private fun reasonOf(bytes: ByteArray): BackupException.Reason {
        try {
            BackupCodec.decode(bytes)
        } catch (e: BackupException) {
            return e.reason
        }
        fail("La copia se aceptó")
        throw AssertionError()
    }

    /** Cambia el contenido y vuelve a firmarlo, como haría alguien a mano. */
    private fun tamper(old: String, new: String): ByteArray {
        val text = String(BackupCodec.encode(full), Charsets.UTF_8)
        val body = text.substring(0, text.lastIndexOf("@end\t"))
        assertTrue("No está: $old", old in body)
        val changed = body.replaceFirst(old, new)
        val rows = text.substring(body.length).split('\t')[1]
        val crc = CRC32().apply { update(changed.toByteArray()) }.value
        return (changed + "@end\t$rows\t%08x\n".format(crc)).toByteArray()
    }

    @Test fun idaYVuelta() {
        assertEquals(full, BackupCodec.decode(BackupCodec.encode(full)))
        assertEquals(empty, BackupCodec.decode(BackupCodec.encode(empty)))
    }

    @Test fun unCaracterRotoNoImpideGuardar() {
        val broken = full.copy(routines = listOf(Routine(1, "D\uD83Da 1")))
        val read = BackupCodec.decode(BackupCodec.encode(broken))
        assertEquals(full.copy(routines = listOf(Routine(1, "D?a 1"))), read)
    }

    @Test fun noLlevaLaLecturaDelSensor() {
        val text = String(BackupCodec.encode(full), Charsets.UTF_8)
        assertFalse("sensor_state" in text)
        assertFalse("last_counter" in Prefs.BACKUP_KEYS)
    }

    @Test fun cualquierCorteSeRechaza() {
        val bytes = BackupCodec.encode(full)
        // El último salto de línea es lo único que puede faltar sin perder nada
        for (n in 0 until bytes.size - 1) {
            try {
                BackupCodec.decode(bytes.copyOf(n))
                fail("Aceptó un archivo cortado en $n")
            } catch (_: BackupException) {
            }
        }
    }

    @Test fun cualquierByteCambiadoSeRechaza() {
        val bytes = BackupCodec.encode(full)
        for (i in bytes.indices) {
            val bad = bytes.copyOf().also { it[i] = (it[i].toInt() xor 1).toByte() }
            try {
                BackupCodec.decode(bad)
                fail("Aceptó el byte $i cambiado")
            } catch (_: BackupException) {
            }
        }
    }

    @Test fun motivos() {
        val r = BackupException.Reason.NOT_A_BACKUP
        assertEquals(r, reasonOf(ByteArray(0)))
        assertEquals(r, reasonOf("hola".toByteArray()))
        assertEquals(r, reasonOf(byteArrayOf(-1, -40, -1, -32)))
        assertEquals(
            BackupException.Reason.NEWER_VERSION, reasonOf(tamper("FORJA-BACKUP\t1", "FORJA-BACKUP\t2"))
        )
        val bytes = BackupCodec.encode(full)
        assertEquals(BackupException.Reason.DAMAGED, reasonOf(bytes + "sobra\n".toByteArray()))
    }

    @Test fun valoresImposiblesSeRechazanAunqueLaSumaCuadre() {
        val damaged = BackupException.Reason.DAMAGED
        assertEquals(full, BackupCodec.decode(tamper("20800\t23\t5000", "20800\t23\t5000")))
        assertEquals(damaged, reasonOf(tamper("20800\t23\t5000", "20800\t24\t5000")))   // hora 24
        assertEquals(damaged, reasonOf(tamper("20800\t23\t5000", "20800\t0\t5000")))    // repetida
        assertEquals(damaged, reasonOf(tamper("20800\t23\t5000", "20800\t23\t-1")))
        assertEquals(damaged, reasonOf(tamper("20800\t23\t5000", "20800\t23")))         // columna
        assertEquals(damaged, reasonOf(tamper("20800\t23\t5000\n", "")))                // falta fila
        assertEquals(damaged, reasonOf(tamper("\t82.5\t", "\tNaN\t")))
        assertEquals(damaged, reasonOf(tamper("daily_goal\t9500", "daily_goal\t0")))
        assertEquals(damaged, reasonOf(tamper("daily_goal\t", "last_counter\t")))       // ajena
        assertEquals(damaged, reasonOf(tamper("@routines\tid\tname\n1\t\n", "")))       // tabla
    }

    @Test fun datosQueNoSePodrianRecuperarNoSeExportan() {
        try {
            BackupCodec.encode(empty.copy(hourlySteps = listOf(HourlySteps(20_800, 24, 1))))
            fail("Exportó una copia que no se puede importar")
        } catch (_: BackupException) {
        }
    }
}
