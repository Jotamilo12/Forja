package com.jotam.mispasos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/**
 * Lectura, vaciado y carga de todas las tablas del historial para la copia
 * manual. `sensor_state` queda fuera a propósito: la lectura del sensor es de
 * este teléfono y de este arranque, y traerla de una copia repetiría pasos.
 */
@Dao
interface BackupDao {
    @Query("SELECT * FROM hourly_steps ORDER BY day, hour")
    suspend fun hourlySteps(): List<HourlySteps>

    @Query("SELECT * FROM manual_walks ORDER BY id")
    suspend fun manualWalks(): List<ManualWalk>

    @Query("SELECT * FROM sleep_nights ORDER BY day")
    suspend fun sleepNights(): List<SleepNight>

    @Query("SELECT * FROM weight_log ORDER BY day")
    suspend fun weights(): List<WeightEntry>

    @Query("SELECT * FROM intake_log ORDER BY day")
    suspend fun intakes(): List<IntakeEntry>

    @Query("SELECT * FROM workouts ORDER BY id")
    suspend fun workouts(): List<Workout>

    @Query("SELECT * FROM workout_sets ORDER BY id")
    suspend fun workoutSets(): List<WorkoutSet>

    @Query("SELECT * FROM routines ORDER BY id")
    suspend fun routines(): List<Routine>

    @Query("SELECT * FROM routine_exercises ORDER BY id")
    suspend fun routineExercises(): List<RoutineExercise>

    @Query("SELECT * FROM custom_exercises ORDER BY id")
    suspend fun customExercises(): List<CustomExercise>

    @Query("DELETE FROM hourly_steps")
    suspend fun clearHourlySteps()

    @Query("DELETE FROM manual_walks")
    suspend fun clearManualWalks()

    @Query("DELETE FROM sleep_nights")
    suspend fun clearSleepNights()

    @Query("DELETE FROM weight_log")
    suspend fun clearWeights()

    @Query("DELETE FROM intake_log")
    suspend fun clearIntakes()

    @Query("DELETE FROM workouts")
    suspend fun clearWorkouts()

    @Query("DELETE FROM workout_sets")
    suspend fun clearWorkoutSets()

    @Query("DELETE FROM routines")
    suspend fun clearRoutines()

    @Query("DELETE FROM routine_exercises")
    suspend fun clearRoutineExercises()

    @Query("DELETE FROM custom_exercises")
    suspend fun clearCustomExercises()

    @Insert
    suspend fun insertHourlySteps(rows: List<HourlySteps>)

    @Insert
    suspend fun insertManualWalks(rows: List<ManualWalk>)

    @Insert
    suspend fun insertSleepNights(rows: List<SleepNight>)

    @Insert
    suspend fun insertWeights(rows: List<WeightEntry>)

    @Insert
    suspend fun insertIntakes(rows: List<IntakeEntry>)

    @Insert
    suspend fun insertWorkouts(rows: List<Workout>)

    @Insert
    suspend fun insertWorkoutSets(rows: List<WorkoutSet>)

    @Insert
    suspend fun insertRoutines(rows: List<Routine>)

    @Insert
    suspend fun insertRoutineExercises(rows: List<RoutineExercise>)

    @Insert
    suspend fun insertCustomExercises(rows: List<CustomExercise>)
}
