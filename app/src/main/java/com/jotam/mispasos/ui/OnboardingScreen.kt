package com.jotam.mispasos.ui

import android.annotation.SuppressLint
import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jotam.mispasos.R
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.logWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

private const val LOC_NONE = 0
private const val LOC_FETCHING = 1
private const val LOC_OK = 2
private const val LOC_FAIL = 3

/**
 * Perfil local al primer inicio: edad, género y ubicación (opcional) para
 * personalizar las recomendaciones de "Para ti". Nada sale del teléfono.
 */
@Composable
fun OnboardingScreen() {
    val context = LocalContext.current
    val prefs = remember { Prefs.get(context) }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(prefs.userName) }
    var ageText by remember {
        mutableStateOf(if (prefs.userAge > 0) prefs.userAge.toString() else "")
    }
    var gender by remember { mutableIntStateOf(prefs.userGender) }
    var weightText by remember {
        mutableStateOf(
            prefs.userWeightKg.takeIf { !it.isNaN() }?.let {
                if (it % 1f == 0f) it.toInt().toString() else it.toString()
            } ?: ""
        )
    }
    var heightText by remember {
        mutableStateOf(
            prefs.userHeightCm.takeIf { !it.isNaN() }?.let {
                if (it % 1f == 0f) it.toInt().toString() else it.toString()
            } ?: ""
        )
    }
    var fatText by remember {
        mutableStateOf(
            prefs.userBodyFat.takeIf { !it.isNaN() }?.let {
                if (it % 1f == 0f) it.toInt().toString() else it.toString()
            } ?: ""
        )
    }
    var goal by remember { mutableIntStateOf(prefs.userGoal) }
    var locStatus by remember {
        mutableIntStateOf(if (!prefs.userLat.isNaN()) LOC_OK else LOC_NONE)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            locStatus = LOC_FETCHING
            scope.launch {
                val loc = getCoarseLocation(context)
                if (loc != null) {
                    prefs.userLat = loc.latitude.toFloat()
                    prefs.userLon = loc.longitude.toFloat()
                    locStatus = LOC_OK
                } else {
                    locStatus = LOC_FAIL
                }
            }
        } else {
            locStatus = LOC_FAIL
        }
    }

    val age = ageText.toIntOrNull()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(56.dp))
        Text(
            stringResource(R.string.onb_welcome),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.onb_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = {
                Text(
                    stringResource(R.string.your_name) + " " +
                        stringResource(R.string.onb_optional)
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = ageText,
            onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
            label = { Text(stringResource(R.string.onb_age)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.onb_gender),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        val genderOptions = listOf(
            Prefs.GENDER_MALE to stringResource(R.string.gender_male),
            Prefs.GENDER_FEMALE to stringResource(R.string.gender_female),
            Prefs.GENDER_OTHER to stringResource(R.string.gender_other)
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            genderOptions.forEachIndexed { i, (g, label) ->
                SegmentedButton(
                    selected = gender == g,
                    onClick = { gender = g },
                    shape = SegmentedButtonDefaults.itemShape(index = i, count = genderOptions.size)
                ) { Text(label) }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = weightText,
                onValueChange = {
                    weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5)
                },
                label = { Text(stringResource(R.string.onb_weight)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.size(10.dp))
            OutlinedTextField(
                value = heightText,
                onValueChange = {
                    heightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5)
                },
                label = { Text(stringResource(R.string.onb_height)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = fatText,
            onValueChange = {
                fatText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(4)
            },
            label = { Text(stringResource(R.string.onb_bodyfat)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.onb_bodyfat_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.onb_goal),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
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
                        selected = goal == g,
                        onClick = { goal = g },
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

        Spacer(Modifier.height(18.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.onb_location),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.onb_location_why),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        enabled = locStatus != LOC_FETCHING
                    ) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.onb_use_location))
                    }
                    Spacer(Modifier.size(12.dp))
                    when (locStatus) {
                        LOC_FETCHING -> CircularProgressIndicator(
                            modifier = Modifier.size(20.dp), strokeWidth = 2.dp
                        )
                        LOC_OK -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                stringResource(R.string.onb_location_ok),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LOC_FAIL -> Text(
                            stringResource(R.string.onb_location_fail),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = {
                prefs.userName = name.trim()
                prefs.userAge = age ?: 0
                prefs.userGender = gender
                prefs.userWeightKg =
                    weightText.replace(',', '.').toFloatOrNull() ?: Float.NaN
                // Primer punto de la gráfica de peso
                logWeight(context, prefs.userWeightKg)
                prefs.userHeightCm =
                    heightText.replace(',', '.').toFloatOrNull() ?: Float.NaN
                prefs.userBodyFat =
                    fatText.replace(',', '.').toFloatOrNull() ?: Float.NaN
                prefs.userGoal = goal
                prefs.profileVer = Prefs.PROFILE_VER_CURRENT
                prefs.profileDone = true
            },
            enabled = age != null && age in 5..110 && gender >= 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.onb_start), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.about_credit),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .clickable {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/jotamilo12"))
                        )
                    }
                }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@SuppressLint("MissingPermission")
private suspend fun getCoarseLocation(context: Context): Location? = withContext(Dispatchers.IO) {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(
        LocationManager.NETWORK_PROVIDER,
        LocationManager.GPS_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )
    for (p in providers) {
        try {
            lm.getLastKnownLocation(p)?.let { return@withContext it }
        } catch (_: Exception) {
        }
    }
    // Sin lectura previa: pedir una nueva (API 30+)
    if (Build.VERSION.SDK_INT >= 30) {
        try {
            suspendCancellableCoroutine { cont ->
                lm.getCurrentLocation(
                    LocationManager.NETWORK_PROVIDER, null, context.mainExecutor
                ) { loc -> if (cont.isActive) cont.resume(loc) }
            }
        } catch (_: Exception) {
            null
        }
    } else {
        null
    }
}
