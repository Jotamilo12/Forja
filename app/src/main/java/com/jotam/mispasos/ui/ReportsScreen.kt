package com.jotam.mispasos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.StepDao
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.countedDays
import com.jotam.mispasos.data.countedMonths
import com.jotam.mispasos.data.UserProfile
import com.jotam.mispasos.data.stepsToKcal
import com.jotam.mispasos.data.stepsToKm
import com.jotam.mispasos.ui.components.BarChart
import com.jotam.mispasos.ui.components.NeonProgressBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToLong

private data class ReportData(
    val values: List<Long>,          // pasos por barra
    val labels: List<String>,        // etiquetas del eje X
    val prefixes: List<String>,      // texto por barra ("Lun 6 jul", "14:00"…)
    val title: String,
    val highlight: Int?,
    val total: Long,
    val average: Long,
    val best: Long,
    val goalLine: Long?
)

// Hitos del recorrido total, en km
private val MILESTONES = listOf(
    10.0 to R.string.m_10,
    42.0 to R.string.m_42,
    100.0 to R.string.m_100,
    500.0 to R.string.m_500,
    1000.0 to R.string.m_1000,
    6371.0 to R.string.m_6371,
    40075.0 to R.string.m_40075
)

/** Convierte pasos a la métrica elegida: 0 pasos, 1 km, 2 kcal, 3 tiempo. */
private fun metricFormat(steps: Long, metric: Int, locale: Locale, profile: UserProfile): String {
    val nf = NumberFormat.getIntegerInstance(locale)
    return when (metric) {
        1 -> "%.2f km".format(locale, stepsToKm(steps, profile))
        2 -> nf.format(stepsToKcal(steps, profile).roundToLong()) + " kcal"
        3 -> (steps / 100).let { m -> if (m >= 60) "${m / 60} h ${m % 60} min" else "$m min" }
        else -> nf.format(steps)
    }
}

@Composable
fun ReportsScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember { Prefs.get(context) }
    val dao = remember { StepDatabase.get(context).dao() }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }

    var period by rememberSaveable { mutableIntStateOf(0) }   // 0 día, 1 semana, 2 mes, 3 año
    var offset by rememberSaveable { mutableIntStateOf(0) }   // 0 = actual, -1 = anterior…
    var metric by rememberSaveable { mutableIntStateOf(0) }   // 0 pasos, 1 km, 2 kcal, 3 tiempo
    var selectedBar by remember { mutableStateOf<Int?>(null) }
    var showAddWalk by remember { mutableStateOf(false) }

    // Hace que el reporte se refresque en vivo con cualquier cambio del
    // historial, no solo con los pasos de hoy: al anotar una caminata a mano
    // en un día pasado el reporte de ese día también tiene que recalcularse.
    val allSteps by remember { dao.totalAllFlow() }
        .collectAsStateWithLifecycle(initialValue = 0L)
    val goal by prefs.effectiveGoalFlow
        .collectAsStateWithLifecycle(initialValue = prefs.effectiveGoalSteps)
    // Perfil para métricas personalizadas (zancada y calorías)
    val profile by prefs.userProfileFlow
        .collectAsStateWithLifecycle(initialValue = prefs.userProfile)

    val todayEpoch = rememberTodayEpoch()
    val report by produceState<ReportData?>(
        null, period, offset, allSteps, goal, locale, todayEpoch
    ) {
        value = withContext(Dispatchers.IO) {
            loadReport(dao, period, offset, goal, locale, LocalDate.ofEpochDay(todayEpoch))
        }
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
            stringResource(R.string.reports_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        // Recorrido total con hitos (estilo "Al centro de la Tierra")
        JourneyCard(allSteps, locale, profile)
        Spacer(Modifier.height(16.dp))

        TabRow(selectedTabIndex = period) {
            listOf(
                R.string.period_day,
                R.string.period_week,
                R.string.period_month,
                R.string.period_year
            ).forEachIndexed { i, res ->
                Tab(
                    selected = period == i,
                    onClick = {
                        period = i
                        offset = 0
                        selectedBar = null
                    },
                    text = { Text(stringResource(res)) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { offset--; selectedBar = null }) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.prev_period)
                )
            }
            Text(
                text = report?.title ?: "",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = { offset++; selectedBar = null }, enabled = offset < 0) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.next_period)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                val readout = report?.let { r ->
                    selectedBar?.let { sel ->
                        r.prefixes.getOrNull(sel)?.let { p ->
                            p + " · " + metricFormat(r.values[sel], metric, locale, profile)
                        }
                    } ?: (stringResource(R.string.stat_total) + " · " +
                        metricFormat(r.total, metric, locale, profile))
                } ?: ""
                Text(
                    text = readout,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                val showGoal = metric == 0 && (period == 1 || period == 2)
                // Lo que TalkBack lee en cada barra: "Lun 6 jul: 8.200 pasos, meta cumplida"
                val stepsWord = stringResource(R.string.today_steps)
                val goalMet = stringResource(R.string.chart_goal_met)
                val barDescriptions = report?.let { r ->
                    r.values.mapIndexed { i, v ->
                        r.prefixes[i] + ": " + metricFormat(v, metric, locale, profile) +
                            (if (metric == 0) " $stepsWord" else "") +
                            (if (showGoal && v >= goal) ", $goalMet" else "")
                    }
                }
                BarChart(
                    values = report?.values ?: emptyList(),
                    labels = report?.labels ?: emptyList(),
                    highlightIndex = report?.highlight,
                    selectedIndex = selectedBar,
                    goalLine = if (showGoal) report?.goalLine else null,
                    goalLabel = if (showGoal) nf.format(goal) else null,
                    starOnGoal = showGoal,
                    bubbleTexts = report?.values?.map { metricFormat(it, metric, locale, profile) },
                    onBarTap = { selectedBar = if (selectedBar == it) null else it },
                    barDescriptions = barDescriptions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // Chips de métrica: Pasos · Distancia · Calorías · Tiempo
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                R.string.metric_steps,
                R.string.stat_distance,
                R.string.stat_calories,
                R.string.stat_active
            ).forEachIndexed { i, res ->
                FilterChip(
                    selected = metric == i,
                    onClick = { metric = i },
                    label = { Text(stringResource(res)) },
                    shape = CircleShape
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCell(
                label = stringResource(R.string.stat_total),
                value = metricFormat(report?.total ?: 0L, metric, locale, profile),
                modifier = Modifier.weight(1f)
            )
            StatCell(
                label = stringResource(R.string.stat_average),
                value = metricFormat(report?.average ?: 0L, metric, locale, profile),
                modifier = Modifier.weight(1f)
            )
            StatCell(
                label = stringResource(R.string.stat_best),
                value = metricFormat(report?.best ?: 0L, metric, locale, profile),
                modifier = Modifier.weight(1f)
            )
        }

        // Anotar a mano la caminata que el sensor no vio. En la pestaña Día se
        // aprovecha lo que ya estás mirando: el día del reporte y, si tocaste
        // una barra, esa hora como hora de inicio.
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = { showAddWalk = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(
                Icons.Outlined.AddCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(
                    if (period == 0) R.string.walk_add_here else R.string.add_walk_cta
                )
            )
        }
        if (period == 0) {
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.walk_pick_hour_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showAddWalk) {
        AddWalkSheet(
            initialDay = if (period == 0) todayEpoch + offset
                         else null,
            initialMin = if (period == 0) selectedBar?.let { it * 60 } else null
        ) { showAddWalk = false }
    }
}

@Composable
private fun JourneyCard(totalSteps: Long, locale: Locale, profile: UserProfile) {
    val totalKm = stepsToKm(totalSteps, profile)
    val next = MILESTONES.firstOrNull { it.first > totalKm } ?: MILESTONES.last()
    val remaining = (next.first - totalKm).coerceAtLeast(0.0)
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.RocketLaunch,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(next.second),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                NeonProgressBar(
                    progress = (totalKm / next.first).toFloat(),
                    height = 8.dp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.km_walked, "%.1f".format(locale, totalKm)) +
                        " · " + stringResource(R.string.km_left, "%.1f".format(locale, remaining)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private suspend fun loadReport(
    dao: StepDao,
    period: Int,
    offset: Int,
    goal: Int,
    locale: Locale,
    today: LocalDate
): ReportData {
    val firstDay = dao.firstDayWithSteps()

    fun String.cap() =
        replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }

    return when (period) {
        0 -> { // Día: 24 horas
            val date = today.plusDays(offset.toLong())
            val rows = dao.hoursForDay(date.toEpochDay())
            val values = MutableList(24) { 0L }
            rows.forEach { values[it.hour] = it.steps }
            val total = values.sum()
            val activeHours = values.count { it > 0 }
            ReportData(
                values = values,
                labels = (0..23).map { if (it % 6 == 0) it.toString() else "" },
                prefixes = (0..23).map { h -> "%02d:00".format(h) },
                title = date.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale)).cap(),
                highlight = if (offset == 0) LocalTime.now().hour else null,
                total = total,
                average = if (activeHours > 0) total / activeHours else 0L,
                best = values.max(),
                goalLine = null
            )
        }
        1 -> { // Semana: lunes a domingo
            val start = today.with(DayOfWeek.MONDAY).plusWeeks(offset.toLong())
            val days = (0..6).map { start.plusDays(it.toLong()) }
            val totals = dao.dailyTotals(days.first().toEpochDay(), days.last().toEpochDay())
                .associate { it.day to it.steps }
            val values = days.map { totals[it.toEpochDay()] ?: 0L }
            val total = values.sum()
            val elapsed = countedDays(
                days.first().toEpochDay(), days.last().toEpochDay(), today.toEpochDay(), firstDay
            )
            ReportData(
                values = values,
                labels = days.map { it.dayOfWeek.getDisplayName(TextStyle.NARROW, locale) },
                prefixes = days.map {
                    it.format(DateTimeFormatter.ofPattern("EEE d MMM", locale)).cap()
                },
                title = days.first().format(DateTimeFormatter.ofPattern("d MMM", locale)) +
                    " – " + days.last().format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)),
                highlight = days.indexOf(today).takeIf { it >= 0 },
                total = total,
                average = total / elapsed,
                best = values.max(),
                goalLine = goal.toLong()
            )
        }
        2 -> { // Mes: un día por barra
            val month = YearMonth.from(today).plusMonths(offset.toLong())
            val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
            val totals = dao.dailyTotals(days.first().toEpochDay(), days.last().toEpochDay())
                .associate { it.day to it.steps }
            val values = days.map { totals[it.toEpochDay()] ?: 0L }
            val total = values.sum()
            val elapsed = countedDays(
                days.first().toEpochDay(), days.last().toEpochDay(), today.toEpochDay(), firstDay
            )
            ReportData(
                values = values,
                labels = days.map { d ->
                    if (d.dayOfMonth == 1 || d.dayOfMonth % 5 == 0) d.dayOfMonth.toString() else ""
                },
                prefixes = days.map { it.format(DateTimeFormatter.ofPattern("d MMM", locale)) },
                title = month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)).cap(),
                highlight = if (offset == 0) today.dayOfMonth - 1 else null,
                total = total,
                average = total / elapsed,
                best = values.max(),
                goalLine = goal.toLong()
            )
        }
        else -> { // Año: un mes por barra
            val year = today.year + offset
            val from = LocalDate.of(year, 1, 1)
            val to = LocalDate.of(year, 12, 31)
            val perMonth = LongArray(12)
            dao.dailyTotals(from.toEpochDay(), to.toEpochDay()).forEach {
                perMonth[LocalDate.ofEpochDay(it.day).monthValue - 1] += it.steps
            }
            val values = perMonth.toList()
            val total = values.sum()
            val elapsed = countedMonths(year, today, firstDay)
            ReportData(
                values = values,
                labels = (1..12).map { Month.of(it).getDisplayName(TextStyle.NARROW, locale) },
                prefixes = (1..12).map { Month.of(it).getDisplayName(TextStyle.FULL, locale).cap() },
                title = year.toString(),
                highlight = if (offset == 0) today.monthValue - 1 else null,
                total = total,
                average = total / elapsed,
                best = values.max(),
                goalLine = null
            )
        }
    }
}
