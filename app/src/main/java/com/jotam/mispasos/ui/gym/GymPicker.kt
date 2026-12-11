package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.CustomExercise
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.WorkoutSet
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Selector de ejercicio. La figura es ESTÁTICA: sirve para reconocer el
 * ejercicio, no para enseñar cómo se hace. Navegando se ven solo los más
 * usados (ExerciseCatalog.POPULAR) más los frecuentes del propio usuario y
 * sus personalizados; al escribir se busca en la biblioteca, y si no existe
 * se puede crear. Solo se ofrecen ejercicios con ilustración (v3.4): los
 * ids sin imagen siguen en LIBRARY para el historial, pero no se listan.
 */
@Composable
fun ExercisePickerDialog(
    onPick: (exercise: String, grp: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    val customs by gym.customExercises().collectAsStateWithLifecycle(initialValue = emptyList())
    val doneSets by produceState(initialValue = emptyList<WorkoutSet>()) {
        value = gym.allDoneSets()
    }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") } // "" = todos
    var homeOnly by remember { mutableStateOf(false) } // solo lo que se puede hacer en casa
    var editTarget by remember { mutableStateOf<CustomExercise?>(null) }
    var deleteTarget by remember { mutableStateOf<CustomExercise?>(null) }

    data class Entry(
        val exercise: String,
        val name: String,
        val grp: String,
        val custom: CustomExercise? = null
    )
    data class Header(val label: String, val color: Color)

    // Lo que más ha registrado ESTE usuario, para tenerlo a un toque
    // (solo ejercicios con ilustración o propios; los demás ya no se ofrecen)
    val frequents = remember(doneSets) {
        doneSets.groupingBy { it.exercise }.eachCount()
            .entries.sortedByDescending { it.value }
            .map { it.key }
            .filter { it.startsWith("c:") || hasExerciseImage(it) }
            .take(6)
    }

    // "En casa": peso corporal y banda elástica (los propios siempre se ven)
    val homeIds = remember { ExerciseCatalog.HOME_BODY + ExerciseCatalog.HOME_BAND }

    val rows: List<Any> = remember(customs, query, group, homeOnly, locale, frequents) {
        val q = query.trim().lowercase(locale)
        val customEntries = customs.map { c: CustomExercise ->
            Entry("c:" + c.name, c.name, c.grp, c)
        }
        if (q.isNotEmpty()) {
            // Buscando se ve toda la biblioteca CON ilustración (los ids sin
            // imagen quedaron fuera del selector desde v3.4)
            val catalog = ExerciseCatalog.LIBRARY
                .filter { hasExerciseImage(it.id) && (!homeOnly || it.id in homeIds) }
                .map { Entry(it.id, ExerciseCatalog.nameOf(it.id, locale), it.group) }
            (catalog + customEntries)
                .filter { group.isEmpty() || it.grp == group }
                .filter { it.name.lowercase(locale).contains(q) }
                .sortedBy { it.name }
        } else {
            buildList {
                if (group.isEmpty() && !homeOnly && frequents.isNotEmpty()) {
                    add(
                        Header(
                            context.getString(R.string.freq_section),
                            Color.Unspecified
                        )
                    )
                    frequents.forEach { id ->
                        add(
                            Entry(
                                id,
                                ExerciseCatalog.nameOf(id, locale),
                                ExerciseCatalog.groupOf(id)
                            )
                        )
                    }
                }
                ExerciseCatalog.GROUPS.forEach { g ->
                    if (group.isNotEmpty() && g != group) return@forEach
                    val popular = ExerciseCatalog.POPULAR
                        .filter {
                            hasExerciseImage(it) && ExerciseCatalog.groupOf(it) == g &&
                                (!homeOnly || it in homeIds)
                        }
                        .map { Entry(it, ExerciseCatalog.nameOf(it, locale), g) }
                    val cust = customEntries.filter { it.grp == g }
                    if (popular.isEmpty() && cust.isEmpty()) return@forEach
                    add(Header(ExerciseCatalog.groupLabel(g, locale), ExerciseCatalog.groupColor(g)))
                    addAll(popular)
                    addAll(cust)
                }
            }
        }
    }

    // Editar un ejercicio propio (solo los creados por el usuario)
    editTarget?.let { c ->
        EditCustomDialog(
            custom = c,
            locale = locale,
            onSave = { newName, newGrp ->
                scope.launch {
                    gym.updateCustomExercise(c.id, newName, newGrp)
                    gym.remapSetExercise("c:" + c.name, "c:$newName", newGrp)
                    gym.remapRoutineExercise("c:" + c.name, "c:$newName", newGrp)
                }
                editTarget = null
            },
            onDismiss = { editTarget = null }
        )
    }

    // Eliminar un ejercicio propio (el historial se conserva)
    deleteTarget?.let { c ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_custom_title)) },
            text = { Text(stringResource(R.string.delete_custom_confirm, c.name)) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { gym.deleteCustomExercise(c.id) }
                    deleteTarget = null
                }) { Text(stringResource(R.string.gym_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.choose_ex)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.search_ex)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    FilterChip(
                        selected = homeOnly,
                        onClick = { homeOnly = !homeOnly },
                        label = { Text(stringResource(R.string.filter_home)) },
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(6.dp))
                    FilterChip(
                        selected = group.isEmpty(),
                        onClick = { group = "" },
                        label = { Text(stringResource(R.string.all_groups)) },
                        shape = CircleShape
                    )
                    ExerciseCatalog.GROUPS.forEach { g ->
                        Spacer(Modifier.width(6.dp))
                        FilterChip(
                            selected = group == g,
                            onClick = { group = if (group == g) "" else g },
                            label = { Text(ExerciseCatalog.groupLabel(g, locale)) },
                            shape = CircleShape
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.height(360.dp)) {
                    items(rows.size) { i ->
                        when (val r = rows[i]) {
                            is Header -> Text(
                                r.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (r.color == Color.Unspecified) {
                                    MaterialTheme.colorScheme.primary
                                } else r.color,
                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                            )
                            is Entry -> Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onPick(r.exercise, r.grp) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExercisePicto(exercise = r.exercise, size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(r.name, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        ExerciseCatalog.groupLabel(r.grp, locale) +
                                            if (r.custom != null) {
                                                "  ·  " + stringResource(R.string.custom_tag)
                                            } else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                // Editar/eliminar: solo los ejercicios propios
                                if (r.custom != null) {
                                    IconButton(onClick = { editTarget = r.custom }) {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = stringResource(R.string.gym_edit),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(onClick = { deleteTarget = r.custom }) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = stringResource(R.string.gym_delete),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (query.isBlank()) {
                        item {
                            Text(
                                stringResource(R.string.search_more_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }
                    }
                    if (query.isNotBlank() &&
                        rows.filterIsInstance<Entry>()
                            .none { it.name.equals(query.trim(), ignoreCase = true) }
                    ) {
                        item {
                            val newName = query.trim()
                            val newGrp = group.ifEmpty { "Otro" }
                            Text(
                                stringResource(R.string.create_x, newName),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch {
                                            gym.insertCustomExercise(
                                                CustomExercise(name = newName, grp = newGrp)
                                            )
                                        }
                                        onPick("c:$newName", newGrp)
                                    }
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/** Edición de un ejercicio propio: nombre y grupo muscular. */
@Composable
private fun EditCustomDialog(
    custom: CustomExercise,
    locale: Locale,
    onSave: (name: String, grp: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(custom.name) }
    var grp by remember { mutableStateOf(custom.grp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_custom_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.routine_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    ExerciseCatalog.GROUPS.forEach { g ->
                        FilterChip(
                            selected = grp == g,
                            onClick = { grp = g },
                            label = { Text(ExerciseCatalog.groupLabel(g, locale)) },
                            shape = CircleShape
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), grp) },
                enabled = name.isNotBlank()
            ) { Text(stringResource(R.string.save_lbl)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
