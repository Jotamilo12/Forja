package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.Workout
import com.jotam.mispasos.data.WorkoutSet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

/** "1 h 12 min", "45 min" o "38 s", como en la web. */
fun fmtDuration(totalSec: Long): String {
    val s = totalSec.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    return when {
        h > 0 -> "$h h $m min"
        m > 0 -> "$m min"
        else -> "$s s"
    }
}

fun fmtKg(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toLong().toString() else kg.toString()

/*
 * Sobrecarga progresiva por doble progresión (hipertrofia, rango 8–12):
 * se mira la última sesión del ejercicio y se aconseja según las reps.
 *  - 12+ en todas las series → subir peso (2,5 kg; 5 kg en pierna/glúteo),
 *    aceptando que las reps bajen a ~8.
 *  - alguna serie por debajo de 8 → mantener el peso hasta dominarlo.
 *  - entre 8 y 11 → mantener el peso y sumar repeticiones.
 */
private const val OL_RAISE = 0
private const val OL_ADD_REPS = 1
private const val OL_MASTER = 2
private const val OL_BW_HARDER = 3

private data class Overload(val kind: Int, val kg: Double)

/** Lo que se sabe de un ejercicio al empezarlo: null mientras se consulta. */
private data class ExerciseHistory(val prevMax: Double, val overload: Overload?)

private fun overloadFor(history: List<WorkoutSet>, grp: String, exercise: String): Overload? {
    val lastDay = history.maxOfOrNull { it.day } ?: return null
    val last = history.filter { it.day == lastDay && it.reps > 0 && it.kg > 0 }
    if (last.isEmpty()) return null
    val kg = last.maxOf { it.kg }
    val minReps = last.minOf { it.reps }
    val inc = if (grp == "Piernas" || grp == "Glúteos") 5.0 else 2.5
    return when {
        // En peso corporal no se "sube el peso": se sube de variante o de reps.
        minReps >= 12 && ExerciseCatalog.isBodyweight(exercise) -> Overload(OL_BW_HARDER, kg)
        minReps >= 12 -> Overload(OL_RAISE, kg + inc)
        minReps < 8 -> Overload(OL_MASTER, kg)
        else -> Overload(OL_ADD_REPS, kg)
    }
}

@Composable
fun GymScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }

    val active by gym.activeWorkout().collectAsStateWithLifecycle(initialValue = null)
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var showWizard by rememberSaveable { mutableStateOf(false) }
    var prResult by remember { mutableStateOf<List<Pair<String, Double>>?>(null) }

    prResult?.let { prs ->
        AlertDialog(
            onDismissRequest = { prResult = null },
            title = { Text(stringResource(R.string.new_pr_title)) },
            text = {
                Column {
                    prs.forEach { (ex, kg) ->
                        Text(
                            "🏆 " + ExerciseCatalog.nameOf(ex, locale) + " — " + fmtKg(kg) + " kg",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { prResult = null }) { Text(stringResource(R.string.celebrate_button)) }
            }
        )
    }

    if (showWizard) {
        WizardScreen(
            contentPadding,
            onClose = { showWizard = false },
            // Tras agregar el plan, aterriza en Entrenar, que es donde viven
            // ahora las rutinas
            onPlanAdded = { showWizard = false; subTab = 0 }
        )
        return
    }

    val activeWorkout = active
    if (activeWorkout != null) {
        ActiveWorkoutScreen(
            contentPadding = contentPadding,
            workout = activeWorkout,
            onFinished = { prs ->
                if (prs.isNotEmpty()) prResult = prs
                subTab = 1   // Historial
            }
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                stringResource(R.string.gym_what_today),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }

        // Tres pestañas, no cuatro: "Rutinas" desapareció porque enseñaba lo
        // mismo que Entrenar. Entrenar = qué hago hoy, Historial = qué hice,
        // Progreso = cómo voy.
        val tabs = listOf(
            stringResource(R.string.gym_train),
            stringResource(R.string.gym_history),
            stringResource(R.string.gym_progress)
        )
        TabRow(selectedTabIndex = subTab) {
            tabs.forEachIndexed { i, label ->
                Tab(
                    selected = subTab == i,
                    onClick = { subTab = i },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            when (subTab) {
                0 -> TrainTab(nf = nf, onStartWizard = { showWizard = true })
                1 -> HistoryTab(locale = locale, nf = nf)
                else -> ProgressTab(locale = locale, nf = nf)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TrainTab(nf: NumberFormat, onStartWizard: () -> Unit) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    val workouts by gym.finishedWorkouts().collectAsStateWithLifecycle(initialValue = emptyList())
    val doneSets by produceState(initialValue = emptyList<WorkoutSet>(), workouts) {
        value = gym.allDoneSets()
    }

    // Estadísticas de la semana (lunes a hoy)
    val weekStart = remember { LocalDate.now().with(java.time.DayOfWeek.MONDAY).toEpochDay() }
    val weekSets = doneSets.filter { it.day >= weekStart }
    val weekWorkoutIds = weekSets.map { it.workoutId }.toSet()
    val weekVolume = weekSets.sumOf { it.kg * it.reps }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GymStat(nf.format(weekWorkoutIds.size), stringResource(R.string.workouts_unit))
                GymStat(nf.format(weekVolume.toLong()), stringResource(R.string.kg_moved))
                GymStat(nf.format(weekSets.size), stringResource(R.string.sets_unit))
            }
            volumeEquivalent(weekVolume, weekStart, locale)?.let { eq ->
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.vol_equiv_week, eq),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Las rutinas viven AQUÍ y en ningún otro sitio: la sección se encarga
    // tanto de la lista como de crear la primera.
    Spacer(Modifier.height(20.dp))
    RoutinesSection(locale = locale, onStartWizard = onStartWizard)

    // Entrenar sin rutina es la excepción, no lo primero que se ve.
    Spacer(Modifier.height(20.dp))
    OutlinedButton(
        onClick = {
            GymActions.startEmptyWorkout(context, context.getString(R.string.workout_default))
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Outlined.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.start_empty))
    }
}

@Composable
private fun GymStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ActiveWorkoutScreen(
    contentPadding: PaddingValues,
    workout: Workout,
    onFinished: (prs: List<Pair<String, Double>>) -> Unit
) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }

    val sets by remember(workout.id) { gym.setsForWorkout(workout.id) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val elapsed by produceState(initialValue = 0L, workout.id) {
        while (true) {
            value = (System.currentTimeMillis() - workout.startAt) / 1000
            delay(1_000)
        }
    }
    val volume = sets.filter { it.done }.sumOf { it.kg * it.reps }
    val grouped = sets.groupBy { it.exercise }

    // La rutina de la que salió este entreno (el entreno guarda su nombre)
    val routines by gym.routines().collectAsStateWithLifecycle(initialValue = emptyList())
    val sameNameRoutine = routines.firstOrNull { it.name == workout.name }

    var showPicker by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }

    if (showPicker) {
        ExercisePickerDialog(
            onPick = { exercise, grp ->
                showPicker = false
                scope.launch {
                    val today = LocalDate.now().toEpochDay()
                    val baseOrd = (sets.maxOfOrNull { it.ord / 1000 } ?: -1) + 1
                    val prev = gym.doneSetsForExercise(exercise)
                    val lastKg =
                        GymActions.startingKg(context, exercise, prev.lastOrNull()?.kg ?: 0.0)
                    // Sin historial, 10 reps (como al abrir una rutina): con 0
                    // el botón "Serie hecha" nacía deshabilitado.
                    val lastReps = prev.lastOrNull()?.reps?.takeIf { it > 0 }
                        ?: GymActions.DEFAULT_REPS
                    repeat(3) { s ->
                        gym.insertSet(
                            WorkoutSet(
                                workoutId = workout.id, day = today, exercise = exercise,
                                grp = grp, kg = lastKg, reps = lastReps, done = false,
                                ord = baseOrd * 1000 + s
                            )
                        )
                    }
                }
            },
            onDismiss = { showPicker = false }
        )
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(stringResource(R.string.discard_confirm)) },
            confirmButton = {
                Button(onClick = {
                    confirmDiscard = false
                    GymActions.discardWorkout(context, workout.id)
                }) { Text(stringResource(R.string.gym_discard)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            workout.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                fmtDuration(elapsed) + "  ·  " +
                    stringResource(R.string.vol_suffix, nf.format(volume.toLong())),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        volumeEquivalent(volume, workout.id, locale)?.let { eq ->
            Text(
                stringResource(R.string.vol_equiv, eq),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(Modifier.height(16.dp))
        if (grouped.isEmpty()) {
            Text(
                stringResource(R.string.add_first_ex),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            // Rescate: si el entreno se abrió desde una rutina y quedó vacío,
            // se pueden volver a cargar sus ejercicios sin perder el tiempo ya
            // contado.
            sameNameRoutine?.let { r ->
                Button(
                    onClick = { GymActions.loadRoutineInto(context, workout.id, r.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.load_routine, r.name)) }
                Spacer(Modifier.height(12.dp))
            }
        }

        grouped.forEach { (exercise, exSets) ->
            ExerciseCard(exercise = exercise, exSets = exSets, workoutId = workout.id, locale = locale)
            Spacer(Modifier.height(12.dp))
        }

        OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.add_exercise))
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { confirmDiscard = true }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.gym_discard))
            }
            Button(
                onClick = {
                    // PRs (mejor serie hecha vs. máximo histórico) y cierre del
                    // entreno: fuera de la composición, porque al cerrarlo esta
                    // pantalla desaparece y se llevaba por delante el aviso.
                    GymActions.finishWorkout(context, workout.id) { prs -> onFinished(prs) }
                },
                enabled = sets.any { it.done },
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.finish_workout), textAlign = TextAlign.Center) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ExerciseCard(
    exercise: String,
    exSets: List<WorkoutSet>,
    workoutId: Long,
    locale: Locale
) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()
    val grp = exSets.first().grp

    // Historial del ejercicio: máximo anterior y consejo de sobrecarga. Se
    // resuelven juntos para saber si ya terminó de cargar y poder distinguir
    // "sin historial" (primer día del plan) de "todavía cargando".
    val history by produceState<ExerciseHistory?>(initialValue = null, exercise) {
        val done = gym.doneSetsForExercise(exercise)
        value = ExerciseHistory(
            prevMax = done.maxOfOrNull { it.kg } ?: 0.0,
            overload = overloadFor(done, grp, exercise)
        )
    }
    val prevMax = history?.prevMax ?: 0.0
    val overload = history?.overload

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExercisePicto(exercise = exercise, size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        ExerciseCatalog.nameOf(exercise, locale),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        ExerciseCatalog.groupLabel(grp, locale) +
                            if (prevMax > 0) "  ·  " + stringResource(R.string.prev_max, fmtKg(prevMax)) else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    scope.launch { gym.deleteExerciseSets(workoutId, exercise) }
                }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.gym_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            // Consejo de sobrecarga progresiva según la última sesión
            overload?.let { tip ->
                val color = when (tip.kind) {
                    OL_RAISE, OL_BW_HARDER -> MaterialTheme.colorScheme.primary
                    OL_MASTER -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.tertiary
                }
                val msg = when (tip.kind) {
                    OL_RAISE -> stringResource(R.string.ol_raise, fmtKg(tip.kg))
                    OL_BW_HARDER -> stringResource(R.string.ol_bw_harder)
                    OL_MASTER -> stringResource(R.string.ol_master, fmtKg(tip.kg))
                    else -> stringResource(R.string.ol_reps, fmtKg(tip.kg))
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            // Primera vez con este ejercicio: no hay con qué comparar, así que
            // se explica el objetivo en vez de dejar la tarjeta muda.
            if (history != null && overload == null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.first_time_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            // Una sola serie "activa" a la vez: las hechas quedan compactas
            // (tocarlas las reabre) y las pendientes esperan su turno.
            val activeId = exSets.firstOrNull { !it.done }?.id
            exSets.forEachIndexed { i, set ->
                if (set.id == activeId) {
                    ActiveSetEditor(set = set, index = i + 1)
                } else {
                    CompactSetRow(set = set, index = i + 1)
                }
            }
            TextButton(onClick = {
                scope.launch {
                    val last = exSets.last()
                    gym.insertSet(
                        WorkoutSet(
                            workoutId = workoutId, day = last.day, exercise = exercise,
                            grp = grp, kg = last.kg, reps = last.reps, done = false,
                            ord = last.ord + 1
                        )
                    )
                }
            }) { Text(stringResource(R.string.add_set)) }
        }
    }
}

/** "60 kg × 10", "× 12" si no hay peso, o "—" si aún no tiene datos. */
private fun fmtSetSummary(kg: Double, reps: Int): String = when {
    kg > 0 && reps > 0 -> fmtKg(kg) + " kg × " + reps
    reps > 0 -> "× $reps"
    else -> "—"
}

/**
 * Serie ya hecha (tocarla la reabre para corregirla) o pendiente de turno
 * (se puede quitar con la X para ajustar cuántas series se harán).
 */
@Composable
private fun CompactSetRow(set: WorkoutSet, index: Int) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = set.done) {
                scope.launch { gym.updateSet(set.id, set.kg, set.reps, false) }
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "$index",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(26.dp)
        )
        if (set.done) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                Icons.Outlined.Circle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            fmtSetSummary(set.kg, set.reps),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (set.done) FontWeight.SemiBold else FontWeight.Normal,
            color = if (set.done) {
                MaterialTheme.colorScheme.onSurface
            } else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (!set.done) {
            IconButton(onClick = { scope.launch { gym.deleteSet(set.id) } }) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = stringResource(R.string.gym_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * La serie que toca ahora: peso y reps con botones grandes de −/+
 * (2,5 kg y 1 rep por toque; el número también se puede escribir) y un
 * botón "Serie hecha". Viene precargada con la última sesión, así que lo
 * normal es solo confirmar.
 */
@Composable
private fun ActiveSetEditor(set: WorkoutSet, index: Int) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()

    // Peso corporal: si el ejercicio te levanta a ti y no apuntas lastre, el
    // peso NO es cero — eres tú. Se propone ya escrito para poder subirlo con
    // el +2,5 si entrenas con chaleco o disco.
    val bodyLoad = remember(set.exercise) {
        ExerciseCatalog.bodyweightLoad(set.exercise, GymActions.bodyKg(context))
    }

    var kgText by remember(set.id) {
        mutableStateOf(
            when {
                set.kg > 0 -> fmtKg(set.kg)
                bodyLoad != null -> fmtKg(bodyLoad)
                else -> ""
            }
        )
    }
    var repsText by remember(set.id) {
        mutableStateOf(if (set.reps > 0) set.reps.toString() else "")
    }

    fun push(done: Boolean) {
        val typed = kgText.replace(',', '.').toDoubleOrNull() ?: 0.0
        scope.launch {
            gym.updateSet(
                set.id,
                if (typed <= 0 && bodyLoad != null) bodyLoad else typed,
                repsText.toIntOrNull() ?: 0,
                done
            )
        }
    }

    fun bumpKg(delta: Double) {
        val v = ((kgText.replace(',', '.').toDoubleOrNull() ?: 0.0) + delta)
            .coerceAtLeast(0.0)
        kgText = if (v > 0) fmtKg(v) else ""
        push(false)
    }

    fun bumpReps(delta: Int) {
        val v = ((repsText.toIntOrNull() ?: 0) + delta).coerceAtLeast(0)
        repsText = if (v > 0) v.toString() else ""
        push(false)
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            stringResource(R.string.set_now, index),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1.15f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.kg_lbl),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { bumpKg(-2.5) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "−2,5 kg")
                    }
                    OutlinedTextField(
                        value = kgText,
                        onValueChange = { v ->
                            kgText = v.filter { it.isDigit() || it == '.' || it == ',' }.take(6)
                            push(false)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium
                            .copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                    )
                    FilledTonalIconButton(onClick = { bumpKg(2.5) }) {
                        Icon(Icons.Filled.Add, contentDescription = "+2,5 kg")
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.reps_lbl),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { bumpReps(-1) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "−1")
                    }
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { v ->
                            repsText = v.filter { it.isDigit() }.take(4)
                            push(false)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium
                            .copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                    )
                    FilledTonalIconButton(onClick = { bumpReps(1) }) {
                        Icon(Icons.Filled.Add, contentDescription = "+1")
                    }
                }
            }
        }
        if (bodyLoad != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.bw_caption, fmtKg(bodyLoad)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (ExerciseCatalog.isBodyweight(set.exercise)) {
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.bw_no_weight),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { push(true) },
            enabled = (repsText.toIntOrNull() ?: 0) > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.set_done_btn), fontWeight = FontWeight.Bold)
        }
    }
}
