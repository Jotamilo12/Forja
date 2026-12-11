package com.jotam.mispasos.ui.gym

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.RoutineExercise
import java.util.Locale

/* Plantillas de día portadas de la web (id de ejercicio, series).
   Las que empiezan por H_ son de casa con el propio peso y las HB_ de casa
   con banda elástica (v3.9); todas usan ejercicios con ilustración. */
private val DAY_TEMPLATES = mapOf(
    "PUSH" to listOf("bench" to 4, "ohp" to 3, "incline" to 3, "lateral" to 3, "pushdown" to 3, "skull" to 3),
    "PULL" to listOf("bbrow" to 4, "latpulldown" to 4, "cablerow" to 3, "reversefly" to 3, "bbcurl" to 3, "hammer" to 3),
    "LEGS" to listOf("squat" to 4, "rdl" to 3, "legpress" to 3, "legcurl" to 3, "calf" to 3, "legext" to 3),
    "PUSH_B" to listOf("incline" to 4, "seateddb" to 3, "dips" to 3, "cablefly" to 3, "lateral" to 3, "pushdown" to 3),
    "PULL_B" to listOf("deadlift" to 4, "pullup" to 4, "tbarrow" to 3, "reversefly" to 3, "preacher" to 3, "shrug" to 3),
    "LEGS_B" to listOf("legpress" to 4, "glutebridge" to 4, "lunge" to 3, "legcurl" to 3, "calf" to 3, "legext" to 3),
    "UPPER_A" to listOf("bench" to 4, "bbrow" to 4, "ohp" to 3, "latpulldown" to 3, "lateral" to 3, "pushdown" to 3),
    "UPPER_B" to listOf("incline" to 4, "pullup" to 4, "seateddb" to 3, "cablerow" to 3, "bbcurl" to 3, "skull" to 3),
    "LOWER_A" to listOf("squat" to 4, "rdl" to 3, "legext" to 3, "legcurl" to 3, "calf" to 3, "glutebridge" to 3),
    "LOWER_B" to listOf("deadlift" to 4, "legpress" to 3, "lunge" to 3, "legcurl" to 3, "glutebridge" to 3, "calf" to 3),
    "FB_A" to listOf("squat" to 3, "bench" to 3, "latpulldown" to 3, "lateral" to 3, "legcurl" to 3, "crunch" to 3),
    "FB_B" to listOf("rdl" to 3, "ohp" to 3, "cablerow" to 3, "legpress" to 3, "dbcurl" to 3, "cablecrunch" to 3),
    "FB_C" to listOf("lunge" to 3, "incline" to 3, "cablerow" to 3, "glutebridge" to 3, "pushdown" to 3, "legraise" to 3),
    // ── Casa, solo peso corporal ──
    "H_FB_A" to listOf("pushup" to 4, "invrow" to 4, "bwsquat" to 3, "glutebridge" to 3, "benchdip" to 3, "crunch" to 3),
    "H_FB_B" to listOf("declinepushup" to 4, "superman" to 3, "bwlunge" to 3, "standingkickback" to 3, "diamondpushup" to 3, "sideplank" to 3),
    "H_FB_C" to listOf("kneepushup" to 3, "invrow" to 3, "stepup" to 3, "glutebridge" to 3, "donkeycalf" to 3, "legraise" to 3),
    "H_UPPER_A" to listOf("pushup" to 4, "invrow" to 4, "benchdip" to 3, "superman" to 3, "diamondpushup" to 3, "crunch" to 3),
    "H_UPPER_B" to listOf("declinepushup" to 4, "invrow" to 4, "kneepushup" to 3, "benchdip" to 3, "superman" to 3, "sideplank" to 3),
    "H_LOWER_A" to listOf("bwsquat" to 4, "bwlunge" to 3, "glutebridge" to 3, "standingkickback" to 3, "donkeycalf" to 3, "legraise" to 3),
    "H_LOWER_B" to listOf("bwlunge" to 4, "stepup" to 3, "bwsquat" to 3, "glutebridge" to 3, "donkeycalf" to 3, "reversecrunch" to 3),
    // ── Casa con banda elástica ──
    "HB_FB_A" to listOf("bandchestpress" to 4, "bandrow" to 4, "bandsquat" to 3, "glutebridge" to 3, "bandcurl" to 3, "crunch" to 3),
    "HB_FB_B" to listOf("pushup" to 4, "bandpullapart" to 3, "bwlunge" to 3, "standingkickback" to 3, "benchdip" to 3, "sideplank" to 3),
    "HB_FB_C" to listOf("bandcrossover" to 3, "invrow" to 3, "bwsquat" to 3, "glutebridge" to 3, "bandcalf" to 3, "legraise" to 3),
    "HB_UPPER_A" to listOf("bandchestpress" to 4, "bandrow" to 4, "bandpullapart" to 3, "benchdip" to 3, "bandcurl" to 3, "crunch" to 3),
    "HB_UPPER_B" to listOf("pushup" to 4, "invrow" to 4, "bandcrossover" to 3, "diamondpushup" to 3, "bandcurl" to 3, "sideplank" to 3),
    "HB_LOWER_A" to listOf("bandsquat" to 4, "bwlunge" to 3, "glutebridge" to 3, "standingkickback" to 3, "bandcalf" to 3, "legraise" to 3),
    "HB_LOWER_B" to listOf("bwsquat" to 4, "stepup" to 3, "bandsquat" to 3, "glutebridge" to 3, "bandcalf" to 3, "reversecrunch" to 3)
)
private val LOWER_DAYS = setOf(
    "LEGS", "LEGS_B", "LOWER_A", "LOWER_B", "FB_A", "FB_B", "FB_C",
    "H_LOWER_A", "H_LOWER_B", "H_FB_A", "H_FB_B", "H_FB_C",
    "HB_LOWER_A", "HB_LOWER_B", "HB_FB_A", "HB_FB_B", "HB_FB_C"
)

private data class PlanDay(val name: String, val exercises: List<Pair<String, Int>>)
private data class Plan(val splitName: String, val days: List<PlanDay>)

/** Generador de planes de hipertrofia, portado 1:1 de la versión web. */
private fun buildPlan(
    days: Int,
    sex: String,        // "m", "f", "o"
    level: String,      // "beg", "int", "adv"
    time: String,       // "short", "med", "long"
    place: String,      // "gym", "home"
    bands: Boolean,     // solo cuenta si place == "home"
    str: (Int) -> String
): Plan {
    val nEx = when (time) {
        "short" -> 4
        "med" -> 5
        else -> 6
    }
    // En casa hay menos ejercicios disponibles (sin máquinas ni barras), así
    // que el reparto es Full Body o Torso/Pierna: un Push/Pull en casa dejaría
    // los días de tirón casi vacíos.
    val p = if (place == "home") (if (bands) "HB_" else "H_") else ""
    val (dayKeys, splitName, suffixes) = when {
        place == "home" && days <= 2 ->
            Triple(listOf(p + "FB_A", p + "FB_B"), str(R.string.split_fb), listOf(" A", " B"))
        place == "home" && days == 3 -> Triple(
            listOf(p + "FB_A", p + "FB_B", p + "FB_C"),
            str(R.string.split_fb), listOf(" A", " B", " C")
        )
        place == "home" && days == 4 -> Triple(
            listOf(p + "UPPER_A", p + "LOWER_A", p + "UPPER_B", p + "LOWER_B"),
            str(R.string.split_ul), listOf(" A", " A", " B", " B")
        )
        place == "home" && days == 5 -> Triple(
            listOf(p + "UPPER_A", p + "LOWER_A", p + "UPPER_B", p + "LOWER_B", p + "FB_A"),
            str(R.string.split_ulfb), listOf(" A", " A", " B", " B", " C")
        )
        place == "home" -> Triple(
            listOf(p + "UPPER_A", p + "LOWER_A", p + "FB_A", p + "UPPER_B", p + "LOWER_B", p + "FB_C"),
            str(R.string.split_ulfb), listOf(" A", " A", " A", " B", " B", " B")
        )
        days <= 2 -> Triple(listOf("FB_A", "FB_B"), str(R.string.split_fb), listOf(" A", " B"))
        days == 3 && level == "beg" ->
            Triple(listOf("FB_A", "FB_B", "FB_C"), str(R.string.split_fb), listOf(" A", " B", " C"))
        days == 3 ->
            Triple(listOf("PUSH", "PULL", "LEGS"), str(R.string.split_ppl), listOf("", "", ""))
        days == 4 -> Triple(
            listOf("UPPER_A", "LOWER_A", "UPPER_B", "LOWER_B"),
            str(R.string.split_ul), listOf(" A", " A", " B", " B")
        )
        days == 5 -> Triple(
            listOf("PUSH", "PULL", "LEGS", "UPPER_A", "LOWER_B"),
            str(R.string.split_pplul), listOf("", "", "", "", "")
        )
        else -> Triple(
            listOf("PUSH", "PULL", "LEGS", "PUSH_B", "PULL_B", "LEGS_B"),
            str(R.string.split_ppl2), listOf(" A", " A", " A", " B", " B", " B")
        )
    }

    fun dayName(key: String): String {
        val k = key.removePrefix("HB_").removePrefix("H_")
        return when {
            k.startsWith("PUSH") -> str(R.string.day_push)
            k.startsWith("PULL") -> str(R.string.day_pull)
            k.startsWith("LEGS") -> str(R.string.day_legs)
            k.startsWith("UPPER") -> str(R.string.day_upper)
            k.startsWith("LOWER") -> str(R.string.day_lower)
            else -> str(R.string.day_fb)
        }
    }

    val planDays = dayKeys.mapIndexed { i, key ->
        var list = DAY_TEMPLATES.getValue(key).take(nEx).toMutableList()
        // Énfasis en glúteo si la usuaria es mujer y el día trabaja tren inferior
        // (glutebridge: el hip thrust quedó fuera al no tener ilustración)
        if (sex == "f" && key in LOWER_DAYS && list.none { it.first == "glutebridge" }) {
            list[list.size - 1] = "glutebridge" to 4
        }
        // Nivel: principiante 3 series en todo; avanzado +1 en los 2 primeros compuestos
        if (level == "beg") list = list.map { it.first to 3 }.toMutableList()
        if (level == "adv") list = list.mapIndexed { j, e ->
            e.first to if (j < 2) maxOf(e.second, 4) else e.second
        }.toMutableList()
        PlanDay(dayName(key) + suffixes[i], list)
    }
    return Plan(splitName, planDays)
}

@Composable
fun WizardScreen(
    contentPadding: PaddingValues,
    onClose: () -> Unit,
    onPlanAdded: () -> Unit = onClose
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    // Sexo y edad ya están en el perfil de "Para ti": no se vuelven a preguntar
    val profile = remember { Prefs.get(context).userProfile }
    val profileSex = when (profile.gender) {
        Prefs.GENDER_MALE -> "m"
        Prefs.GENDER_FEMALE -> "f"
        Prefs.GENDER_OTHER -> "o"
        else -> null
    }
    val profileAge = profile.age.takeIf { it in 10..100 }

    var step by remember { mutableIntStateOf(0) }
    var place by remember { mutableStateOf("gym") }
    var bands by remember { mutableStateOf(false) }
    var days by remember { mutableIntStateOf(3) }
    var sex by remember { mutableStateOf(profileSex ?: "m") }
    var ageText by remember { mutableStateOf(profileAge?.toString() ?: "") }
    var level by remember { mutableStateOf("beg") }
    var time by remember { mutableStateOf("med") }
    var added by remember { mutableStateOf(false) }

    // La pregunta de las bandas solo aparece si entrenas en casa
    val steps = remember(place) {
        buildList {
            add("place")
            if (place == "home") add("bands")
            add("days")
            if (profileSex == null) add("sex")
            if (profileAge == null) add("age")
            add("level")
            add("time")
        }
    }
    val total = steps.size
    val usingProfile = profileSex != null || profileAge != null

    val strFn: (Int) -> String = { id -> context.getString(id) }
    val plan = remember(step, days, sex, level, time, place, bands) {
        if (step >= total) buildPlan(days, sex, level, time, place, bands, strFn) else null
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (step > 0) step-- else onClose() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.w_back))
            }
            Column {
                Text(
                    stringResource(if (step >= total) R.string.res_title else R.string.w_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (step < total) {
                    Text(
                        stringResource(R.string.w_sub) + "  ·  " + (step + 1) + "/" + total,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (usingProfile) {
                        Text(
                            stringResource(R.string.w_profile_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        when (steps.getOrNull(step)) {
            "place" -> {
                QuestionTitle(stringResource(R.string.q_place))
                OptionRow(
                    stringResource(R.string.place_gym),
                    place == "gym",
                    stringResource(R.string.place_gym_d)
                ) { place = "gym" }
                OptionRow(
                    stringResource(R.string.place_home),
                    place == "home",
                    stringResource(R.string.place_home_d)
                ) { place = "home" }
                NextButton { step++ }
            }
            "bands" -> {
                QuestionTitle(stringResource(R.string.q_bands))
                OptionRow(
                    stringResource(R.string.bands_yes),
                    bands,
                    stringResource(R.string.bands_yes_d)
                ) { bands = true }
                OptionRow(
                    stringResource(R.string.bands_no),
                    !bands,
                    stringResource(R.string.bands_no_d)
                ) { bands = false }
                NextButton { step++ }
            }
            "days" -> {
                QuestionTitle(stringResource(R.string.q_days))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    (2..6).forEachIndexed { i, d ->
                        SegmentedButton(
                            selected = days == d,
                            onClick = { days = d },
                            shape = SegmentedButtonDefaults.itemShape(index = i, count = 5)
                        ) { Text("$d") }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "$days " + stringResource(R.string.days_unit),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                NextButton { step++ }
            }
            "sex" -> {
                QuestionTitle(stringResource(R.string.q_sex))
                OptionRow(stringResource(R.string.sex_m), sex == "m") { sex = "m" }
                OptionRow(stringResource(R.string.sex_f), sex == "f") { sex = "f" }
                OptionRow(stringResource(R.string.sex_o), sex == "o") { sex = "o" }
                NextButton { step++ }
            }
            "age" -> {
                QuestionTitle(stringResource(R.string.q_age))
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                    placeholder = { Text(stringResource(R.string.age_ph)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                NextButton(enabled = (ageText.toIntOrNull() ?: 0) in 10..100) { step++ }
            }
            "level" -> {
                QuestionTitle(stringResource(R.string.q_level))
                OptionRow(
                    stringResource(R.string.lvl_beg),
                    level == "beg",
                    stringResource(R.string.lvl_beg_d)
                ) { level = "beg" }
                OptionRow(
                    stringResource(R.string.lvl_int),
                    level == "int",
                    stringResource(R.string.lvl_int_d)
                ) { level = "int" }
                OptionRow(
                    stringResource(R.string.lvl_adv),
                    level == "adv",
                    stringResource(R.string.lvl_adv_d)
                ) { level = "adv" }
                NextButton { step++ }
            }
            "time" -> {
                QuestionTitle(stringResource(R.string.q_time))
                OptionRow(stringResource(R.string.t_short), time == "short") { time = "short" }
                OptionRow(stringResource(R.string.t_med), time == "med") { time = "med" }
                OptionRow(stringResource(R.string.t_long), time == "long") { time = "long" }
                NextButton { step++ }
            }
            else -> plan?.let { p ->
                Text(
                    p.splitName + " · " + stringResource(R.string.res_week, days) +
                        if (place == "home") {
                            " · " + stringResource(
                                if (bands) R.string.place_home_bands else R.string.place_home
                            )
                        } else "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                p.days.forEachIndexed { idx, day ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    stringResource(R.string.day_prefix, idx + 1, day.name),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                MuscleImage(
                                    groups = day.exercises
                                        .map { ExerciseCatalog.groupOf(it.first) }
                                        .toSet(),
                                    size = 48.dp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            day.exercises.forEach { (ex, sets) ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ExercisePicto(exercise = ex, size = 30.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        ExerciseCatalog.nameOf(ex, locale),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        stringResource(R.string.series_count, sets),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Text(
                    stringResource(if (place == "home") R.string.res_home else R.string.res_hyp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (level == "beg") {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.res_beg),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if ((ageText.toIntOrNull() ?: 0) >= 40) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.res_age),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(16.dp))
                if (added) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.plan_added),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onPlanAdded, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.see_routines))
                    }
                } else {
                    Button(
                        onClick = {
                            // El nombre lleva el número de día para que las
                            // rutinas queden en el orden del plan (la lista se
                            // ordena por nombre) y se sepa por dónde seguir.
                            GymActions.savePlan(
                                context,
                                p.days.mapIndexed { idx, day ->
                                    context.getString(
                                        R.string.day_prefix, idx + 1, day.name
                                    ) to day.exercises.map { (ex, sets) ->
                                        RoutineExercise(
                                            routineId = 0, exercise = ex,
                                            grp = ExerciseCatalog.groupOf(ex),
                                            targetSets = sets, ord = 0
                                        )
                                    }
                                }
                            )
                            added = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.add_plan), fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { step = 0; added = false }) {
                        Text(stringResource(R.string.redo))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuestionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    description: String? = null,
    onClick: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column {
                Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (description != null) {
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NextButton(enabled: Boolean = true, onClick: () -> Unit) {
    Spacer(Modifier.height(20.dp))
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.w_next), fontWeight = FontWeight.Bold)
    }
}
