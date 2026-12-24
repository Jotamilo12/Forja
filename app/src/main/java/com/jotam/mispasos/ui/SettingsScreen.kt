package com.jotam.mispasos.ui

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jotam.mispasos.BuildConfig
import com.jotam.mispasos.R
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val prefs = remember { Prefs.get(context) }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    val goal by prefs.goalFlow.collectAsStateWithLifecycle(initialValue = prefs.goal)
    val goalDistance by prefs.goalDistanceFlow
        .collectAsStateWithLifecycle(initialValue = prefs.goalDistanceM)
    val goalType by prefs.goalTypeFlow.collectAsStateWithLifecycle(initialValue = prefs.goalType)
    val goalPeriod by prefs.goalPeriodFlow.collectAsStateWithLifecycle(initialValue = prefs.goalPeriod)
    // Los widgets muestran la meta: se redibujan al cambiarla, sin esperar pasos
    LaunchedEffect(goal, goalDistance, goalType, goalPeriod) {
        withContext(Dispatchers.IO) { WidgetUpdater.update(context) }
    }
    val themeMode by prefs.themeModeFlow.collectAsStateWithLifecycle(initialValue = prefs.themeMode)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        SectionCard(stringResource(R.string.settings_goal)) {
            // Tipo de meta: pasos o distancia
            val typeOptions = listOf(
                Prefs.GOAL_TYPE_STEPS to stringResource(R.string.metric_steps),
                Prefs.GOAL_TYPE_DISTANCE to stringResource(R.string.stat_distance)
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                typeOptions.forEachIndexed { i, (type, label) ->
                    SegmentedButton(
                        selected = goalType == type,
                        onClick = { prefs.goalType = type },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = typeOptions.size)
                    ) { Text(label) }
                }
            }
            Spacer(Modifier.height(14.dp))

            if (goalType == Prefs.GOAL_TYPE_DISTANCE) {
                // Distancia en km, de a 0,1 km
                GoalKmField(
                    valueMeters = goalDistance,
                    min = Prefs.MIN_GOAL_METERS,
                    max = Prefs.MAX_GOAL_METERS,
                    locale = locale,
                    onCommit = { prefs.goalDistanceM = it }
                )
            } else {
                GoalNumberField(
                    value = goal,
                    min = Prefs.MIN_GOAL_STEPS,
                    max = Prefs.MAX_GOAL_STEPS,
                    step = 500,
                    onCommit = { prefs.goal = it }
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.goal_period_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            val periodOptions = listOf(
                Prefs.PERIOD_DAILY to stringResource(R.string.period_day),
                Prefs.PERIOD_WEEKLY to stringResource(R.string.period_week),
                Prefs.PERIOD_MONTHLY to stringResource(R.string.period_month),
                Prefs.PERIOD_YEARLY to stringResource(R.string.period_year)
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                periodOptions.forEachIndexed { i, (period, label) ->
                    SegmentedButton(
                        selected = goalPeriod == period,
                        onClick = { prefs.goalPeriod = period },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = periodOptions.size)
                    ) { Text(label) }
                }
            }
            Spacer(Modifier.height(8.dp))
            val hint = when (goalPeriod) {
                Prefs.PERIOD_WEEKLY -> stringResource(R.string.goal_hint_weekly)
                Prefs.PERIOD_MONTHLY -> stringResource(R.string.goal_hint_monthly)
                Prefs.PERIOD_YEARLY -> stringResource(R.string.goal_hint_yearly)
                else -> stringResource(R.string.goal_hint_daily)
            }
            Text(
                hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))
        SectionCard(stringResource(R.string.settings_theme)) {
            val options = listOf(
                Prefs.THEME_SYSTEM to stringResource(R.string.theme_system),
                Prefs.THEME_LIGHT to stringResource(R.string.theme_light),
                Prefs.THEME_DARK to stringResource(R.string.theme_dark)
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = themeMode == mode,
                        onClick = { prefs.themeMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = options.size)
                    ) { Text(label) }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard(stringResource(R.string.settings_language)) {
            val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            val options = listOf(
                "" to stringResource(R.string.lang_system),
                "es" to "Español",
                "en" to "English"
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { i, (tag, label) ->
                    SegmentedButton(
                        selected = if (tag.isEmpty()) currentTag.isEmpty() else currentTag.startsWith(tag),
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(
                                if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList()
                                else LocaleListCompat.forLanguageTags(tag)
                            )
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = options.size)
                    ) { Text(label) }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard(stringResource(R.string.backup_title)) { BackupSection() }

        Spacer(Modifier.height(12.dp))
        SectionCard(stringResource(R.string.about_title)) {
            Text(
                stringResource(R.string.about_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.about_credit),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/jotamilo12"))
                        )
                    }
                }
            )
            // Créditos de los dibujos de Entreno: solo si van dentro de la app
            if (BuildConfig.WORKOUT_ENABLED) {
                Text(
                    stringResource(R.string.exfig_credit),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://everkinetic.com"))
                            )
                        }
                    }
                )
                Text(
                    stringResource(R.string.musfig_credit),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://wger.de"))
                            )
                        }
                    }
                )
            }
            Text(
                stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Botón −/+ que se repite mientras se mantenga presionado
 * (un toque = un paso; sostenido = sube o baja continuamente).
 */
@Composable
private fun RepeatIconButton(
    icon: ImageVector,
    description: String,
    onStep: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val step by rememberUpdatedState(onStep)
    // En pantallas con scroll, el "press" de un toque rápido puede perderse
    // (Android lo retrasa para distinguirlo de un scroll), así que el toque
    // corto SIEMPRE entra por onClick; el bucle solo cubre el mantener
    // presionado, y la bandera evita duplicar el paso al soltar.
    var repeated by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(450)
            while (true) {
                repeated = true
                step()
                delay(90)
            }
        } else {
            repeated = false
        }
    }
    FilledTonalIconButton(
        onClick = { if (!repeated) step() },
        interactionSource = source
    ) {
        Icon(icon, contentDescription = description)
    }
}

/**
 * Meta con teclado numérico y botones −/+ (de a `step`, sostenibles).
 */
@Composable
private fun GoalNumberField(
    value: Int,
    min: Int,
    max: Int,
    step: Int,
    onCommit: (Int) -> Unit
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    val focusManager = LocalFocusManager.current
    val current by rememberUpdatedState(value)
    val commitText = {
        val v = (text.toIntOrNull() ?: value).coerceIn(min, max)
        text = v.toString()
        onCommit(v)
        focusManager.clearFocus()
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RepeatIconButton(Icons.Filled.Remove, "-$step") {
            onCommit((current - step).coerceIn(min, max))
        }
        Spacer(Modifier.width(10.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.filter { c -> c.isDigit() }.take(6) },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { commitText() }),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        RepeatIconButton(Icons.Filled.Add, "+$step") {
            onCommit((current + step).coerceIn(min, max))
        }
    }
}

/**
 * Meta de distancia en kilómetros con un decimal (de a 0,1 km),
 * guardada internamente en metros.
 */
@Composable
private fun GoalKmField(
    valueMeters: Int,
    min: Int,
    max: Int,
    locale: Locale,
    onCommit: (Int) -> Unit
) {
    fun fmtKm(m: Int) = String.format(locale, "%.1f", m / 1000.0)
    var text by remember(valueMeters) { mutableStateOf(fmtKm(valueMeters)) }
    val focusManager = LocalFocusManager.current
    val current by rememberUpdatedState(valueMeters)
    val commitText = {
        val km = text.replace(',', '.').toDoubleOrNull()
        val v = if (km != null) (km * 1000).roundToInt().coerceIn(min, max) else valueMeters
        text = fmtKm(v)
        onCommit(v)
        focusManager.clearFocus()
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RepeatIconButton(Icons.Filled.Remove, "-0.1 km") {
            onCommit((current - 100).coerceIn(min, max))
        }
        Spacer(Modifier.width(10.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { v ->
                text = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(6)
            },
            singleLine = true,
            suffix = { Text("km", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { commitText() }),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        RepeatIconButton(Icons.Filled.Add, "+0.1 km") {
            onCommit((current + 100).coerceIn(min, max))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
