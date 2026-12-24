package com.jotam.mispasos.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.DayTotal
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.goalAverage
import com.jotam.mispasos.data.goalPercent
import com.jotam.mispasos.data.stepsToKcal
import com.jotam.mispasos.data.stepsToKm
import com.jotam.mispasos.service.StepCounterService
import com.jotam.mispasos.service.hasActivityRecognitionPermission
import com.jotam.mispasos.service.trackingPermissions
import com.jotam.mispasos.ui.components.CelebrationOverlay
import com.jotam.mispasos.ui.components.NeonProgressBar
import com.jotam.mispasos.ui.components.WeekCircles
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** ¿Android aún puede volver a preguntar por el permiso de actividad física? */
private fun canAskAgain(context: Context): Boolean = context.findActivity()?.let {
    ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.ACTIVITY_RECOGNITION)
} ?: true

/** Un dato del historial junto al día al que corresponde. */
private data class OnDay(val day: Long, val steps: Long)

@Composable
fun HomeScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember { Prefs.get(context) }
    val dao = remember { StepDatabase.get(context).dao() }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }

    // Se actualiza solo al pasar la medianoche
    val todayEpoch = rememberTodayEpoch()
    // Cada total va con su día: al cambiar la fecha, el de ayer no debe pasar por
    // el de hoy ni un instante (celebraría de nuevo la meta ya cumplida).
    val dayTotal by remember(todayEpoch) {
        dao.totalForDay(todayEpoch).map { OnDay(todayEpoch, it) }
    }.collectAsStateWithLifecycle(initialValue = OnDay(todayEpoch, 0L))
    val steps = if (dayTotal.day == todayEpoch) dayTotal.steps else 0L
    val goalSteps by prefs.effectiveGoalFlow
        .collectAsStateWithLifecycle(initialValue = prefs.effectiveGoalSteps)
    val goalType by prefs.goalTypeFlow.collectAsStateWithLifecycle(initialValue = prefs.goalType)
    val goalDistanceM by prefs.goalDistanceFlow
        .collectAsStateWithLifecycle(initialValue = prefs.goalDistanceM)
    val goalPeriod by prefs.goalPeriodFlow
        .collectAsStateWithLifecycle(initialValue = prefs.goalPeriod)
    // Perfil para métricas personalizadas (zancada y calorías)
    val profile by prefs.userProfileFlow
        .collectAsStateWithLifecycle(initialValue = prefs.userProfile)

    var hasPermission by remember { mutableStateOf(hasActivityRecognitionPermission(context)) }
    var permissionBlocked by remember { mutableStateOf(prefs.permissionBlocked) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasPermission = hasActivityRecognitionPermission(context)
        permissionBlocked = !hasPermission && !canAskAgain(context)
        prefs.permissionBlocked = permissionBlocked
        if (hasPermission) StepCounterService.start(context)
    }
    // Al volver a la app se mira otra vez: el permiso pudo cambiar en los ajustes
    // del sistema, y el servicio pudo haberse detenido.
    LifecycleResumeEffect(Unit) {
        hasPermission = hasActivityRecognitionPermission(context)
        if (hasPermission || canAskAgain(context)) {
            permissionBlocked = false
            prefs.permissionBlocked = false
        }
        if (hasPermission) StepCounterService.start(context)
        onPauseOrDispose { }
    }

    // Total de todo el historial: cambia también cuando anotas una caminata a
    // mano en un día pasado, y así la semana y la racha se recalculan (mirando
    // solo los pasos de hoy se quedaban con el dato viejo).
    val allSteps by remember { dao.totalAllFlow() }
        .collectAsStateWithLifecycle(initialValue = 0L)

    val week by produceState(initialValue = emptyList<DayTotal>(), todayEpoch, allSteps) {
        value = dao.dailyTotals(todayEpoch - 6, todayEpoch)
    }

    // Promedio diario del período en curso, para metas por promedio
    val averageOnDay by produceState(OnDay(todayEpoch, 0L), todayEpoch, allSteps, goalPeriod) {
        value = OnDay(
            todayEpoch,
            if (goalPeriod == Prefs.PERIOD_DAILY) 0L else dao.goalAverage(goalPeriod, todayEpoch)
        )
    }
    val periodAverage = if (averageOnDay.day == todayEpoch) averageOnDay.steps else 0L
    // El de la tarjeta de la semana sale de la misma cuenta
    val weekAverage by produceState(0L, todayEpoch, allSteps) {
        value = dao.goalAverage(Prefs.PERIOD_WEEKLY, todayEpoch)
    }

    val currentValue = if (goalPeriod == Prefs.PERIOD_DAILY) steps else periodAverage
    val fraction = currentValue.toFloat() / goalSteps.coerceAtLeast(1)
    val percent = goalPercent(currentValue, goalSteps)

    // Celebración una sola vez al día al llegar al 100 %
    var showCelebration by remember { mutableStateOf(false) }
    LaunchedEffect(fraction, todayEpoch) {
        if (fraction >= 1f && steps > 0 && prefs.lastCelebratedDay != todayEpoch) {
            prefs.lastCelebratedDay = todayEpoch
            showCelebration = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.tab_today),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            val dateText = remember(todayEpoch, locale) {
                LocalDate.ofEpochDay(todayEpoch)
                    .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
            }
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hasPermission) {
                Spacer(Modifier.height(16.dp))
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.permission_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(
                                if (permissionBlocked) R.string.permission_blocked_body
                                else R.string.permission_body
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            if (permissionBlocked) {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        )
                                    )
                                }
                            } else {
                                permissionLauncher.launch(trackingPermissions())
                            }
                        }) {
                            Text(
                                stringResource(
                                    if (permissionBlocked) R.string.permission_open_settings
                                    else R.string.permission_button
                                )
                            )
                        }
                    }
                }
            }

            // Número gigante + barra de progreso neón + porcentaje
            Spacer(Modifier.height(28.dp))
            val animSteps by animateIntAsState(
                targetValue = steps.toInt(),
                animationSpec = tween(800),
                label = "steps"
            )
            // Con meta por distancia todo se muestra en km: "0,2" grande y "/2,0 km" abajo
            val distanceGoal = goalType == Prefs.GOAL_TYPE_DISTANCE
            Text(
                text = if (distanceGoal) "%.1f".format(locale, stepsToKm(animSteps.toLong(), profile))
                       else nf.format(animSteps),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            val goalText = if (distanceGoal) {
                "/" + "%.1f km".format(locale, goalDistanceM / 1000.0)
            } else {
                "/" + nf.format(goalSteps) + " " + stringResource(R.string.today_steps)
            }
            Text(
                text = goalText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            NeonProgressBar(progress = fraction)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avgText = if (distanceGoal) "%.1f km".format(locale, stepsToKm(periodAverage, profile))
                              else nf.format(periodAverage)
                val caption = when (goalPeriod) {
                    Prefs.PERIOD_WEEKLY -> stringResource(R.string.avg_weekly, avgText)
                    Prefs.PERIOD_MONTHLY -> stringResource(R.string.avg_monthly, avgText)
                    Prefs.PERIOD_YEARLY -> stringResource(R.string.avg_yearly, avgText)
                    else -> stringResource(R.string.goal_caption_daily)
                }
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.percent_value, percent),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    // Verde al cumplir la meta, como los anillos completados
                    color = if (fraction >= 1f) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.primary
                )
            }

            // Racha estilo Duolingo: días seguidos cumpliendo la meta.
            // Sigue "viva" hasta medianoche aunque hoy aún no se cumpla.
            val streakInfo by produceState(
                initialValue = 0 to false, todayEpoch, allSteps, goalSteps
            ) {
                val totals = dao.dailyTotals(todayEpoch - 400, todayEpoch)
                    .associate { it.day to it.steps }
                val todayMet = (totals[todayEpoch] ?: 0L) >= goalSteps
                var s = 0
                var d = if (todayMet) todayEpoch else todayEpoch - 1
                while ((totals[d] ?: 0L) >= goalSteps) { s++; d-- }
                value = s to todayMet
            }
            val (streakDays, streakToday) = streakInfo
            if (streakDays > 0) {
                Spacer(Modifier.height(14.dp))
                val streakColor =
                    if (streakToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(streakColor.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = streakColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        when {
                            !streakToday -> stringResource(R.string.streak_risk, streakDays)
                            streakDays == 1 -> stringResource(R.string.streak_first)
                            else -> stringResource(R.string.streak_active, streakDays)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = streakColor
                    )
                }
            }

            // Distancia · calorías · tiempo
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem(
                    icon = Icons.Outlined.Straighten,
                    tint = MaterialTheme.colorScheme.secondary,
                    value = "%.2f".format(locale, stepsToKm(steps, profile)),
                    label = stringResource(R.string.unit_km)
                )
                StatItem(
                    icon = Icons.Outlined.LocalFireDepartment,
                    tint = Color(0xFFFB923C),
                    value = nf.format(stepsToKcal(steps, profile).roundToInt()),
                    label = stringResource(R.string.unit_kcal)
                )
                StatItem(
                    icon = Icons.Outlined.Schedule,
                    tint = MaterialTheme.colorScheme.tertiary,
                    value = (steps / 100).let { m -> if (m >= 60) "${m / 60} h ${m % 60}" else "$m" },
                    label = stringResource(R.string.unit_min)
                )
            }

            // Promedio semanal + anillos de la semana en curso (lunes a domingo)
            Spacer(Modifier.height(28.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val days = remember(todayEpoch) {
                        val monday = LocalDate.ofEpochDay(todayEpoch).with(DayOfWeek.MONDAY)
                        (0L..6L).map { monday.plusDays(it) }
                    }
                    val totals = week.associate { it.day to it.steps }
                    Text(
                        text = stringResource(R.string.daily_average, nf.format(weekAverage)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(16.dp))
                    WeekCircles(days = days, totals = totals, goal = goalSteps, locale = locale)
                }
            }

            // Frase del día, como cita al pie de la pantalla
            Spacer(Modifier.height(32.dp))
            Text(
                "“" + roastOfTheDay(profile.gender, todayEpoch, locale) + "”",
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(24.dp))
        }

        if (showCelebration) {
            CelebrationOverlay(steps = steps) { showCelebration = false }
        }
    }
}

@Composable
private fun StatItem(icon: ImageVector, tint: Color, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
