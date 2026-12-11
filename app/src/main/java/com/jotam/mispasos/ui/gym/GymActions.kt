package com.jotam.mispasos.ui.gym

import android.content.Context
import androidx.room.withTransaction
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.Routine
import com.jotam.mispasos.data.RoutineExercise
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.Workout
import com.jotam.mispasos.data.WorkoutSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Escrituras del gimnasio que NO pueden depender de la pantalla.
 *
 * v3.19 — "Empezar" en una rutina abría un entrenamiento VACÍO. El trabajo se
 * lanzaba con rememberCoroutineScope(), que se cancela en cuanto el composable
 * sale de la composición… y la primera línea de ese trabajo (insertar el
 * entrenamiento) es justo lo que hace que GymScreen cambie a la pantalla de
 * "entreno en curso". O sea: el trabajo se destruía a sí mismo antes de
 * insertar las series. Lo mismo pasaba al guardar una rutina (el diálogo se
 * cerraba en el acto) y al terminar un entreno (los récords no se mostraban).
 *
 * Aquí cada operación vive en un scope propio, que nadie cancela, y dentro de
 * una transacción: o queda todo o no queda nada.
 */
object GymActions {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Reps de arranque cuando el ejercicio todavía no tiene historial: el
     * centro del rango 8–12 de hipertrofia. Antes empezaban en 0, así que el
     * botón "Serie hecha" nacía deshabilitado en un plan recién creado.
     */
    const val DEFAULT_REPS = 10

    /** Tu peso de hoy (el perfil sigue al último pesaje); null si no lo has puesto. */
    fun bodyKg(context: Context): Double? =
        Prefs.get(context).userWeightKg.takeIf { !it.isNaN() && it > 0 }?.toDouble()

    /**
     * Con qué peso nace una serie. En los ejercicios de peso corporal nunca
     * arranca en 0: si no hay lastre, el peso eres tú. Se toma el mayor entre
     * tu carga corporal de HOY y lo de la última sesión, para no perder el
     * lastre de quien ya hace dominadas con disco.
     */
    fun startingKg(context: Context, exercise: String, prevKg: Double): Double {
        val bw = ExerciseCatalog.bodyweightLoad(exercise, bodyKg(context)) ?: return prevKg
        return maxOf(bw, prevKg)
    }

    fun startEmptyWorkout(context: Context, name: String) {
        val db = StepDatabase.get(context.applicationContext)
        scope.launch {
            db.gymDao().insertWorkout(
                Workout(name = name, startAt = System.currentTimeMillis(), endAt = 0)
            )
        }
    }

    /** Abre un entrenamiento con todas las series de la rutina ya puestas. */
    fun startFromRoutine(context: Context, routineId: Long, name: String) {
        val db = StepDatabase.get(context.applicationContext)
        val gym = db.gymDao()
        scope.launch {
            val exercises = gym.exercisesForRoutine(routineId)
            // El peso y las reps de la última sesión se consultan ANTES de
            // abrir la transacción: son de solo lectura y así la transacción
            // (que bloquea la base) dura lo mínimo.
            val prefill = exercises.associate { re ->
                val prev = gym.doneSetsForExercise(re.exercise).lastOrNull()
                re.exercise to Pair(
                    startingKg(context, re.exercise, prev?.kg ?: 0.0),
                    prev?.reps?.takeIf { it > 0 } ?: DEFAULT_REPS
                )
            }
            val today = LocalDate.now().toEpochDay()
            db.withTransaction {
                val id = gym.insertWorkout(
                    Workout(name = name, startAt = System.currentTimeMillis(), endAt = 0)
                )
                exercises.forEachIndexed { i, re ->
                    val (kg, reps) = prefill[re.exercise] ?: Pair(0.0, DEFAULT_REPS)
                    repeat(re.targetSets) { s ->
                        gym.insertSet(
                            WorkoutSet(
                                workoutId = id, day = today, exercise = re.exercise,
                                grp = re.grp, kg = kg, reps = reps, done = false,
                                ord = i * 1000 + s
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * Vuelve a cargar los ejercicios de la rutina en un entreno que quedó
     * vacío (rescate para los entrenamientos rotos por el fallo anterior).
     */
    fun loadRoutineInto(context: Context, workoutId: Long, routineId: Long) {
        val db = StepDatabase.get(context.applicationContext)
        val gym = db.gymDao()
        scope.launch {
            val exercises = gym.exercisesForRoutine(routineId)
            if (exercises.isEmpty()) return@launch
            val existing = gym.setsForWorkoutOnce(workoutId)
            val baseOrd = (existing.maxOfOrNull { it.ord / 1000 } ?: -1) + 1
            val prefill = exercises.associate { re ->
                val prev = gym.doneSetsForExercise(re.exercise).lastOrNull()
                re.exercise to Pair(
                    startingKg(context, re.exercise, prev?.kg ?: 0.0),
                    prev?.reps?.takeIf { it > 0 } ?: DEFAULT_REPS
                )
            }
            val today = LocalDate.now().toEpochDay()
            db.withTransaction {
                exercises.forEachIndexed { i, re ->
                    val (kg, reps) = prefill[re.exercise] ?: Pair(0.0, DEFAULT_REPS)
                    repeat(re.targetSets) { s ->
                        gym.insertSet(
                            WorkoutSet(
                                workoutId = workoutId, day = today, exercise = re.exercise,
                                grp = re.grp, kg = kg, reps = reps, done = false,
                                ord = (baseOrd + i) * 1000 + s
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * Cierra el entreno y devuelve los récords (mejor serie hecha por encima
     * del máximo histórico). Se calculan aquí, con lo que hay en la base, y no
     * con lo que la pantalla tuviera pintado.
     */
    fun finishWorkout(
        context: Context,
        workoutId: Long,
        onDone: (prs: List<Pair<String, Double>>) -> Unit
    ) {
        val db = StepDatabase.get(context.applicationContext)
        val gym = db.gymDao()
        scope.launch {
            val done = gym.setsForWorkoutOnce(workoutId).filter { it.done }
            val body = bodyKg(context)
            val prs = done.groupBy { it.exercise }.mapNotNull { (exercise, sets) ->
                val best = sets.maxOf { it.kg }
                // En los de peso corporal solo hay récord si le pusiste lastre:
                // engordar dos kilos no es una marca personal.
                val bw = ExerciseCatalog.bodyweightLoad(exercise, body)
                if (bw != null && best <= bw + 0.01) return@mapNotNull null
                if (best > 0 && best > gym.maxKgFor(exercise)) exercise to best else null
            }
            gym.finishWorkout(workoutId, System.currentTimeMillis())
            withContext(Dispatchers.Main) { onDone(prs) }
        }
    }

    fun discardWorkout(context: Context, workoutId: Long) {
        val db = StepDatabase.get(context.applicationContext)
        scope.launch {
            db.withTransaction {
                db.gymDao().deleteSetsFor(workoutId)
                db.gymDao().deleteWorkout(workoutId)
            }
        }
    }

    /**
     * Crea o actualiza una rutina con sus ejercicios de una sola vez. Al
     * editar se conserva el id (antes se borraba y se creaba otra), así que el
     * orden de la lista no cambia de sitio al guardar.
     */
    fun saveRoutine(
        context: Context,
        routineId: Long?,
        name: String,
        exercises: List<RoutineExercise>
    ) {
        val db = StepDatabase.get(context.applicationContext)
        val gym = db.gymDao()
        scope.launch {
            db.withTransaction {
                val id = if (routineId == null) {
                    gym.insertRoutine(Routine(name = name))
                } else {
                    gym.renameRoutine(routineId, name)
                    gym.clearRoutineExercises(routineId)
                    routineId
                }
                exercises.forEachIndexed { i, e ->
                    gym.insertRoutineExercise(e.copy(id = 0, routineId = id, ord = i))
                }
            }
        }
    }

    /**
     * Borra la rutina (sus ejercicios se van con ella; el historial de entrenos
     * no se toca). [delayMs] deja que la tarjeta termine su animación de salida
     * antes de que Room la quite de la lista. La espera vive AQUÍ, en el scope
     * de GymActions, para que salirse de la pantalla a media animación no
     * cancele el borrado.
     */
    fun deleteRoutine(context: Context, routineId: Long, delayMs: Long = 0) {
        val db = StepDatabase.get(context.applicationContext)
        scope.launch {
            if (delayMs > 0) delay(delayMs)
            db.withTransaction {
                db.gymDao().clearRoutineExercises(routineId)
                db.gymDao().deleteRoutine(routineId)
            }
        }
    }

    /** Guarda el plan completo del asistente: una rutina por día. */
    fun savePlan(context: Context, days: List<Pair<String, List<RoutineExercise>>>) {
        val db = StepDatabase.get(context.applicationContext)
        val gym = db.gymDao()
        scope.launch {
            db.withTransaction {
                days.forEach { (dayName, exercises) ->
                    val id = gym.insertRoutine(Routine(name = dayName))
                    exercises.forEachIndexed { i, e ->
                        gym.insertRoutineExercise(e.copy(id = 0, routineId = id, ord = i))
                    }
                }
            }
        }
    }
}
