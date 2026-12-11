package com.jotam.mispasos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jotam.mispasos.R
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.UserProfile
import com.jotam.mispasos.data.logWeight
import java.util.Locale

private fun fmtField(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString()
    else String.format(Locale.getDefault(), "%.1f", v)

private fun parseField(s: String): Float =
    s.trim().replace(',', '.').toFloatOrNull() ?: Float.NaN

/**
 * Hoja inferior para actualizar el perfil sin salir de "Para ti"
 * (antes se relanzaba el asistente inicial completo).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(prefs: Prefs, profile: UserProfile, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(if (profile.age > 0) profile.age.toString() else "") }
    var gender by remember { mutableIntStateOf(profile.gender) }
    var weight by remember { mutableStateOf(profile.weightKg?.let(::fmtField) ?: "") }
    var height by remember { mutableStateOf(profile.heightCm?.let(::fmtField) ?: "") }
    var bodyFat by remember { mutableStateOf(profile.bodyFat?.let(::fmtField) ?: "") }
    var goal by remember { mutableIntStateOf(profile.goal) }

    val decimalFilter = { v: String ->
        v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(6)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(
                stringResource(R.string.profile_edit),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.edit_profile_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                singleLine = true,
                label = { Text(stringResource(R.string.your_name)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it.filter(Char::isDigit).take(3) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.onb_age)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = decimalFilter(it) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.onb_weight)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = decimalFilter(it) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.onb_height)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = bodyFat,
                    onValueChange = { bodyFat = decimalFilter(it) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.onb_bodyfat)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.onb_gender),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Prefs.GENDER_MALE to stringResource(R.string.gender_male),
                    Prefs.GENDER_FEMALE to stringResource(R.string.gender_female),
                    Prefs.GENDER_OTHER to stringResource(R.string.gender_other)
                ).forEach { (g, label) ->
                    FilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = {
                            Text(label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.onb_goal),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            listOf(
                Prefs.GOAL_LOSE to stringResource(R.string.goal_lose),
                Prefs.GOAL_MAINTAIN to stringResource(R.string.goal_maintain),
                Prefs.GOAL_GAIN to stringResource(R.string.goal_gain),
                Prefs.GOAL_RECOMP to stringResource(R.string.goal_recomp)
            ).chunked(2).forEach { rowOptions ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowOptions.forEach { (g, label) ->
                        FilterChip(
                            selected = goal == g,
                            onClick = { goal = g },
                            label = {
                                Text(label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.edit_profile_other),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    prefs.userName = name.trim()
                    age.toIntOrNull()?.let { prefs.userAge = it.coerceIn(5, 120) }
                    prefs.userGender = gender
                    prefs.userWeightKg = parseField(weight)
                    // El peso que escribes aquí también es un pesaje de hoy
                    logWeight(context, parseField(weight))
                    prefs.userHeightCm = parseField(height)
                    prefs.userBodyFat = parseField(bodyFat)
                    prefs.userGoal = goal
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.save_changes)) }
            Spacer(Modifier.height(28.dp))
        }
    }
}
