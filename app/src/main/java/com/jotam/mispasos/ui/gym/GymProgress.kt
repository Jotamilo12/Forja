package com.jotam.mispasos.ui.gym

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.WorkoutSet
import com.jotam.mispasos.ui.components.BarChart
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun ProgressTab(locale: Locale, nf: NumberFormat) {
    val context = LocalContext.current
    val gym = remember { StepDatabase.get(context).gymDao() }

    val workouts by gym.finishedWorkouts().collectAsStateWithLifecycle(initialValue = emptyList())
    val doneSets by produceState(initialValue = emptyList<WorkoutSet>(), workouts) {
        value = gym.allDoneSets()
    }

    if (doneSets.isEmpty()) {
        Text(
            stringResource(R.string.gym_reports_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        OverloadCard()
        return
    }

    // Totales generales
    val totalVolume = doneSets.sumOf { it.kg * it.reps }
    val totalTime = workouts.sumOf { (it.endAt - it.startAt) / 1000 }
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            ProgressStat(nf.format(workouts.size), stringResource(R.string.workouts_unit))
            ProgressStat(nf.format(totalVolume.toLong()), stringResource(R.string.kg_moved))
            ProgressStat(fmtDuration(totalTime), stringResource(R.string.time_in_gym))
        }
    }

    // ---- Por ejercicio ----
    Spacer(Modifier.height(20.dp))
    Text(
        stringResource(R.string.by_exercise),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(Modifier.height(8.dp))

    val exercisesWithData = remember(doneSets, locale) {
        doneSets.groupBy { it.exercise }.keys
            .sortedBy { ExerciseCatalog.nameOf(it, locale) }
    }
    var selectedExercise by rememberSaveable { mutableStateOf("") }
    if (selectedExercise.isEmpty() || selectedExercise !in exercisesWithData) {
        selectedExercise = exercisesWithData.first()
    }
    var menuOpen by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { menuOpen = true }) {
            Text(ExerciseCatalog.nameOf(selectedExercise, locale))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            exercisesWithData.forEach { ex ->
                DropdownMenuItem(
                    text = { Text(ExerciseCatalog.nameOf(ex, locale)) },
                    onClick = {
                        selectedExercise = ex
                        menuOpen = false
                    }
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    val dayFmt = remember(locale) { DateTimeFormatter.ofPattern("d/M", locale) }
    // Máximo por sesión (día), en orden cronológico; últimas 12 sesiones
    val sessions = remember(doneSets, selectedExercise) {
        doneSets.filter { it.exercise == selectedExercise }
            .groupBy { it.day }
            .toSortedMap()
            .map { (day, sets) ->
                Triple(day, sets.maxOf { it.kg }, sets.maxOf { ExerciseCatalog.e1rm(it.kg, it.reps) })
            }
            .takeLast(12)
    }
    var selectedBar by remember(selectedExercise) { mutableStateOf<Int?>(null) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(
                stringResource(R.string.chart_max),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            BarChart(
                values = sessions.map { it.second.roundToLong() },
                labels = sessions.map { LocalDate.ofEpochDay(it.first).format(dayFmt) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                highlightIndex = sessions.lastIndex,
                selectedIndex = selectedBar,
                bubbleTexts = sessions.map { fmtKg(it.second) + " kg" },
                onBarTap = { i -> selectedBar = if (selectedBar == i) null else i }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    val maxKg = sessions.maxOf { it.second }
    val best1rm = sessions.maxOf { it.third }
    val first = sessions.first().second
    val improvement =
        if (first > 0) ((sessions.last().second - first) / first * 100).roundToLong() else 0L
    Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
        ProgressStat(fmtKg(maxKg) + " kg", stringResource(R.string.max_lbl))
        ProgressStat(fmtKg(best1rm) + " kg", stringResource(R.string.best_1rm))
        ProgressStat(nf.format(sessions.size), stringResource(R.string.sessions_lbl))
        ProgressStat(
            (if (improvement >= 0) "+" else "") + improvement + " %",
            stringResource(R.string.improvement)
        )
    }

    // ---- Por grupo muscular ----
    Spacer(Modifier.height(20.dp))
    Text(
        stringResource(R.string.by_group),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(Modifier.height(8.dp))

    var range by rememberSaveable { mutableIntStateOf(30) } // 30, 90, 0 = todo
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        listOf(
            30 to stringResource(R.string.d30),
            90 to stringResource(R.string.d90),
            0 to stringResource(R.string.all_time)
        ).forEach { (days, label) ->
            FilterChip(
                selected = range == days,
                onClick = { range = days },
                label = { Text(label) },
                shape = CircleShape
            )
            Spacer(Modifier.width(6.dp))
        }
    }
    Spacer(Modifier.height(10.dp))

    val cutoff = if (range == 0) 0L else LocalDate.now().toEpochDay() - range
    val groupStats = remember(doneSets, range) {
        doneSets.filter { it.day >= cutoff }
            .groupBy { it.grp }
            .map { (grp, sets) ->
                Triple(grp, sets.sumOf { it.kg * it.reps }, sets.size)
            }
            .sortedByDescending { it.second }
    }
    val maxVol = groupStats.maxOfOrNull { it.second } ?: 1.0

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            if (groupStats.isEmpty()) {
                Text(
                    stringResource(R.string.no_sets_range),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            groupStats.forEach { (grp, vol, setCount) ->
                val color = ExerciseCatalog.groupColor(grp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        ExerciseCatalog.groupLabel(grp, locale),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        nf.format(vol.toLong()) + " kg  ·  " +
                            stringResource(R.string.series_count, setCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((vol / maxVol).toFloat().coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .background(color, CircleShape)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    OverloadCard()
}

/**
 * Qué es la sobrecarga progresiva y cómo la aplica FORJA. Vive en Progreso y
 * plegada (v3.21): antes ocupaba media pantalla de Entrenar CADA vez que se
 * abría el gimnasio, y es una explicación que se lee una vez. El consejo que
 * de verdad hace falta a diario sale en cada ejercicio durante el entreno.
 */
@Composable
private fun OverloadCard() {
    var open by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.overload_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!open) {
                        Text(
                            stringResource(R.string.overload_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Icon(
                    if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (open) {
                Text(
                    stringResource(R.string.overload_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ProgressStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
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
