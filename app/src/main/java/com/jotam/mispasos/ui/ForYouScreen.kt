package com.jotam.mispasos.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.BuildConfig
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.dailyBurn
import com.jotam.mispasos.data.MAX_KCAL
import com.jotam.mispasos.data.logIntake
import com.jotam.mispasos.data.logWeight
import com.jotam.mispasos.ui.components.BalanceBar
import com.jotam.mispasos.ui.components.BalanceChart
import com.jotam.mispasos.ui.components.SleepBar
import com.jotam.mispasos.ui.components.SleepBedColor
import com.jotam.mispasos.ui.components.SleepDial
import com.jotam.mispasos.ui.components.SleepWakeColor
import com.jotam.mispasos.ui.components.SleepWeekChart
import com.jotam.mispasos.ui.components.WeightChart
import com.jotam.mispasos.ui.components.WeightPoint
import com.jotam.mispasos.ui.components.sleepDuration
import com.jotam.mispasos.ui.components.weightTrend
import com.jotam.mispasos.util.Sun
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Recs(
    val steps: Int,
    val cycles: Int,      // ciclos de sueño de 90 min recomendados por edad
    val wake: LocalTime   // despertar sugerido (anclado al amanecer)
)

/**
 * Recomendaciones basadas en pautas generales de salud (OMS/NSF) y
 * cronobiología: el despertar se ancla al amanecer local y el sueño se
 * organiza en ciclos de 90 minutos.
 */
private fun buildRecs(age: Int, sunrise: LocalTime?): Recs {
    var wake = sunrise ?: LocalTime.of(6, 0)
    if (age in 14..25) wake = wake.plusMinutes(45)   // cronotipo joven: más tarde
    if (age >= 60) wake = wake.minusMinutes(30)      // mayores: más temprano
    if (wake.isBefore(LocalTime.of(5, 0))) wake = LocalTime.of(5, 0)
    if (wake.isAfter(LocalTime.of(8, 0))) wake = LocalTime.of(8, 0)
    val cycles = if (age in 1..17) 6 else 5          // 9 h adolescentes, 7,5 h adultos
    val steps = when {
        age in 1..17 -> 11_000
        age <= 30 -> 10_000
        age <= 45 -> 9_000
        age <= 60 -> 8_000
        else -> 7_000
    }
    return Recs(steps = steps, cycles = cycles, wake = wake)
}

private fun minutesToTime(min: Int): LocalTime = LocalTime.ofSecondOfDay((min % 1440) * 60L)

private fun fmtHm(totalMin: Int): String {
    val h = totalMin / 60
    val m = totalMin % 60
    return if (m == 0) "$h h" else "$h h $m min"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForYouScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember { Prefs.get(context) }
    val dao = remember { StepDatabase.get(context).dao() }
    val gymDao = remember { if (BuildConfig.WORKOUT_ENABLED) StepDatabase.get(context).gymDao() else null }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val timeFmt = remember(locale) {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
    }

    val profile by prefs.userProfileFlow
        .collectAsStateWithLifecycle(initialValue = prefs.userProfile)
    val effGoal by prefs.effectiveGoalFlow
        .collectAsStateWithLifecycle(initialValue = prefs.effectiveGoalSteps)
    val sleepState by prefs.sleepStateFlow
        .collectAsStateWithLifecycle(
            initialValue = prefs.sleepAutoDetect to prefs.sleepBedWakeAuto
        )
    val sleepAutoOn = sleepState.first
    val sleepAutoDetected = sleepState.second

    // Cambia solo al pasar la medianoche y al volver a la app: esta pestaña puede
    // quedar abierta de un día para otro.
    val todayEpoch = rememberTodayEpoch()
    val today = remember(todayEpoch) { LocalDate.ofEpochDay(todayEpoch) }

    val sun = remember(profile.lat, profile.lon, todayEpoch) {
        val lat = profile.lat
        val lon = profile.lon
        if (lat != null && lon != null) Sun.sunriseSunset(lat, lon, today) else null
    }
    val recs = remember(profile.age, sun) { buildRecs(profile.age, sun?.first) }

    val avg30 by produceState(initialValue = 0L, todayEpoch) {
        val days = dao.dailyTotals(todayEpoch - 29, todayEpoch).filter { it.steps > 0 }
        value = if (days.isEmpty()) 0L else days.sumOf { it.steps } / days.size
    }

    // Números de salud a partir del perfil: TMB (Katch-McArdle si hay % de
    // grasa; si no, Mifflin-St Jeor), gasto diario y kcal objetivo.
    val weightV = profile.weightKg
    val heightV = profile.heightCm
    val bfV = profile.bodyFat
    val bmr: Double? = when {
        weightV == null -> null
        bfV != null -> 370.0 + 21.6 * (weightV * (1.0 - bfV / 100.0))
        heightV != null -> {
            val base = 10.0 * weightV + 6.25 * heightV - 5.0 * profile.age
            when (profile.gender) {
                Prefs.GENDER_MALE -> base + 5.0
                Prefs.GENDER_FEMALE -> base - 161.0
                else -> base - 78.0
            }
        }
        else -> null
    }
    val activityFactor = when {
        avg30 < 5_000 -> 1.35
        avg30 < 7_500 -> 1.45
        avg30 < 10_000 -> 1.55
        avg30 < 12_500 -> 1.65
        else -> 1.75
    }
    val tdee = bmr?.times(activityFactor)
    val targetKcal = tdee?.times(
        when (profile.goal) {
            Prefs.GOAL_LOSE -> 0.85
            Prefs.GOAL_GAIN -> 1.10
            Prefs.GOAL_RECOMP -> 0.95   // déficit ligero: recomposición
            else -> 1.0
        }
    )

    // El horario real del usuario manda; si no está, se ancla al amanecer
    val anchorWake = profile.wakeMin?.let { minutesToTime(it) } ?: recs.wake
    val usesRealSchedule = profile.wakeMin != null

    // Horas derivadas del despertar: pico de fuerza y de concentración
    val gymStart = anchorWake.plusHours(10)
    val gymEnd = anchorWake.plusHours(13)
    val focusStart = anchorWake.plusHours(2)
    val focusEnd = anchorWake.plusMinutes(270)

    // Sueño recomendado en ciclos de 90 min (+15 min para conciliar)
    val recBed = anchorWake.minusMinutes(recs.cycles * 90L + 15L)

    // Zona 2: 60–70 % de la frecuencia cardíaca máxima (220 − edad)
    val hrMax = (220 - profile.age).coerceAtLeast(120)
    val z2lo = (hrMax * 0.60).roundToInt()
    val z2hi = (hrMax * 0.70).roundToInt()

    // Lo que muestra el disco: tu horario real si lo hay; si no, el recomendado
    val dialBed = profile.bedMin ?: (recBed.hour * 60 + recBed.minute)
    val dialWake = profile.wakeMin ?: (anchorWake.hour * 60 + anchorWake.minute)
    val scheduleSet = profile.bedMin != null && profile.wakeMin != null

    // Copia viva del horario mientras arrastras el disco: los números de
    // dentro y las píldoras se mueven con el dedo, pero solo se guarda al
    // soltar (así no se escribe en preferencias en cada píxel).
    var liveBed by remember { mutableIntStateOf(dialBed) }
    var liveWake by remember { mutableIntStateOf(dialWake) }
    LaunchedEffect(dialBed, dialWake) {
        liveBed = dialBed
        liveWake = dialWake
    }

    var pickBed by remember { mutableStateOf(false) }
    var pickWake by remember { mutableStateOf(false) }
    var editProfile by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    /**
     * Fija el horario a mano: manda sobre la detección automática y, si esta
     * mañana ya había una noche detectada, la corrige. No inventa noches:
     * declarar tu horario habitual no es lo mismo que haber dormido así.
     */
    val saveSchedule: (Int, Int) -> Unit = { b, w ->
        prefs.bedMinutes = b
        prefs.wakeMinutes = w
        prefs.sleepBedWakeAuto = false
        scope.launch {
            dao.nightAt(LocalDate.now().toEpochDay())?.let {
                dao.upsertNight(
                    it.copy(bedMin = b, wakeMin = w, durMin = sleepDuration(b, w), auto = false)
                )
            }
        }
    }

    if (editProfile) {
        ProfileEditSheet(prefs = prefs, profile = profile) { editProfile = false }
    }

    if (pickBed) {
        TimeDialog(
            initialMinutes = liveBed,
            title = stringResource(R.string.eq_bed_title),
            onConfirm = { saveSchedule(it, liveWake); pickBed = false },
            onDismiss = { pickBed = false }
        )
    }
    if (pickWake) {
        TimeDialog(
            initialMinutes = liveWake,
            title = stringResource(R.string.eq_wake_title),
            onConfirm = { saveSchedule(liveBed, it); pickWake = false },
            onDismiss = { pickWake = false }
        )
    }

    // ---- Datos de hoy. Se leen aquí arriba porque los comparten el resumen
    // del día y las tarjetas de más abajo; una sola consulta por cosa. ----
    val todayFlow = remember(todayEpoch) { dao.totalForDay(todayEpoch) }
    val todaySteps by todayFlow.collectAsStateWithLifecycle(initialValue = 0L)

    val weekStart = remember(todayEpoch) { today.minusDays(6) }
    val nightsFlow = remember(todayEpoch) {
        dao.nightsBetween(weekStart.toEpochDay(), weekStart.toEpochDay() + 6)
    }
    val nights by nightsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val nightsByDay = remember(nights) { nights.associateBy { it.day } }
    val targetDur = recs.cycles * 90
    val lastNight = nights.lastOrNull()

    // Entrenamiento de los últimos 7 días: series por grupo y días distintos
    val gymWeek by produceState(initialValue = emptyMap<String, Int>() to 0, todayEpoch) {
        val from = todayEpoch - 6
        val sets = gymDao?.allDoneSets()?.filter { it.day >= from }.orEmpty()
        value = sets.groupingBy { it.grp }.eachCount() to sets.map { it.day }.distinct().size
    }
    val weekSets = gymWeek.first
    val totalWeekSets = weekSets.values.sum()
    val gymDays = gymWeek.second

    // Peso
    var weightRange by rememberSaveable { mutableIntStateOf(90) }
    val fromDay = if (weightRange == 0) 0L else today.toEpochDay() - weightRange + 1
    val weightsFlow = remember(fromDay) { dao.weightsFrom(fromDay) }
    val weightRows by weightsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val wPoints = remember(weightRows) { weightRows.map { WeightPoint(it.day, it.kg) } }
    val wTrend = remember(wPoints) { weightTrend(wPoints) }
    val lastTrend = wTrend.lastOrNull()
    val spanDays = if (wPoints.size >= 2) wPoints.last().day - wPoints.first().day else 0L
    val rate = if (spanDays >= 14) weeklyRate(wPoints) else null
    val idx7 = wPoints.indexOfLast { it.day <= (wPoints.lastOrNull()?.day ?: 0L) - 7 }
    val delta7 = if (idx7 >= 0 && lastTrend != null) lastTrend - wTrend[idx7] else null

    // Si ya tenías peso en el perfil pero el historial está vacío (venías de
    // una versión sin gráfica), se siembra el primer punto.
    LaunchedEffect(Unit) {
        val w = profile.weightKg
        if (w != null && dao.weightCount() == 0) logWeight(context, w.toFloat())
    }

    // ---- Balance de kcal por fecha ----
    // Lo comido cada día contra lo que gastaste ESE día, no contra el promedio.
    var balRange by rememberSaveable { mutableIntStateOf(14) }
    // Día elegido para anotar; null = hoy, sea cual sea hoy. Guardar la fecha
    // hacía que a la mañana siguiente "hoy" escribiera encima de lo de ayer.
    var balChoice by rememberSaveable { mutableStateOf<Long?>(null) }
    val balDay = balChoice?.takeIf { it in todayEpoch - 6..todayEpoch } ?: todayEpoch
    val balFrom = todayEpoch - balRange + 1
    val intakesFlow = remember(balFrom) { dao.intakesFrom(balFrom) }
    val intakeRows by intakesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val intakeByDay = remember(intakeRows) { intakeRows.associate { it.day to it.kcal } }

    // Cualquier cambio en el historial de pasos (incluida una caminata anotada
    // a mano en una fecha pasada) rehace el gasto de esos días.
    val stepsTick by remember { dao.totalAllFlow() }
        .collectAsStateWithLifecycle(initialValue = 0L)
    val burnByDay by produceState(
        initialValue = emptyMap<Long, Int>(), balFrom, stepsTick, bmr, profile
    ) {
        val b = bmr
        if (b == null) {
            value = emptyMap()
        } else {
            val stepsByDay = dao.dailyTotals(balFrom, todayEpoch).associate { it.day to it.steps }
            val setsByDay = gymDao?.allDoneSets()?.filter { it.day >= balFrom }.orEmpty()
                .groupingBy { it.day }.eachCount()
            value = (balFrom..todayEpoch).associateWith { d ->
                dailyBurn(b, profile, stepsByDay[d] ?: 0L, setsByDay[d] ?: 0)
            }
        }
    }
    val balBars = remember(intakeByDay, burnByDay, balFrom) {
        (balFrom..todayEpoch).map { d ->
            val eaten = intakeByDay[d]
            val burn = burnByDay[d]
            BalanceBar(d, if (eaten != null && burn != null) eaten - burn else null)
        }
    }
    val balLogged = balBars.count { it.diff != null }
    val balCum = balBars.sumOf { it.diff ?: 0 }
    val selEaten = intakeByDay[balDay]
    val selBurn = burnByDay[balDay]
    val selDiff = if (selEaten != null && selBurn != null) selEaten - selBurn else null
    val todayDiff = intakeByDay[todayEpoch]?.let { e -> burnByDay[todayEpoch]?.let { e - it } }
    val dayFmt = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }

    // Si venías de la versión que solo guardaba la cifra de hoy en
    // preferencias, esa anotación pasa al historial para no perderla.
    LaunchedEffect(Unit) {
        if (prefs.intakeKcal > 0 && prefs.intakeDay >= 0 && dao.intakeCount() == 0) {
            logIntake(context, prefs.intakeKcal, prefs.intakeDay)
        }
        // Migrada (o ya sin uso): se limpia para que no reaparezca si el
        // historial queda vacío más adelante.
        if (prefs.intakeKcal != 0) prefs.intakeKcal = 0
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
            if (profile.name.isNotBlank()) stringResource(R.string.foryou_hello, profile.name)
            else stringResource(R.string.tab_foryou),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.rec_based_on),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        // Resumen del día: las cuatro cifras que se miran de verdad y, debajo,
        // lo único que toca AHORA según la hora y tu horario de sueño.
        val now = remember { LocalTime.now() }
        val nowMin = now.hour * 60 + now.minute
        val stepsLeft = (effGoal - todaySteps).coerceAtLeast(0L)
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.today_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        color = MaterialTheme.colorScheme.primary,
                        value = nf.format(todaySteps),
                        sub = stringResource(R.string.today_of_goal, nf.format(effGoal)),
                        progress = (todaySteps.toFloat() / effGoal.coerceAtLeast(1))
                            .coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        icon = Icons.Outlined.Bedtime,
                        color = SleepBedColor,
                        value = lastNight?.let { fmtHm(it.durMin) } ?: "—",
                        sub = stringResource(R.string.today_last_night),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (BuildConfig.WORKOUT_ENABLED) StatTile(
                        icon = Icons.Outlined.FitnessCenter,
                        color = MaterialTheme.colorScheme.tertiary,
                        value = gymDays.toString(),
                        sub = stringResource(R.string.today_gym_week),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        icon = Icons.Outlined.MonitorWeight,
                        color = MaterialTheme.colorScheme.secondary,
                        value = wPoints.lastOrNull()
                            ?.let { String.format(locale, "%.1f", it.kg) } ?: "—",
                        sub = delta7?.let { String.format(locale, "%+.1f kg / 7 d", it) }
                            ?: stringResource(R.string.today_no_weight),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Lo que toca ahora. El orden es una cascada: primero lo que
                // manda el horario de sueño, luego las ventanas del día y al
                // final los pasos, que valen a cualquier hora.
                val blueAt = (liveBed - 90 + 1440) % 1440
                val prepAt = (liveBed - 45 + 1440) % 1440
                val next: Pair<ImageVector, String> = when {
                    inWindow(nowMin, liveBed, liveWake) -> Icons.Outlined.Bedtime to
                        stringResource(
                            R.string.now_sleeping, minutesToTime(liveWake).format(timeFmt)
                        )
                    inWindow(nowMin, prepAt, liveBed) -> Icons.Outlined.Bedtime to
                        stringResource(
                            R.string.now_bed_soon, minutesToTime(liveBed).format(timeFmt)
                        )
                    inWindow(nowMin, blueAt, prepAt) -> Icons.Outlined.Bedtime to
                        stringResource(
                            R.string.now_bluelight, minutesToTime(liveBed).format(timeFmt)
                        )
                    inWindow(nowMin, liveWake, (liveWake + 60) % 1440) ->
                        Icons.Outlined.WbSunny to stringResource(R.string.now_morning_light)
                    BuildConfig.WORKOUT_ENABLED && inWindow(nowMin, (liveWake + 600) % 1440, (liveWake + 780) % 1440) ->
                        Icons.Outlined.FitnessCenter to stringResource(
                            R.string.now_gym,
                            minutesToTime((liveWake + 780) % 1440).format(timeFmt)
                        )
                    inWindow(nowMin, (liveWake + 120) % 1440, (liveWake + 270) % 1440) ->
                        Icons.Outlined.Psychology to stringResource(
                            R.string.now_focus,
                            minutesToTime((liveWake + 270) % 1440).format(timeFmt)
                        )
                    stepsLeft > 0L -> Icons.AutoMirrored.Filled.DirectionsWalk to
                        stringResource(
                            R.string.now_steps, nf.format(stepsLeft),
                            (stepsLeft / Prefs.CADENCE_STEPS_PER_MIN).toInt().coerceAtLeast(1)
                        )
                    else -> Icons.Filled.CheckCircle to
                        stringResource(R.string.now_steps_done)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        next.first,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        next.second,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Perfil
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        (profile.name.ifBlank { "?" }).take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    val genderText = when (profile.gender) {
                        Prefs.GENDER_MALE -> stringResource(R.string.gender_male)
                        Prefs.GENDER_FEMALE -> stringResource(R.string.gender_female)
                        else -> stringResource(R.string.gender_other)
                    }
                    val bodyBits = buildList {
                        add(stringResource(R.string.profile_years, profile.age))
                        add(genderText)
                        profile.weightKg?.let { add(fmtNum(it) + " kg") }
                        profile.heightCm?.let { add(fmtNum(it) + " cm") }
                        profile.bodyFat?.let { add(fmtNum(it) + " %") }
                    }
                    Text(
                        bodyBits.joinToString(" · "),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    val w = profile.weightKg
                    val h = profile.heightCm
                    if (w != null && h != null && h > 0) {
                        val bmi = w / ((h / 100.0) * (h / 100.0))
                        val catRes = when {
                            bmi < 18.5 -> R.string.bmi_low
                            bmi < 25.0 -> R.string.bmi_ok
                            bmi < 30.0 -> R.string.bmi_over
                            else -> R.string.bmi_obese
                        }
                        Text(
                            stringResource(
                                R.string.bmi_label,
                                String.format(locale, "%.1f", bmi),
                                stringResource(catRes)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (bmi in 18.5..24.9) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            if (profile.lat != null) stringResource(R.string.loc_purpose)
                            else stringResource(R.string.rec_sun_default),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(onClick = { editProfile = true }) {
                    Text(stringResource(R.string.profile_edit))
                }
            }
        }

        SectionHeader(stringResource(R.string.section_body))

        // Peso y tendencia: la báscula suelta miente, la media móvil no
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.MonitorWeight,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.weight_title),
            hint = if (lastTrend == null) stringResource(R.string.weight_hint_none)
            else String.format(locale, "%.1f kg", wPoints.last().kg) +
                (delta7?.let { " · " + String.format(locale, "%+.1f kg / 7 d", it) } ?: "")
        ) {
            if (wPoints.isEmpty()) {
                Text(
                    stringResource(R.string.weight_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        String.format(locale, "%.1f", wPoints.last().kg),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "kg",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    if (delta7 != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                String.format(locale, "%+.1f kg", delta7),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (abs(delta7) < 0.15) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                }
                            )
                            Text(
                                stringResource(R.string.weight_vs_week),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        30 to stringResource(R.string.weight_range_30),
                        90 to stringResource(R.string.weight_range_90),
                        0 to stringResource(R.string.weight_range_all)
                    ).forEach { (days, label) ->
                        FilterChip(
                            selected = weightRange == days,
                            onClick = { weightRange = days },
                            label = { Text(label) },
                            shape = CircleShape
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                WeightChart(
                    points = wPoints,
                    trend = wTrend,
                    locale = locale,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
                Spacer(Modifier.height(10.dp))
                if (rate == null) {
                    InsightLine(stringResource(R.string.weight_rate_need), null)
                } else {
                    val pct = rate / wPoints.last().kg * 100.0
                    InsightLine(
                        stringResource(
                            R.string.weight_rate,
                            String.format(locale, "%+.2f", rate),
                            String.format(locale, "%+.2f", pct)
                        ),
                        MaterialTheme.colorScheme.primary
                    )
                    val (verdict, good) = when (profile.goal) {
                        Prefs.GOAL_LOSE -> when {
                            pct <= -1.2 -> stringResource(R.string.weight_lose_fast) to false
                            rate < -0.05 -> stringResource(R.string.weight_lose_ok) to true
                            else -> stringResource(R.string.weight_lose_stuck) to false
                        }
                        Prefs.GOAL_GAIN -> when {
                            pct >= 0.7 -> stringResource(R.string.weight_gain_fast) to false
                            rate > 0.05 -> stringResource(R.string.weight_gain_ok) to true
                            else -> stringResource(R.string.weight_gain_stuck) to false
                        }
                        Prefs.GOAL_RECOMP -> when {
                            rate in -0.5..0.1 -> stringResource(R.string.weight_recomp_ok) to true
                            rate < -0.5 -> stringResource(R.string.weight_recomp_fast) to false
                            else -> stringResource(R.string.weight_recomp_up) to false
                        }
                        else ->
                            if (abs(rate) <= 0.25) {
                                stringResource(R.string.weight_maintain_ok) to true
                            } else {
                                stringResource(R.string.weight_maintain_drift) to false
                            }
                    }
                    InsightLine(
                        verdict,
                        if (good) MaterialTheme.colorScheme.tertiary else Color(0xFFE8A23C)
                    )
                }
            }

            // Anotar el pesaje de hoy
            Spacer(Modifier.height(12.dp))
            var weightText by remember { mutableStateOf("") }
            val weightFocus = LocalFocusManager.current
            val saveWeight = {
                val v = weightText.replace(',', '.').toFloatOrNull()
                if (v != null && v in 20f..400f) {
                    prefs.userWeightKg = v      // el perfil sigue al último pesaje
                    logWeight(context, v)
                    weightText = ""
                    weightFocus.clearFocus()
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(6)
                    },
                    singleLine = true,
                    label = { Text(stringResource(R.string.weight_input_label)) },
                    suffix = { Text("kg", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { saveWeight() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Button(onClick = saveWeight) { Text(stringResource(R.string.weight_save)) }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.weight_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tus números: cálculos útiles derivados del perfil
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.Calculate,
            tint = MaterialTheme.colorScheme.tertiary,
            title = stringResource(R.string.numbers_title),
            hint = if (bmr != null) {
                stringResource(R.string.num_bmr_short, nf.format(bmr.roundToInt()))
            } else null
        ) {
            if (weightV == null) {
                Text(
                    stringResource(R.string.num_need_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                if (bmr != null) {
                    InsightLine(
                        stringResource(R.string.num_bmr, nf.format(bmr.roundToInt())),
                        null
                    )
                }
                if (tdee != null) {
                    InsightLine(
                        stringResource(R.string.num_tdee, nf.format(tdee.roundToInt())),
                        MaterialTheme.colorScheme.primary
                    )
                }
                InsightLine(
                    stringResource(
                        R.string.num_water,
                        String.format(locale, "%.1f", weightV * 0.035)
                    ),
                    null
                )
                if (bfV != null) {
                    InsightLine(
                        stringResource(
                            R.string.num_lean,
                            fmtNum(Math.round(weightV * (1.0 - bfV / 100.0) * 10.0) / 10.0),
                            fmtNum(Math.round(weightV * bfV / 100.0 * 10.0) / 10.0)
                        ),
                        null
                    )
                }
                if (heightV != null) {
                    val h2 = (heightV / 100.0) * (heightV / 100.0)
                    InsightLine(
                        stringResource(
                            R.string.num_range,
                            (18.5 * h2).roundToInt().toString(),
                            (24.9 * h2).roundToInt().toString()
                        ),
                        null
                    )
                }
            }
        }

        SectionHeader(stringResource(R.string.section_move))

        // Pasos recomendados
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.rec_steps_title),
            hint = stringResource(R.string.rec_steps_value, nf.format(recs.steps))
        ) {
            Text(
                stringResource(R.string.rec_steps_value, nf.format(recs.steps)),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.rec_steps_avg, nf.format(avg30)) + " " +
                    stringResource(R.string.rec_steps_zone2),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            when {
                // Ya cumple o supera lo recomendado: nada que recomendar
                effGoal >= recs.steps -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        stringResource(
                            R.string.rec_steps_ok, nf.format(effGoal), nf.format(recs.steps)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                // Brecha pequeña: subir directo a lo recomendado
                recs.steps - effGoal <= 2000 -> {
                    Text(
                        stringResource(
                            R.string.rec_steps_push, nf.format(effGoal), nf.format(recs.steps)
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        prefs.goalType = Prefs.GOAL_TYPE_STEPS
                        prefs.goal = recs.steps
                    }) { Text(stringResource(R.string.rec_apply_goal)) }
                }
                // Brecha grande: plan gradual de +1.000 pasos por semana
                else -> {
                    val nextStep = effGoal + 1000
                    val weeks = ((recs.steps - effGoal) + 999) / 1000
                    Text(
                        stringResource(
                            R.string.rec_steps_gradual,
                            nf.format(effGoal), nf.format(recs.steps),
                            nf.format(nextStep), weeks
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        prefs.goalType = Prefs.GOAL_TYPE_STEPS
                        prefs.goal = nextStep
                    }) { Text(stringResource(R.string.rec_apply_next, nf.format(nextStep))) }
                }
            }
        }

        // Zona 2
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.MonitorHeart,
            tint = Color(0xFFE86A92),
            title = stringResource(R.string.rec_zone2_title),
            hint = "$z2lo–$z2hi ppm"
        ) {
            Text(
                "$z2lo–$z2hi ppm",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE86A92)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.rec_zone2_body, z2lo, z2hi, hrMax),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.rec_zone2_who),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (BuildConfig.WORKOUT_ENABLED) {
        // Pesas: mejor hora
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.FitnessCenter,
            tint = Color(0xFFFF5C1F),
            title = stringResource(R.string.rec_gym_title),
            hint = gymStart.format(timeFmt) + " – " + gymEnd.format(timeFmt)
        ) {
            Text(
                stringResource(
                    R.string.rec_gym_body,
                    gymStart.format(timeFmt),
                    gymEnd.format(timeFmt)
                ) + " " + stringResource(
                    if (usesRealSchedule) R.string.rec_anchor_user else R.string.rec_anchor_sun
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Tu semana de entrenamiento: series por grupo muscular, con los datos
        // reales del módulo de gimnasio (últimos 7 días).
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.BarChart,
            tint = Color(0xFF2FA97C),
            title = stringResource(R.string.gymweek_title),
            hint = if (totalWeekSets == 0) stringResource(R.string.gymweek_hint_none)
            else stringResource(R.string.gymweek_hint, totalWeekSets, weekSets.size)
        ) {
            if (totalWeekSets == 0) {
                Text(
                    stringResource(R.string.gymweek_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val maxSets = weekSets.values.max()
                weekSets.entries.sortedByDescending { it.value }.forEach { (g, n) ->
                    val gColor = ExerciseCatalog.groupColor(g)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(gColor)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            ExerciseCatalog.groupLabel(g, locale),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(102.dp)
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(gColor.copy(alpha = 0.18f))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(n / maxSets.toFloat())
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(gColor)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.gymweek_sets, n),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val missing = listOf("Pecho", "Espalda", "Piernas")
                    .filter { (weekSets[it] ?: 0) == 0 }
                if (missing.isEmpty()) {
                    InsightLine(
                        stringResource(R.string.gymweek_balanced),
                        MaterialTheme.colorScheme.tertiary
                    )
                } else {
                    InsightLine(
                        stringResource(
                            R.string.gymweek_missing,
                            missing.joinToString(", ") { ExerciseCatalog.groupLabel(it, locale) }
                        ),
                        Color(0xFFE8A23C)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.gymweek_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        }

        SectionHeader(stringResource(R.string.section_food))

        // Macros según objetivo
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.RestaurantMenu,
            tint = MaterialTheme.colorScheme.secondary,
            title = stringResource(R.string.rec_macros_title),
            hint = when (profile.goal) {
                Prefs.GOAL_LOSE -> "40 % · 30 % · 30 %"
                Prefs.GOAL_GAIN -> "30 % · 45 % · 25 %"
                Prefs.GOAL_RECOMP -> "40 % · 35 % · 25 %"
                else -> "30 % · 40 % · 30 %"
            }
        ) {
            val goalOptions = listOf(
                Prefs.GOAL_LOSE to stringResource(R.string.goal_lose),
                Prefs.GOAL_MAINTAIN to stringResource(R.string.goal_maintain),
                Prefs.GOAL_GAIN to stringResource(R.string.goal_gain),
                Prefs.GOAL_RECOMP to stringResource(R.string.goal_recomp)
            )
            goalOptions.chunked(2).forEach { rowOptions ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowOptions.forEach { (g, label) ->
                        FilterChip(
                            selected = profile.goal == g,
                            onClick = { prefs.userGoal = g },
                            label = {
                                Text(
                                    label,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val (p, c, f) = when (profile.goal) {
                Prefs.GOAL_LOSE -> Triple(40, 30, 30)
                Prefs.GOAL_GAIN -> Triple(30, 45, 25)
                Prefs.GOAL_RECOMP -> Triple(40, 35, 25)
                else -> Triple(30, 40, 30)
            }
            val cP = MaterialTheme.colorScheme.primary
            val cC = MaterialTheme.colorScheme.secondary
            val cF = MaterialTheme.colorScheme.tertiary
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                MacroPlate(p = p, c = c, f = f, cP = cP, cC = cC, cF = cF, goalKey = profile.goal)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroLegend(cP, stringResource(R.string.macro_protein), p)
                MacroLegend(cC, stringResource(R.string.macro_carbs), c)
                MacroLegend(cF, stringResource(R.string.macro_fat), f)
            }
            // Cuánto comer: kcal objetivo + gramos de cada macro
            if (targetKcal != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.eat_target, nf.format(targetKcal.roundToInt())),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    stringResource(
                        R.string.eat_grams,
                        (p / 100.0 * targetKcal / 4.0).roundToInt(),
                        (c / 100.0 * targetKcal / 4.0).roundToInt(),
                        (f / 100.0 * targetKcal / 9.0).roundToInt()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (weightV != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(
                            R.string.eat_protein_ref,
                            (weightV * 1.6).roundToInt(),
                            (weightV * 2.2).roundToInt()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.eat_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.rec_macros_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (profile.goal == Prefs.GOAL_RECOMP) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.recomp_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Balance de kcal por fecha: una cifra al día contra el gasto de ESE
        // día. Un día suelto no dice nada; el histórico sí.
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.Balance,
            tint = MaterialTheme.colorScheme.tertiary,
            title = stringResource(R.string.balance_title),
            hint = todayDiff?.let { d ->
                when {
                    d <= -150 -> stringResource(R.string.balance_deficit_short, nf.format(-d))
                    d >= 150 -> stringResource(R.string.balance_surplus_short, nf.format(d))
                    else -> stringResource(R.string.balance_neutral_short)
                }
            } ?: stringResource(R.string.balance_hint)
        ) {
            if (bmr == null) {
                Text(
                    stringResource(R.string.balance_need_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    stringResource(R.string.balance_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Qué día estás anotando: los últimos siete, con un punto en
                // los que ya tienen cifra.
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 6 downTo 0) {
                        val d = today.minusDays(i.toLong())
                        val e = d.toEpochDay()
                        DayPill(
                            letter = d.dayOfWeek
                                .getDisplayName(java.time.format.TextStyle.NARROW, locale)
                                .uppercase(locale),
                            number = d.dayOfMonth.toString(),
                            selected = balDay == e,
                            logged = intakeByDay.containsKey(e),
                            modifier = Modifier.weight(1f)
                        ) { balChoice = e.takeIf { it != todayEpoch } }
                    }
                }

                val selDate = LocalDate.ofEpochDay(balDay)
                val dayName = when (balDay) {
                    todayEpoch -> stringResource(R.string.balance_day_today)
                    todayEpoch - 1 -> stringResource(R.string.balance_day_yesterday)
                    else -> selDate.format(dayFmt)
                }

                Spacer(Modifier.height(12.dp))
                var intakeText by remember(balDay, selEaten) {
                    mutableStateOf(selEaten?.toString() ?: "")
                }
                val focusManager = LocalFocusManager.current
                var intakeInvalid by remember(balDay) { mutableStateOf(false) }
                val saveIntake = {
                    // Un valor fuera de rango se rechaza y conserva lo guardado.
                    if (logIntake(context, intakeText.toIntOrNull() ?: 0, balDay)) {
                        intakeInvalid = false
                        focusManager.clearFocus()
                    } else {
                        intakeInvalid = true
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = intakeText,
                        onValueChange = {
                            intakeText = it.filter { c -> c.isDigit() }.take(5)
                            intakeInvalid = false
                        },
                        singleLine = true,
                        isError = intakeInvalid,
                        supportingText = if (intakeInvalid) {
                            { Text(stringResource(R.string.balance_out_of_range, nf.format(MAX_KCAL))) }
                        } else null,
                        label = { Text(stringResource(R.string.balance_input_for, dayName)) },
                        suffix = { Text("kcal", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { saveIntake() }),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(onClick = saveIntake) { Text(stringResource(R.string.balance_save)) }
                }

                if (selDiff != null && selEaten != null && selBurn != null) {
                    Spacer(Modifier.height(12.dp))
                    val (status, statusColor) = when {
                        selDiff <= -150 ->
                            stringResource(R.string.balance_deficit, nf.format(-selDiff)) to
                                MaterialTheme.colorScheme.primary
                        selDiff >= 150 ->
                            stringResource(R.string.balance_surplus, nf.format(selDiff)) to
                                MaterialTheme.colorScheme.secondary
                        else ->
                            stringResource(R.string.balance_neutral) to
                                MaterialTheme.colorScheme.onSurface
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                status,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                            Text(
                                stringResource(
                                    R.string.balance_vs_day, dayName,
                                    nf.format(selEaten), nf.format(selBurn)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { logIntake(context, 0, balDay) }) {
                            Text(stringResource(R.string.balance_clear))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val (alignText, aligned) = when (profile.goal) {
                        Prefs.GOAL_LOSE ->
                            if (selDiff <= -150) stringResource(R.string.balance_ok_lose) to true
                            else stringResource(R.string.balance_warn_lose) to false
                        Prefs.GOAL_GAIN ->
                            if (selDiff >= 150) stringResource(R.string.balance_ok_gain) to true
                            else stringResource(R.string.balance_warn_gain) to false
                        Prefs.GOAL_RECOMP -> when {
                            selDiff in -(selBurn * 0.15).roundToInt()..0 ->
                                stringResource(R.string.balance_ok_recomp) to true
                            selDiff < 0 -> stringResource(R.string.balance_warn_recomp_deep) to false
                            else -> stringResource(R.string.balance_warn_recomp_over) to false
                        }
                        else ->
                            if (selDiff in -149..149) {
                                stringResource(R.string.balance_ok_maintain) to true
                            } else {
                                stringResource(R.string.balance_warn_maintain) to false
                            }
                    }
                    InsightLine(
                        alignText,
                        if (aligned) MaterialTheme.colorScheme.tertiary else Color(0xFFE8A23C)
                    )
                }

                // Histórico: es donde se ve si la semana tira hacia un lado o
                // si son cuatro días de déficit y uno que se los come todos.
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        7 to stringResource(R.string.balance_range_7),
                        14 to stringResource(R.string.balance_range_14),
                        30 to stringResource(R.string.balance_range_30)
                    ).forEach { (days, label) ->
                        FilterChip(
                            selected = balRange == days,
                            onClick = { balRange = days },
                            label = { Text(label) },
                            shape = CircleShape
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                BalanceChart(
                    bars = balBars,
                    locale = locale,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
                Spacer(Modifier.height(10.dp))
                if (balLogged < 2) {
                    InsightLine(stringResource(R.string.balance_cum_need), null)
                } else {
                    val kg = balCum / 7700.0
                    InsightLine(
                        when {
                            balCum <= -700 -> stringResource(
                                R.string.balance_cum_deficit, nf.format(-balCum),
                                String.format(locale, "%.2f", -kg)
                            )
                            balCum >= 700 -> stringResource(
                                R.string.balance_cum_surplus, nf.format(balCum),
                                String.format(locale, "%.2f", kg)
                            )
                            else -> stringResource(R.string.balance_cum_flat)
                        },
                        when {
                            balCum <= -700 -> MaterialTheme.colorScheme.primary
                            balCum >= 700 -> MaterialTheme.colorScheme.secondary
                            else -> null
                        }
                    )
                    Text(
                        stringResource(R.string.balance_coverage, balLogged, balBars.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.balance_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Energía y glucosa (sin contar calorías)
        Spacer(Modifier.height(12.dp))
        var q1 by remember { mutableIntStateOf(prefs.energySweetBreakfast) }
        var q2 by remember { mutableIntStateOf(prefs.energySugaryDrinks) }
        var q3 by remember { mutableIntStateOf(prefs.energyLateDinner) }
        RecCard(
            icon = Icons.Outlined.Restaurant,
            tint = Color(0xFFE8A23C),
            title = stringResource(R.string.rec_energy_title),
            hint = when {
                q1 < 0 || q2 < 0 || q3 < 0 -> stringResource(R.string.eq_hint_pending)
                q1 + q2 + q3 == 0 -> stringResource(R.string.eq_hint_ok)
                else -> stringResource(R.string.eq_hint_issues, q1 + q2 + q3)
            }
        ) {
            Text(
                stringResource(R.string.rec_energy_intro),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            EnergyQuestion(stringResource(R.string.eq1), q1) { q1 = it; prefs.energySweetBreakfast = it }
            EnergyQuestion(stringResource(R.string.eq2), q2) { q2 = it; prefs.energySugaryDrinks = it }
            EnergyQuestion(stringResource(R.string.eq3), q3) { q3 = it; prefs.energyLateDinner = it }
            if (q1 >= 0 && q2 >= 0 && q3 >= 0) {
                Spacer(Modifier.height(8.dp))
                if (q1 == 0 && q2 == 0 && q3 == 0) {
                    InsightLine(stringResource(R.string.ei_stable), MaterialTheme.colorScheme.tertiary)
                }
                if (q1 == 1) InsightLine(stringResource(R.string.ei_sweet), null)
                if (q2 == 1) InsightLine(stringResource(R.string.ei_drinks), null)
                if (q3 == 1) InsightLine(stringResource(R.string.ei_dinner), null)
                InsightLine(
                    stringResource(R.string.ei_walk),
                    MaterialTheme.colorScheme.primary
                )
            }
        }

        SectionHeader(stringResource(R.string.section_rest))

        // Horario de sueño: disco de 24 h + ciclos de 90 min
        Spacer(Modifier.height(12.dp))
        val liveDur = sleepDuration(liveBed, liveWake)
        RecCard(
            icon = Icons.Outlined.Bedtime,
            tint = Color(0xFFB06CE8),
            title = stringResource(R.string.rec_schedule_title),
            hint = minutesToTime(liveBed).format(timeFmt) + " – " +
                minutesToTime(liveWake).format(timeFmt) + " · " + fmtHm(liveDur)
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SleepDial(
                    bedMin = liveBed,
                    wakeMin = liveWake,
                    modifier = Modifier.size(268.dp),
                    onChange = { b, w, committed ->
                        liveBed = b
                        liveWake = w
                        if (committed) saveSchedule(b, w)
                    }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            fmtHm(liveDur),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(R.string.sleep_cycles_n, (liveDur + 45) / 90),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TimePill(
                    color = SleepBedColor,
                    label = stringResource(R.string.sleep_bed_label),
                    time = minutesToTime(liveBed).format(timeFmt),
                    modifier = Modifier.weight(1f)
                ) { pickBed = true }
                TimePill(
                    color = SleepWakeColor,
                    label = stringResource(R.string.sleep_wake_label),
                    time = minutesToTime(liveWake).format(timeFmt),
                    modifier = Modifier.weight(1f)
                ) { pickWake = true }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.sleep_dial_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!scheduleSet) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.sleep_not_set),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { saveSchedule(liveBed, liveWake) }) {
                    Text(stringResource(R.string.sleep_use_this))
                }
            }

            Spacer(Modifier.height(16.dp))
            // Detección automática: la app deduce el horario del uso del teléfono.
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.sleep_auto_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(R.string.sleep_auto_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = sleepAutoOn,
                    onCheckedChange = { prefs.sleepAutoDetect = it }
                )
            }
            if (sleepAutoOn && sleepAutoDetected && profile.bedMin != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.sleep_auto_detected),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // ¿El horario cae en ciclos completos de 90 min?
            Spacer(Modifier.height(12.dp))
            val rem = liveDur % 90
            if (rem <= 15 || rem >= 75) {
                Text(
                    stringResource(R.string.rec_cycles_ok, fmtHm(liveDur), (liveDur + 45) / 90),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                val nFloor = liveDur / 90
                val bedLater = minutesToTime((liveWake - nFloor * 90 + 1440) % 1440)
                val bedEarlier = minutesToTime((liveWake - (nFloor + 1) * 90 + 1440) % 1440)
                Column {
                    Text(
                        stringResource(
                            R.string.rec_cycles_adjust,
                            fmtHm(liveDur),
                            bedLater.format(timeFmt), nFloor,
                            bedEarlier.format(timeFmt), nFloor + 1
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            saveSchedule((liveWake - nFloor * 90 + 1440) % 1440, liveWake)
                        }) {
                            Text(
                                stringResource(R.string.sleep_snap, bedLater.format(timeFmt)),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        OutlinedButton(onClick = {
                            saveSchedule((liveWake - (nFloor + 1) * 90 + 1440) % 1440, liveWake)
                        }) {
                            Text(
                                stringResource(R.string.sleep_snap, bedEarlier.format(timeFmt)),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(
                    R.string.rec_sleep_cycles,
                    recs.cycles,
                    fmtHm(recs.cycles * 90),
                    recBed.format(timeFmt),
                    anchorWake.format(timeFmt)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(
                    R.string.rec_bluelight,
                    minutesToTime((liveBed - 90 + 1440) % 1440).format(timeFmt)
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(
                    R.string.rec_morning_light,
                    minutesToTime((liveWake + 60) % 1440).format(timeFmt)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(
                    R.string.rec_caffeine,
                    minutesToTime((liveBed - 480 + 1440) % 1440).format(timeFmt)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (sun != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(
                        R.string.rec_sun,
                        sun.first.format(timeFmt),
                        sun.second.format(timeFmt)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tus últimas noches: lo que de verdad dormiste, no lo que planeaste
        Spacer(Modifier.height(12.dp))
        val bars = (0..6).map { i ->
            val d = weekStart.plusDays(i.toLong())
            val n = nightsByDay[d.toEpochDay()]
            SleepBar(
                label = d.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale),
                bedMin = n?.bedMin,
                wakeMin = n?.wakeMin,
                auto = n?.auto ?: true
            )
        }
        val avgDur = if (nights.isEmpty()) 0 else nights.sumOf { it.durMin } / nights.size
        RecCard(
            icon = Icons.Outlined.NightsStay,
            tint = SleepBedColor,
            title = stringResource(R.string.nights_title),
            hint = if (nights.isEmpty()) stringResource(R.string.nights_hint_none)
            else stringResource(R.string.nights_hint, fmtHm(avgDur), nights.size)
        ) {
            if (nights.isEmpty()) {
                Text(
                    stringResource(
                        if (sleepAutoOn) R.string.nights_none else R.string.nights_none_off
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                SleepWeekChart(
                    nights = bars,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                )
                Spacer(Modifier.height(10.dp))
                InsightLine(
                    stringResource(R.string.nights_avg, fmtHm(avgDur), fmtHm(targetDur)),
                    if (abs(avgDur - targetDur) <= 30) MaterialTheme.colorScheme.tertiary
                    else Color(0xFFE8A23C)
                )
                if (nights.size >= 3) {
                    val spread = bedtimeSpread(nights.map { it.bedMin })
                    InsightLine(
                        if (spread <= 45) stringResource(R.string.nights_reg_ok, spread)
                        else stringResource(R.string.nights_reg_bad, spread),
                        if (spread <= 45) MaterialTheme.colorScheme.tertiary else Color(0xFFE8A23C)
                    )
                }
                val debt = nights.sumOf { (targetDur - it.durMin).coerceAtLeast(0) }
                InsightLine(
                    if (debt < 30) stringResource(R.string.nights_debt_none)
                    else stringResource(R.string.nights_debt, fmtHm(debt)),
                    if (debt < 30) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.nights_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Concentración
        Spacer(Modifier.height(12.dp))
        RecCard(
            icon = Icons.Outlined.Psychology,
            tint = MaterialTheme.colorScheme.secondary,
            title = stringResource(R.string.rec_focus_title),
            hint = focusStart.format(timeFmt) + " – " + focusEnd.format(timeFmt)
        ) {
            Text(
                stringResource(
                    R.string.rec_focus_body,
                    focusStart.format(timeFmt),
                    focusEnd.format(timeFmt)
                ) + " " + stringResource(
                    if (usesRealSchedule) R.string.rec_anchor_user else R.string.rec_anchor_sun
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(R.string.rec_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }
}

private fun fmtNum(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.getDefault(), "%.1f", v)

/**
 * ¿Está [minute] dentro de la ventana [from]–[to]? Las tres son horas del día
 * en minutos y la ventana puede cruzar la medianoche (dormir, por ejemplo).
 */
private fun inWindow(minute: Int, from: Int, to: Int): Boolean {
    val since = ((minute - from) % 1440 + 1440) % 1440
    val length = ((to - from) % 1440 + 1440) % 1440
    return length > 0 && since < length
}

/** Recuadro del resumen: una cifra grande, su rótulo y, si aplica, su barra. */
@Composable
private fun StatTile(
    icon: ImageVector,
    color: Color,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2
        )
        if (progress != null) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.25f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

/**
 * Un día del selector de fecha del balance. El punto de abajo dice si ese día
 * ya tiene cifra anotada, así se ven de un golpe los huecos que quedan por
 * rellenar sin tener que ir tocando uno por uno.
 */
@Composable
private fun DayPill(
    letter: String,
    number: String,
    selected: Boolean,
    logged: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            letter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            number,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    if (logged) MaterialTheme.colorScheme.tertiary else Color.Transparent
                )
        )
    }
}

/**
 * Ritmo de cambio de peso en kg por semana: pendiente de la recta de mínimos
 * cuadrados sobre todos los pesajes. Se prefiere a "último menos primero"
 * porque un solo día con retención de líquidos no puede torcer la conclusión.
 */
private fun weeklyRate(points: List<WeightPoint>): Double? {
    if (points.size < 3) return null
    val mx = points.sumOf { it.day.toDouble() } / points.size
    val my = points.sumOf { it.kg } / points.size
    var num = 0.0
    var den = 0.0
    points.forEach {
        val dx = it.day - mx
        num += dx * (it.kg - my)
        den += dx * dx
    }
    return if (den == 0.0) null else num / den * 7.0
}

/**
 * Cuánto se mueve la hora de acostarse en la semana, en minutos. Se mide
 * sobre un eje que empieza a las 18:00 para que "23:50" y "00:10" salgan
 * separadas 20 minutos y no 23 horas y media.
 */
private fun bedtimeSpread(bedMins: List<Int>): Int {
    if (bedMins.size < 2) return 0
    val t = bedMins.map { ((it - 18 * 60) % 1440 + 1440) % 1440 }
    return t.max() - t.min()
}

/** Píldora con una hora del horario; se toca para escribirla con el teclado. */
@Composable
private fun TimePill(
    color: Color,
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

/** Rótulo de sección para agrupar las tarjetas de "Para ti". */
@Composable
private fun SectionHeader(text: String) {
    Spacer(Modifier.height(22.dp))
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = MaterialTheme.colorScheme.primary
    )
}

/**
 * Plato de macros: cada porción es comida de verdad (emojis de proteína,
 * carbohidratos y grasas) sobre un fondo suave del color del macro. Los
 * porcentajes van en la leyenda, no atravesados sobre el pie. Las porciones
 * se sirven con una animación al cambiar de objetivo.
 */
@Composable
private fun MacroPlate(
    p: Int, c: Int, f: Int,
    cP: Color, cC: Color, cF: Color,
    goalKey: Int
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(goalKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    val textMeasurer = rememberTextMeasurer()
    val rim = MaterialTheme.colorScheme.surfaceContainerHighest
    val well = MaterialTheme.colorScheme.surfaceContainerLowest
    val edge = MaterialTheme.colorScheme.outline
    val emojiSmall = TextStyle(fontSize = 19.sp)
    val emojiBig = TextStyle(fontSize = 26.sp)

    data class MacroSlice(val pct: Int, val color: Color, val food: List<String>)

    val slices = listOf(
        MacroSlice(p, cP, listOf("🍳", "🍗", "🥩")),
        MacroSlice(c, cC, listOf("🍞", "🍚", "🍌")),
        MacroSlice(f, cF, listOf("🥜", "🥑", "🧀"))
    )

    Canvas(Modifier.size(230.dp)) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Plato: base, borde, brillo del aro y pozo interior
        drawCircle(rim, r, center)
        drawCircle(edge.copy(alpha = 0.7f), r, center, style = Stroke(3f))
        drawCircle(Color.White.copy(alpha = 0.05f), r * 0.90f, center, style = Stroke(6f))
        drawCircle(well, r * 0.80f, center)
        drawCircle(edge.copy(alpha = 0.4f), r * 0.80f, center, style = Stroke(2f))

        val foodR = r * 0.76f

        // Fondos suaves de cada porción + arco de acento en el borde
        var start = -90f
        slices.forEach { s ->
            val fullSweep = s.pct / 100f * 360f
            val sweep = (fullSweep * anim.value).coerceAtLeast(0f)
            drawArc(
                color = s.color.copy(alpha = 0.22f),
                startAngle = start,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(center.x - foodR, center.y - foodR),
                size = Size(foodR * 2f, foodR * 2f)
            )
            drawArc(
                color = s.color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(7f),
                topLeft = Offset(center.x - foodR, center.y - foodR),
                size = Size(foodR * 2f, foodR * 2f)
            )
            start += fullSweep
        }

        // Separadores entre porciones (del color del pozo, como cortes)
        var divAngle = -90f
        slices.forEach { s ->
            val rad = Math.toRadians(divAngle.toDouble())
            drawLine(
                color = well,
                start = center,
                end = Offset(
                    center.x + foodR * cos(rad).toFloat(),
                    center.y + foodR * sin(rad).toFloat()
                ),
                strokeWidth = 8f
            )
            divAngle += s.pct / 100f * 360f
        }

        // La comida: emojis servidos sobre cada porción
        if (anim.value > 0.85f) {
            start = -90f
            slices.forEach { s ->
                val fullSweep = s.pct / 100f * 360f
                val count = if (s.pct >= 35) 3 else 2
                for (i in 0 until count) {
                    val angFrac = (i + 1f) / (count + 1f)
                    val ang = Math.toRadians((start + fullSweep * angFrac).toDouble())
                    val isMain = count == 3 && i == 1
                    val rad = foodR * if (isMain) 0.42f else 0.60f
                    val ex = center.x + rad * cos(ang).toFloat()
                    val ey = center.y + rad * sin(ang).toFloat()
                    val layout = textMeasurer.measure(
                        s.food[i % s.food.size],
                        if (isMain || count == 2) emojiBig else emojiSmall
                    )
                    drawText(
                        layout,
                        topLeft = Offset(
                            ex - layout.size.width / 2f,
                            ey - layout.size.height / 2f
                        )
                    )
                }
                start += fullSweep
            }
        }
    }
}

@Composable
private fun MacroLegend(color: Color, label: String, percent: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                "$percent %",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EnergyQuestion(question: String, answer: Int, onAnswer: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            question,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = answer == 1,
            onClick = { onAnswer(1) },
            label = { Text(stringResource(R.string.yes_lbl)) },
            shape = CircleShape
        )
        Spacer(Modifier.width(6.dp))
        FilterChip(
            selected = answer == 0,
            onClick = { onAnswer(0) },
            label = { Text(stringResource(R.string.no_lbl)) },
            shape = CircleShape
        )
    }
}

@Composable
private fun InsightLine(text: String, color: Color?) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(
            "•  ",
            style = MaterialTheme.typography.bodyMedium,
            color = color ?: MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = color ?: MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (color != null) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(
    initialMinutes: Int,
    title: String,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        // Entrada por teclado: el disco de la tarjeta ya cubre el ajuste a ojo,
        // esto es para cuando quieres clavar una hora exacta.
        text = { TimeInput(state = state) },
        confirmButton = {
            Button(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(stringResource(R.string.save_lbl))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/**
 * Tarjeta plegable: cerrada muestra solo título + resumen de una línea
 * (para no abrumar); al tocarla se despliega el contenido completo.
 */
@Composable
private fun RecCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    hint: String? = null,
    content: @Composable () -> Unit
) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!expanded && hint != null) {
                        Text(
                            hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = tint,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (expanded) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    content()
                }
            }
        }
    }
}
