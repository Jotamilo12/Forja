package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.Workout
import com.jotam.mispasos.data.WorkoutSet
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun HistoryTab(locale: Locale, nf: NumberFormat) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }
    val scope = rememberCoroutineScope()
    val dateFmt = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }

    val workouts by gym.finishedWorkouts().collectAsStateWithLifecycle(initialValue = emptyList())
    val doneSets by produceState(initialValue = emptyList<WorkoutSet>(), workouts) {
        value = gym.allDoneSets()
    }
    val setsByWorkout = doneSets.groupBy { it.workoutId }

    var deleteTarget by remember { mutableStateOf<Workout?>(null) }

    deleteTarget?.let { w ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_workout_confirm)) },
            confirmButton = {
                Button(onClick = {
                    deleteTarget = null
                    scope.launch {
                        gym.deleteSetsFor(w.id)
                        gym.deleteWorkout(w.id)
                    }
                }) { Text(stringResource(R.string.gym_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (workouts.isEmpty()) {
        Text(
            stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    workouts.forEach { w ->
        val sets = setsByWorkout[w.id].orEmpty()
        val volume = sets.sumOf { it.kg * it.reps }
        val date = Instant.ofEpochMilli(w.startAt).atZone(ZoneId.systemDefault()).toLocalDate()
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            w.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            date.format(dateFmt) + "  ·  " +
                                fmtDuration((w.endAt - w.startAt) / 1000),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { deleteTarget = w }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.gym_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.vol_suffix, nf.format(volume.toLong())) + "  ·  " +
                        stringResource(R.string.series_count, sets.size),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                volumeEquivalent(volume, w.id, locale)?.let { eq ->
                    Text(
                        stringResource(R.string.vol_equiv, eq),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.height(6.dp))
                sets.groupBy { it.exercise }.forEach { (exercise, exSets) ->
                    val best = exSets.maxByOrNull { it.kg }
                    Text(
                        ExerciseCatalog.nameOf(exercise, locale) + " — " +
                            stringResource(R.string.series_count, exSets.size) +
                            if (best != null && best.kg > 0) {
                                "  ·  " + fmtKg(best.kg) + " kg × " + best.reps
                            } else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
