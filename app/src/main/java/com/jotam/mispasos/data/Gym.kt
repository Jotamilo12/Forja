package com.jotam.mispasos.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/* Entidades del módulo de gimnasio (FORJA) */

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startAt: Long,   // millis
    val endAt: Long      // 0 = entrenamiento en curso
)

@Entity(tableName = "workout_sets")
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val day: Long,        // epochDay
    val exercise: String, // id del catálogo o "c:Nombre" (personalizado)
    val grp: String,      // grupo muscular
    val kg: Double,
    val reps: Int,
    val done: Boolean,
    val ord: Int          // orden: índiceEjercicio*1000 + índiceSerie
)

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "routine_exercises")
data class RoutineExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exercise: String,
    val grp: String,
    val targetSets: Int,
    val ord: Int
)

@Entity(tableName = "custom_exercises")
data class CustomExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val grp: String
)

@Dao
interface GymDao {

    // --- Entrenamientos ---
    @Insert
    suspend fun insertWorkout(w: Workout): Long

    @Query("UPDATE workouts SET endAt = :endAt WHERE id = :id")
    suspend fun finishWorkout(id: Long, endAt: Long)

    @Query("UPDATE workouts SET name = :name WHERE id = :id")
    suspend fun renameWorkout(id: Long, name: String)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkout(id: Long)

    @Query("DELETE FROM workout_sets WHERE workoutId = :id")
    suspend fun deleteSetsFor(id: Long)

    @Query("SELECT * FROM workouts WHERE endAt = 0 ORDER BY id DESC LIMIT 1")
    fun activeWorkout(): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE endAt > 0 ORDER BY startAt DESC")
    fun finishedWorkouts(): Flow<List<Workout>>

    // --- Series ---
    @Insert
    suspend fun insertSet(s: WorkoutSet): Long

    @Query("SELECT * FROM workout_sets WHERE workoutId = :id ORDER BY ord")
    fun setsForWorkout(id: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE workoutId = :id ORDER BY ord")
    suspend fun setsForWorkoutOnce(id: Long): List<WorkoutSet>

    @Query("UPDATE workout_sets SET kg = :kg, reps = :reps, done = :done WHERE id = :id")
    suspend fun updateSet(id: Long, kg: Double, reps: Int, done: Boolean)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteSet(id: Long)

    @Query("DELETE FROM workout_sets WHERE workoutId = :workoutId AND exercise = :exercise")
    suspend fun deleteExerciseSets(workoutId: Long, exercise: String)

    /** Series completadas de entrenamientos terminados (historial y reportes). */
    @Query(
        "SELECT ws.* FROM workout_sets ws JOIN workouts w ON w.id = ws.workoutId " +
            "WHERE w.endAt > 0 AND ws.done != 0"
    )
    suspend fun allDoneSets(): List<WorkoutSet>

    @Query(
        "SELECT ws.* FROM workout_sets ws JOIN workouts w ON w.id = ws.workoutId " +
            "WHERE w.endAt > 0 AND ws.done != 0 AND ws.exercise = :exercise ORDER BY ws.day"
    )
    suspend fun doneSetsForExercise(exercise: String): List<WorkoutSet>

    /** Máximo histórico de kg para un ejercicio (0 si nunca se hizo). */
    @Query(
        "SELECT COALESCE(MAX(ws.kg), 0) FROM workout_sets ws JOIN workouts w ON w.id = ws.workoutId " +
            "WHERE w.endAt > 0 AND ws.done != 0 AND ws.exercise = :exercise"
    )
    suspend fun maxKgFor(exercise: String): Double

    // --- Rutinas ---
    @Insert
    suspend fun insertRoutine(r: Routine): Long

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutine(id: Long)

    @Query("UPDATE routines SET name = :name WHERE id = :id")
    suspend fun renameRoutine(id: Long, name: String)

    @Query("SELECT * FROM routines ORDER BY name")
    fun routines(): Flow<List<Routine>>

    @Insert
    suspend fun insertRoutineExercise(e: RoutineExercise)

    @Query("SELECT * FROM routine_exercises WHERE routineId = :id ORDER BY ord")
    suspend fun exercisesForRoutine(id: Long): List<RoutineExercise>

    @Query("SELECT * FROM routine_exercises ORDER BY ord")
    fun allRoutineExercises(): Flow<List<RoutineExercise>>

    @Query("DELETE FROM routine_exercises WHERE routineId = :id")
    suspend fun clearRoutineExercises(id: Long)

    // --- Ejercicios personalizados ---
    @Insert
    suspend fun insertCustomExercise(e: CustomExercise)

    @Query("SELECT * FROM custom_exercises ORDER BY name")
    fun customExercises(): Flow<List<CustomExercise>>

    @Query("UPDATE custom_exercises SET name = :newName, grp = :newGrp WHERE id = :id")
    suspend fun updateCustomExercise(id: Long, newName: String, newGrp: String)

    @Query("DELETE FROM custom_exercises WHERE id = :id")
    suspend fun deleteCustomExercise(id: Long)

    // Al renombrar un ejercicio propio hay que remapear sus referencias,
    // porque el id guardado en historial y rutinas es "c:Nombre".
    @Query("UPDATE workout_sets SET exercise = :newEx, grp = :grp WHERE exercise = :oldEx")
    suspend fun remapSetExercise(oldEx: String, newEx: String, grp: String)

    @Query("UPDATE routine_exercises SET exercise = :newEx, grp = :grp WHERE exercise = :oldEx")
    suspend fun remapRoutineExercise(oldEx: String, newEx: String, grp: String)
}
