package com.jotam.mispasos.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

/** Copia manual del historial y el perfil en un archivo que elige el usuario. */
object BackupStore {

    /** Décadas de historial caben de sobra; más que esto no es una copia de Forja. */
    private const val MAX_BYTES = 32 * 1024 * 1024

    suspend fun export(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        try {
            write(resolver, uri, BackupCodec.encode(read(context)))
        } catch (e: Throwable) {
            // El selector ya creó el archivo: vacío parecería una copia. Si tiene algo
            // no se toca, porque puede ser una copia anterior que aún sirve.
            runCatching {
                val size = resolver.openFileDescriptor(uri, "r")?.use { it.statSize }
                if (size == 0L) DocumentsContract.deleteDocument(resolver, uri)
            }
            throw e
        }
    }

    private fun write(resolver: ContentResolver, uri: Uri, bytes: ByteArray) {
        // "wt" vacía antes un archivo que ya existiera; no todos los proveedores lo admiten
        val out = runCatching { resolver.openOutputStream(uri, "wt") }.getOrNull()
            ?: resolver.openOutputStream(uri, "w")
            ?: throw IOException("No se pudo abrir el archivo")
        out.use { it.write(bytes) }
    }

    /** Lee y valida el archivo completo, sin tocar los datos de la app. */
    suspend fun load(context: Context, uri: Uri): BackupData = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir el archivo")
        val bytes = input.use {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = it.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                if (out.size() > MAX_BYTES) {
                    throw BackupException(BackupException.Reason.NOT_A_BACKUP)
                }
            }
            out.toByteArray()
        }
        BackupCodec.decode(bytes)
    }

    /**
     * Reemplaza historial y perfil por los de la copia, todo o nada. El perfil
     * vive en preferencias, fuera de la base: se escribe como último paso de la
     * transacción y, si algo falla, ambos quedan como estaban. `sensor_state`
     * no se toca, así que el conteo sigue desde la última lectura de este
     * teléfono sin repetir pasos.
     */
    suspend fun restore(context: Context, data: BackupData) = withContext(Dispatchers.IO) {
        val db = StepDatabase.get(context)
        val dao = db.backupDao()
        val prefs = Prefs.get(context)
        val before = prefs.backupValues()
        var profileTouched = false
        try {
            db.withTransaction {
                dao.clearHourlySteps()
                dao.clearManualWalks()
                dao.clearSleepNights()
                dao.clearWeights()
                dao.clearIntakes()
                dao.clearWorkouts()
                dao.clearWorkoutSets()
                dao.clearRoutines()
                dao.clearRoutineExercises()
                dao.clearCustomExercises()
                dao.insertHourlySteps(data.hourlySteps)
                dao.insertManualWalks(data.manualWalks)
                dao.insertSleepNights(data.sleepNights)
                dao.insertWeights(data.weights)
                dao.insertIntakes(data.intakes)
                dao.insertWorkouts(data.workouts)
                dao.insertWorkoutSets(data.workoutSets)
                dao.insertRoutines(data.routines)
                dao.insertRoutineExercises(data.routineExercises)
                dao.insertCustomExercises(data.customExercises)
                profileTouched = true
                if (!prefs.restoreBackupValues(data.profile)) {
                    throw IOException("No se pudo guardar el perfil")
                }
            }
        } catch (e: Throwable) {
            if (profileTouched) prefs.restoreBackupValues(before)
            throw e
        }
    }

    /** Todas las tablas en una transacción: el sensor no puede colarse a mitad. */
    private suspend fun read(context: Context): BackupData {
        val db = StepDatabase.get(context)
        val dao = db.backupDao()
        return db.withTransaction {
            BackupData(
                createdAt = System.currentTimeMillis(),
                profile = Prefs.get(context).backupValues(),
                hourlySteps = dao.hourlySteps(),
                manualWalks = dao.manualWalks(),
                sleepNights = dao.sleepNights(),
                weights = dao.weights(),
                intakes = dao.intakes(),
                workouts = dao.workouts(),
                workoutSets = dao.workoutSets(),
                routines = dao.routines(),
                routineExercises = dao.routineExercises(),
                customExercises = dao.customExercises()
            )
        }
    }
}
