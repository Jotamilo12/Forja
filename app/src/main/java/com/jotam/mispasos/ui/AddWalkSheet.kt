package com.jotam.mispasos.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ManualWalk
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.metersToSteps
import com.jotam.mispasos.data.stepsToKm
import com.jotam.mispasos.data.strideMetersOf
import com.jotam.mispasos.data.walkEndsInFuture
import com.jotam.mispasos.data.walkMinutes
import com.jotam.mispasos.data.walkStart
import com.jotam.mispasos.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToLong

private const val UNIT_KM = 0
private const val UNIT_M = 1
private const val UNIT_STEPS = 2

/** Tope de cordura: nadie camina un millón de pasos de una sentada. */
private const val MAX_MANUAL_STEPS = 200_000L

private const val MILLIS_PER_DAY = 86_400_000L

/**
 * Scope propio para guardar y borrar caminatas. El `rememberCoroutineScope`
 * de la hoja se cancela en cuanto la hoja sale de la composición, así que
 * "guardar y cerrar" mataba la escritura antes de que llegara a la base de
 * datos. Este vive lo que vive el proceso.
 */
private val walkIo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/**
 * Hoja para anotar una caminata que el contador se perdió: saliste sin el
 * teléfono, sabes más o menos cuántos kilómetros anduviste y no quieres
 * perderlos. La distancia se convierte a pasos con tu zancada (estatura y
 * sexo del perfil) y se reparte por horas desde la hora que indiques.
 *
 * Se abre desde Reportes: [initialDay] es el día que estás viendo e
 * [initialMin] la hora de la barra que tocaste en el gráfico, así no hay que
 * volver a elegirlos. Ambos se pueden cambiar aquí dentro de todas formas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWalkSheet(
    initialDay: Long? = null,
    initialMin: Int? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val prefs = remember { Prefs.get(context) }
    val dao = remember { StepDatabase.get(context).dao() }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val profile by prefs.userProfileFlow
        .collectAsStateWithLifecycle(initialValue = prefs.userProfile)
    val recent by remember { dao.recentManualWalks(10) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LifecycleResumeEffect(Unit) {
        now = LocalDateTime.now()
        onPauseOrDispose { }
    }
    val today = now.toLocalDate().toEpochDay()

    var unit by remember { mutableIntStateOf(UNIT_KM) }
    var amount by remember { mutableStateOf("") }
    // Lo que el usuario eligió; null = aún no, y se propone a partir de la duración
    var chosenDay by remember { mutableStateOf(initialDay?.takeIf { it < today }) }
    var chosenMin by remember { mutableStateOf(initialMin) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val value = amount.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
    val meters = when (unit) {
        UNIT_KM -> value * 1000.0
        UNIT_M -> value
        else -> 0.0
    }
    val steps = when (unit) {
        UNIT_STEPS -> value.roundToLong()
        else -> metersToSteps(meters, profile)
    }.coerceIn(0L, MAX_MANUAL_STEPS)
    val minutes = ((steps + Prefs.CADENCE_STEPS_PER_MIN - 1) / Prefs.CADENCE_STEPS_PER_MIN).toInt()

    val start = walkStart(now, if (steps > 0L) walkMinutes(steps) else 0, chosenDay, chosenMin)
    val day = start.day
    val startMin = start.startMin
    val endsInFuture = steps > 0L && walkEndsInFuture(start, walkMinutes(steps), now)

    val timeFmt = remember(locale) {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
    }
    val dateFmt = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    fun timeText(min: Int) = LocalTime.of(min / 60, min % 60).format(timeFmt)
    fun dayText(d: Long) = when (d) {
        today -> context.getString(R.string.walk_today)
        today - 1 -> context.getString(R.string.walk_yesterday)
        else -> LocalDate.ofEpochDay(d).format(dateFmt)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                stringResource(R.string.add_walk_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.add_walk_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ---- Cuánto ----
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(R.string.walk_amount),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    UNIT_KM to stringResource(R.string.walk_unit_km),
                    UNIT_M to stringResource(R.string.walk_unit_m),
                    UNIT_STEPS to stringResource(R.string.walk_unit_steps)
                ).forEach { (u, label) ->
                    FilterChip(
                        selected = unit == u,
                        onClick = { unit = u },
                        label = { Text(label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { new ->
                    // Los pasos son enteros; km y metros admiten decimales
                    amount = if (unit == UNIT_STEPS) new.filter(Char::isDigit).take(6)
                             else new.filter { it.isDigit() || it == '.' || it == ',' }.take(7)
                },
                singleLine = true,
                label = {
                    Text(
                        stringResource(
                            when (unit) {
                                UNIT_KM -> R.string.walk_unit_km
                                UNIT_M -> R.string.walk_unit_m
                                else -> R.string.walk_unit_steps
                            }
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (unit == UNIT_STEPS) KeyboardType.Number else KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (steps > 0L) {
                Spacer(Modifier.height(10.dp))
                Text(
                    if (unit == UNIT_STEPS) {
                        stringResource(
                            R.string.walk_preview_steps,
                            "%.2f".format(locale, stepsToKm(steps, profile)),
                            minutes
                        )
                    } else {
                        stringResource(R.string.walk_preview_dist, nf.format(steps), minutes)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                val stride = "%.2f".format(locale, strideMetersOf(profile))
                Text(
                    if (profile.heightCm == null) stringResource(R.string.walk_stride_default, stride)
                    else stringResource(R.string.walk_stride, stride),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ---- Cuándo ----
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(R.string.walk_when),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = day == today,
                    onClick = { chosenDay = today },
                    label = {
                        Text(
                            stringResource(R.string.walk_today),
                            Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = day == today - 1,
                    onClick = { chosenDay = today - 1 },
                    label = {
                        Text(
                            stringResource(R.string.walk_yesterday),
                            Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = day < today - 1,
                    onClick = { showDatePicker = true },
                    label = {
                        Text(
                            if (day < today - 1) dayText(day)
                            else stringResource(R.string.walk_other_day),
                            Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.walk_start_at, timeText(startMin)))
            }
            if (endsInFuture) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.walk_ends_in_future),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    val walk = ManualWalk(
                        day = day,
                        startMin = startMin,
                        steps = steps,
                        meters = if (unit == UNIT_STEPS) 0L else meters.roundToLong(),
                        createdAt = System.currentTimeMillis()
                    )
                    walkIo.launch {
                        dao.addManualWalk(walk)
                        WidgetUpdater.update(appContext)
                    }
                    onDismiss()
                },
                enabled = steps > 0L && !endsInFuture,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.walk_add)) }

            // ---- Caminatas ya anotadas (para poder deshacer) ----
            if (recent.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                HorizontalDivider()
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.walk_recent),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.walk_recent_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                recent.forEach { walk ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${dayText(walk.day)} · ${timeText(walk.startMin)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            val km = if (walk.meters > 0L) walk.meters / 1000.0
                                     else stepsToKm(walk.steps, profile)
                            Text(
                                nf.format(walk.steps) + " " + stringResource(R.string.today_steps) +
                                    " · " + "%.2f km".format(locale, km),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            walkIo.launch {
                                dao.removeManualWalk(walk)
                                WidgetUpdater.update(appContext)
                            }
                        }) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.walk_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = startMin / 60,
            initialMinute = startMin % 60,
            is24Hour = DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.walk_time_title)) },
            // TimeInput (escribir la hora) en vez del reloj: cabe en el diálogo
            // y es más rápido cuando ya sabes que saliste 7:30
            text = { TimeInput(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    chosenMin = timeState.hour * 60 + timeState.minute
                    showTimePicker = false
                }) { Text(stringResource(R.string.save_lbl)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = day * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        // Nunca hacia el futuro: los pasos que no has dado no cuentan
                        chosenDay = (it / MILLIS_PER_DAY).coerceAtMost(today)
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.save_lbl)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) { DatePicker(state = dateState) }
    }
}
