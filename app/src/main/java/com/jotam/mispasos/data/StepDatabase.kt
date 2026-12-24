package com.jotam.mispasos.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId

@Entity(tableName = "hourly_steps", primaryKeys = ["day", "hour"])
data class HourlySteps(
    val day: Long,   // LocalDate.toEpochDay()
    val hour: Int,   // 0..23
    val steps: Long
)

data class DayTotal(val day: Long, val steps: Long)

/**
 * Última lectura del sensor acumulativo y el arranque del teléfono al que
 * pertenece. Vive en Room (una sola fila) para guardarse en la MISMA
 * transacción que los pasos: si el proceso muere a medias no se pierden ni
 * se duplican pasos.
 */
@Entity(tableName = "sensor_state")
data class SensorState(
    @PrimaryKey val id: Int = 0,
    val counter: Long,
    val boot: Int,  // Settings.Global.BOOT_COUNT; -1 si el sistema no lo da
    /** Cuándo fue la lectura, en ns desde ese arranque; 0 = no se sabe. */
    @ColumnInfo(defaultValue = "0") val nanos: Long = 0L,
    /** Instalación que hizo la lectura (ver [InstallId]); "" = no se sabe. */
    @ColumnInfo(defaultValue = "") val device: String = ""
)

/**
 * Caminata anotada a mano: la que hiciste sin el teléfono encima. Se guarda
 * aparte de `hourly_steps` para poder mostrarla en una lista y borrarla si te
 * equivocaste (los pasos del sensor no se pueden deshacer, estos sí).
 */
@Entity(tableName = "manual_walks")
data class ManualWalk(
    val day: Long,      // epochDay en que empezó la caminata
    val startMin: Int,  // hora de inicio en minutos desde medianoche (0..1439)
    val steps: Long,    // pasos que se sumaron al historial
    val meters: Long,   // distancia escrita por el usuario; 0 si escribió pasos
    val createdAt: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

/**
 * Una noche de sueño. `day` es el epochDay de la mañana en que despertaste,
 * así que hay como mucho una fila por día. `auto` distingue lo que dedujo la
 * app del uso del teléfono de lo que corregiste a mano.
 */
@Entity(tableName = "sleep_nights")
data class SleepNight(
    @PrimaryKey val day: Long,
    val bedMin: Int,    // hora de acostarse, minutos desde medianoche
    val wakeMin: Int,   // hora de despertar
    val durMin: Int,    // duración en minutos (ya resuelto el cruce de medianoche)
    val auto: Boolean
)

/**
 * Un pesaje. Una fila por día: si te pesas dos veces manda la última, que es
 * lo que evita que un solo día con varias medidas doble la curva.
 */
@Entity(tableName = "weight_log")
data class WeightEntry(
    @PrimaryKey val day: Long,   // LocalDate.toEpochDay()
    val kg: Double
)

/**
 * Lo comido en un día: UNA cifra, no un diario de comidas. Una fila por fecha,
 * así que corregir el número de ayer lo reemplaza. Que no haya fila significa
 * "ese día no lo anoté", que no es lo mismo que haber comido cero: por eso el
 * balance deja huecos en vez de inventarse un día en ayuno.
 */
@Entity(tableName = "intake_log")
data class IntakeEntry(
    @PrimaryKey val day: Long,   // LocalDate.toEpochDay()
    val kcal: Int
)

/**
 * Reparte una caminata manual por horas a la cadencia media (100 pasos/min):
 * 5 km no caben en un solo bloque del histograma y, si la caminata empezó a
 * las 23:30, la parte que pasó de medianoche debe caer en el día siguiente.
 * La suma de las porciones siempre da [steps] exactos, así que borrar la
 * caminata puede restar justo lo mismo que se sumó.
 */
fun walkSlices(day: Long, startMin: Int, steps: Long): List<HourlySteps> {
    if (steps <= 0L) return emptyList()
    val minutes = walkMinutes(steps)
    val out = ArrayList<HourlySteps>()
    var minute = startMin.coerceIn(0, 1439)
    var left = minutes
    var assigned = 0L
    while (left > 0) {
        val slice = minOf(left, 60 - minute % 60)
        left -= slice
        val part = if (left == 0) steps - assigned else steps * slice / minutes
        assigned += part
        out += HourlySteps(day + minute / (24 * 60), minute % (24 * 60) / 60, part)
        minute += slice
    }
    return out.filter { it.steps > 0L }
}

@Dao
interface StepDao {

    @Query("UPDATE hourly_steps SET steps = steps + :delta WHERE day = :day AND hour = :hour")
    suspend fun increment(day: Long, hour: Int, delta: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(row: HourlySteps): Long

    @Transaction
    suspend fun addSteps(day: Long, hour: Int, delta: Long) {
        if (increment(day, hour, delta) == 0 &&
            insertIgnore(HourlySteps(day, hour, delta)) == -1L
        ) {
            increment(day, hour, delta)
        }
    }

    @Query("SELECT * FROM sensor_state WHERE id = 0")
    suspend fun sensorState(): SensorState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSensorState(state: SensorState)

    /**
     * Registra una lectura del sensor y suma la diferencia en una sola
     * transacción, en el día y la hora en que ocurrió de verdad. Devuelve los
     * pasos sumados o [READING_IGNORED]. Las reglas están en Counting.kt.
     */
    @Transaction
    suspend fun recordCounter(
        reading: SensorReading,
        nowNanos: Long,
        nowMs: Long,
        legacyCounter: Long,
        resetConfirmed: Boolean = false
    ): Long {
        val prev = sensorState()
        val delta = stepsToAdd(prev, reading, legacyCounter, resetConfirmed)
        if (delta == READING_IGNORED) return READING_IGNORED
        if (delta > 0) {
            val at = Instant.ofEpochMilli(readingTimeMs(prev, reading, nowNanos, nowMs))
                .atZone(ZoneId.systemDefault())
            addSteps(at.toLocalDate().toEpochDay(), at.hour, delta)
        }
        saveSensorState(nextSensorState(prev, reading, nowNanos))
        return delta
    }

    /** Primer día con pasos del historial; null si aún no hay ninguno. */
    @Query("SELECT MIN(day) FROM hourly_steps WHERE steps > 0")
    suspend fun firstDayWithSteps(): Long?

    @Query("SELECT COALESCE(SUM(steps), 0) FROM hourly_steps WHERE day = :day")
    fun totalForDay(day: Long): Flow<Long>

    @Query("SELECT COALESCE(SUM(steps), 0) FROM hourly_steps WHERE day = :day")
    suspend fun totalForDayOnce(day: Long): Long

    @Query("SELECT * FROM hourly_steps WHERE day = :day ORDER BY hour")
    suspend fun hoursForDay(day: Long): List<HourlySteps>

    @Query("SELECT day, SUM(steps) AS steps FROM hourly_steps WHERE day BETWEEN :from AND :to GROUP BY day")
    suspend fun dailyTotals(from: Long, to: Long): List<DayTotal>

    @Query("SELECT COALESCE(SUM(steps), 0) FROM hourly_steps")
    suspend fun totalAll(): Long

    /**
     * Señal de "algo cambió en el historial", para cualquier día y no solo hoy:
     * al anotar o borrar una caminata de una fecha pasada la suma total cambia,
     * y las pantallas que dependen de días viejos (reportes, racha, semana) se
     * recalculan. Con solo mirar el total de hoy se quedaban congeladas.
     */
    @Query("SELECT COALESCE(SUM(steps), 0) FROM hourly_steps")
    fun totalAllFlow(): Flow<Long>

    // ---- Caminatas anotadas a mano ----

    @Query("UPDATE hourly_steps SET steps = MAX(0, steps - :delta) WHERE day = :day AND hour = :hour")
    suspend fun subtractSteps(day: Long, hour: Int, delta: Long)

    @Insert
    suspend fun insertManualWalk(walk: ManualWalk): Long

    @Query("DELETE FROM manual_walks WHERE id = :id")
    suspend fun deleteManualWalkRow(id: Long): Int

    @Query("SELECT * FROM manual_walks WHERE id = :id")
    suspend fun manualWalkById(id: Long): ManualWalk?

    @Query("SELECT * FROM manual_walks ORDER BY day DESC, startMin DESC LIMIT :limit")
    fun recentManualWalks(limit: Int): Flow<List<ManualWalk>>

    @Transaction
    suspend fun addManualWalk(walk: ManualWalk) {
        insertManualWalk(walk)
        walkSlices(walk.day, walk.startMin, walk.steps).forEach { addSteps(it.day, it.hour, it.steps) }
    }

    @Transaction
    suspend fun removeManualWalk(walk: ManualWalk) {
        // Dos toques rápidos deben deshacer la caminata una sola vez.
        // Se usa la fila guardada, no una copia posiblemente desactualizada de la UI.
        val saved = manualWalkById(walk.id) ?: return
        if (deleteManualWalkRow(saved.id) == 0) return
        walkSlices(saved.day, saved.startMin, saved.steps)
            .forEach { subtractSteps(it.day, it.hour, it.steps) }
    }

    // ---- Historial de sueño ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNight(night: SleepNight)

    @Query("SELECT * FROM sleep_nights WHERE day = :day")
    suspend fun nightAt(day: Long): SleepNight?

    @Query("SELECT * FROM sleep_nights WHERE day BETWEEN :from AND :to ORDER BY day")
    fun nightsBetween(from: Long, to: Long): Flow<List<SleepNight>>

    // ---- Historial de peso ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeight(entry: WeightEntry)

    @Query("SELECT COUNT(*) FROM weight_log")
    suspend fun weightCount(): Int

    @Query("SELECT * FROM weight_log WHERE day >= :from ORDER BY day")
    fun weightsFrom(from: Long): Flow<List<WeightEntry>>

    @Query("DELETE FROM weight_log WHERE day = :day")
    suspend fun deleteWeight(day: Long)

    // ---- Historial de kcal comidas ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntake(entry: IntakeEntry)

    @Query("SELECT COUNT(*) FROM intake_log")
    suspend fun intakeCount(): Int

    @Query("SELECT * FROM intake_log WHERE day >= :from ORDER BY day")
    fun intakesFrom(from: Long): Flow<List<IntakeEntry>>

    @Query("DELETE FROM intake_log WHERE day = :day")
    suspend fun deleteIntake(day: Long)
}

@Database(
    entities = [
        HourlySteps::class, ManualWalk::class, SleepNight::class, WeightEntry::class,
        IntakeEntry::class,
        Workout::class, WorkoutSet::class,
        Routine::class, RoutineExercise::class, CustomExercise::class,
        SensorState::class
    ],
    version = 10,
    exportSchema = false
)
abstract class StepDatabase : RoomDatabase() {
    abstract fun dao(): StepDao
    abstract fun gymDao(): GymDao
    abstract fun backupDao(): BackupDao

    companion object {
        // v2 agregó amigos/retos (función retirada en v3); se conservan las
        // migraciones para que cualquier versión instalada llegue a v3 sin
        // perder el historial de pasos.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `friends` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `color` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `challenges` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`friendId` INTEGER NOT NULL, `type` INTEGER NOT NULL, " +
                        "`target` INTEGER NOT NULL, `wager` TEXT NOT NULL, " +
                        "`incoming` INTEGER NOT NULL, `status` INTEGER NOT NULL, " +
                        "`startDay` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `friends`")
                db.execSQL("DROP TABLE IF EXISTS `challenges`")
            }
        }

        // v4: módulo de gimnasio FORJA
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workouts` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `startAt` INTEGER NOT NULL, `endAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workout_sets` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`workoutId` INTEGER NOT NULL, `day` INTEGER NOT NULL, " +
                        "`exercise` TEXT NOT NULL, `grp` TEXT NOT NULL, " +
                        "`kg` REAL NOT NULL, `reps` INTEGER NOT NULL, " +
                        "`done` INTEGER NOT NULL, `ord` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `routines` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `routine_exercises` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`routineId` INTEGER NOT NULL, `exercise` TEXT NOT NULL, " +
                        "`grp` TEXT NOT NULL, `targetSets` INTEGER NOT NULL, `ord` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `custom_exercises` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `grp` TEXT NOT NULL)"
                )
            }
        }

        // v5: caminatas anotadas a mano (salir sin el teléfono)
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `manual_walks` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`day` INTEGER NOT NULL, `startMin` INTEGER NOT NULL, " +
                        "`steps` INTEGER NOT NULL, `meters` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
            }
        }

        // v6: historial de noches de sueño
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sleep_nights` (" +
                        "`day` INTEGER PRIMARY KEY NOT NULL, " +
                        "`bedMin` INTEGER NOT NULL, `wakeMin` INTEGER NOT NULL, " +
                        "`durMin` INTEGER NOT NULL, `auto` INTEGER NOT NULL)"
                )
            }
        }

        // v7: historial de peso
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `weight_log` (" +
                        "`day` INTEGER PRIMARY KEY NOT NULL, `kg` REAL NOT NULL)"
                )
            }
        }

        // v8: historial de kcal comidas (balance por fecha)
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `intake_log` (" +
                        "`day` INTEGER PRIMARY KEY NOT NULL, `kcal` INTEGER NOT NULL)"
                )
            }
        }

        // v9: lectura del sensor junto a los pasos (antes en preferencias)
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sensor_state` (" +
                        "`id` INTEGER NOT NULL, `counter` INTEGER NOT NULL, " +
                        "`boot` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        // v10: cuándo y en qué instalación se hizo la última lectura del sensor
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `sensor_state` ADD COLUMN `nanos` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `sensor_state` ADD COLUMN `device` TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var instance: StepDatabase? = null

        fun get(context: Context): StepDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StepDatabase::class.java,
                    "steps.db"
                ).addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                    MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9,
                    MIGRATION_9_10
                )
                    .build().also { instance = it }
            }
    }
}
