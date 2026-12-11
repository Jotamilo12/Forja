package com.jotam.mispasos.ui.gym

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.Routine
import com.jotam.mispasos.data.RoutineExercise
import com.jotam.mispasos.data.StepDatabase
import java.util.Locale

/**
 * Todo lo de las rutinas, en un solo sitio (v3.21).
 *
 * Antes vivían a medias en dos pestañas: la lista "Mis rutinas" de Entrenar
 * (nombre + Empezar) y una pestaña "Rutinas" con OTRA lista, la misma rutina
 * con otros botones. Era muy fácil perderse: dos sitios, dos aspectos, y
 * "editar" solo en uno. Ahora hay una lista única, dentro de Entrenar, donde
 * cada tarjeta se abre para enseñar sus ejercicios y sus acciones.
 */
@Composable
fun RoutinesSection(locale: Locale, onStartWizard: () -> Unit) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }

    val routines by gym.routines().collectAsStateWithLifecycle(initialValue = emptyList())
    val allExercises by gym.allRoutineExercises()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var editing by remember { mutableStateOf<Routine?>(null) }
    var creating by remember { mutableStateOf(false) }

    if (creating || editing != null) {
        RoutineEditorDialog(
            routine = editing,
            locale = locale,
            onDismiss = { creating = false; editing = null }
        )
    }

    // Todavía sin rutinas: una sola tarjeta con los dos caminos posibles.
    if (routines.isEmpty()) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.start_here_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.start_here_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onStartWizard, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.wizard_card))
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { creating = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.create_routine)) }
            }
        }
        return
    }

    Text(
        stringResource(R.string.my_routines),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        stringResource(R.string.my_routines_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    routines.forEach { routine ->
        val exs = allExercises.filter { it.routineId == routine.id }
        // key() ata el estado (abierta/animándose) a la rutina, no a su
        // posición: al borrar una, las de abajo no heredan su estado.
        key(routine.id) {
            RemovableRoutine(routine) { deleteButton ->
                Column {
                    RoutineCard(
                        routine = routine,
                        exercises = exs,
                        locale = locale,
                        onEdit = { editing = routine },
                        deleteButton = deleteButton
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }

    Spacer(Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalButton(onClick = { creating = true }) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.create_routine))
        }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(onClick = onStartWizard) {
            Text(stringResource(R.string.suggested_plan))
        }
    }
}

/**
 * Una rutina: cerrada enseña lo justo para decidir (nombre, músculos, cuánto
 * trabajo) y el botón de Empezar; abierta, sus ejercicios y las acciones que
 * casi nunca se usan (editar y eliminar), que así no estorban ni se tocan sin
 * querer.
 */
@Composable
private fun RoutineCard(
    routine: Routine,
    exercises: List<RoutineExercise>,
    locale: Locale,
    onEdit: () -> Unit,
    deleteButton: @Composable () -> Unit
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MuscleImage(groups = exercises.map { it.grp }.toSet(), size = 44.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        routine.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        stringResource(
                            R.string.routine_summary,
                            exercises.size,
                            exercises.sumOf { it.targetSets }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = {
                    GymActions.startFromRoutine(context, routine.id, routine.name)
                }) { Text(stringResource(R.string.gym_start)) }
                Icon(
                    if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.see_exercises),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (open) {
                Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp)) {
                    exercises.forEach { e ->
                        Row(
                            Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExercisePicto(exercise = e.exercise, size = 30.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                ExerciseCatalog.nameOf(e.exercise, locale),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                stringResource(R.string.series_count, e.targetSets),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = onEdit) {
                            Text(stringResource(R.string.gym_edit))
                        }
                        Spacer(Modifier.weight(1f))
                        deleteButton()
                    }
                }
            }
        }
    }
}

/** La tarjeta se va deslizando y luego el hueco se cierra. */
private const val SLIDE_MS = 240
private const val COLLAPSE_MS = 180
private const val REMOVE_MS = SLIDE_MS + COLLAPSE_MS

/**
 * Envuelve la tarjeta de una rutina para poder eliminarla: pone la papelera
 * (que el contenido coloca donde quiera), su confirmación, y la animación de
 * salida. Vive aquí para que las dos listas ("Mis rutinas" de Entrenar y la
 * pestaña Rutinas) se borren igual: la rutina desaparece pero el historial de
 * entrenos se queda.
 */
@Composable
internal fun RemovableRoutine(
    routine: Routine,
    content: @Composable (deleteButton: @Composable () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.delete_routine)) },
            text = { Text(stringResource(R.string.delete_routine_confirm, routine.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    removing = true
                    // El borrado real espera a que acabe la animación, pero la
                    // espera corre en GymActions: si te sales de la pantalla a
                    // media animación la rutina se borra igualmente.
                    GymActions.deleteRoutine(context, routine.id, REMOVE_MS.toLong())
                }) { Text(stringResource(R.string.gym_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    AnimatedVisibility(
        visible = !removing,
        exit = slideOutHorizontally(
            animationSpec = tween(SLIDE_MS, easing = FastOutLinearInEasing),
            targetOffsetX = { width -> width }
        ) + fadeOut(animationSpec = tween(SLIDE_MS)) +
            shrinkVertically(
                animationSpec = tween(COLLAPSE_MS, delayMillis = SLIDE_MS),
                shrinkTowards = Alignment.Top
            )
    ) {
        content {
            IconButton(onClick = { confirm = true }) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.delete_routine),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private data class EditorEntry(val exercise: String, val grp: String, var sets: Int)

@Composable
internal fun RoutineEditorDialog(
    routine: Routine?,
    locale: Locale,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }

    var name by remember { mutableStateOf(routine?.name ?: "") }
    val entries = remember { mutableStateListOf<EditorEntry>() }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(routine?.id) {
        entries.clear()
        routine?.let { r ->
            gym.exercisesForRoutine(r.id).forEach {
                entries.add(EditorEntry(it.exercise, it.grp, it.targetSets))
            }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            onPick = { exercise, grp ->
                if (entries.none { it.exercise == exercise }) {
                    entries.add(EditorEntry(exercise, grp, 3))
                }
                showPicker = false
            },
            onDismiss = { showPicker = false }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (routine == null) R.string.new_routine else R.string.edit_routine
                )
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.routine_name)) },
                    placeholder = { Text(stringResource(R.string.routine_name_ph)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                entries.forEachIndexed { i, entry ->
                    Row(
                        Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            ExerciseCatalog.nameOf(entry.exercise, locale),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        IconButton(onClick = {
                            if (entry.sets > 1) entries[i] = entry.copy(sets = entry.sets - 1)
                        }) {
                            Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            stringResource(R.string.series_count, entry.sets),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = {
                            if (entry.sets < 10) entries[i] = entry.copy(sets = entry.sets + 1)
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { entries.removeAt(i) }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.gym_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { showPicker = true }) {
                    Text(stringResource(R.string.add_exercise))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // El diálogo se cierra en el acto, así que guardar desde su
                    // propio scope dejaba rutinas a medio escribir (o vacías).
                    GymActions.saveRoutine(
                        context = context,
                        routineId = routine?.id,
                        name = name.trim(),
                        exercises = entries.map { e ->
                            RoutineExercise(
                                routineId = 0, exercise = e.exercise, grp = e.grp,
                                targetSets = e.sets, ord = 0
                            )
                        }
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && entries.isNotEmpty()
            ) { Text(stringResource(R.string.save_routine)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
