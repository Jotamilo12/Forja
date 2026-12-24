package com.jotam.mispasos.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Perfil local del usuario; todo vive solo en el teléfono. */
data class UserProfile(
    val name: String,
    val age: Int,          // 0 = sin definir
    val gender: Int,       // -1 sin definir, 0 masculino, 1 femenino, 2 otro
    val lat: Double?,      // null = sin ubicación
    val lon: Double?,
    val weightKg: Double?, // null = sin definir
    val heightCm: Double?, // null = sin definir
    val bodyFat: Double?,  // % de grasa corporal, null = sin definir
    val goal: Int,         // 0 bajar grasa, 1 mantener, 2 ganar músculo, 3 recomposición
    val bedMin: Int?,      // hora real de acostarse, minutos desde medianoche
    val wakeMin: Int?      // hora real de despertar
)

/** Zancada estimada con estatura y sexo: 0,415 × estatura (0,413 en mujeres). */
fun strideMetersOf(profile: UserProfile): Double {
    val h = profile.heightCm ?: return Prefs.METERS_PER_STEP
    val factor = if (profile.gender == Prefs.GENDER_FEMALE) 0.413 else 0.415
    return factor * h / 100.0
}

/** Distancia en km con la zancada personalizada del perfil. */
fun stepsToKm(steps: Long, profile: UserProfile): Double =
    steps * strideMetersOf(profile) / 1000.0

/**
 * Pasos equivalentes a una distancia, con la misma zancada del perfil.
 * Lo usa "Agregar caminata" cuando sales sin el teléfono y solo sabes
 * cuántos kilómetros anduviste.
 */
fun metersToSteps(meters: Double, profile: UserProfile): Long =
    (meters / strideMetersOf(profile)).roundToLong().coerceAtLeast(0L)

/**
 * Calorías quemadas caminando con la ecuación de caminata de la ACSM:
 * VO2 = 3,5 + 0,1 × velocidad (m/min), a cadencia media de 100 pasos/min;
 * kcal/min = VO2 × peso / 200. Usa peso, estatura y sexo del perfil;
 * sin peso se asumen 70 kg (equivale a los 0,04 kcal/paso de antes).
 */
fun stepsToKcal(steps: Long, profile: UserProfile): Double {
    val weight = profile.weightKg ?: 70.0
    val speedMPerMin = strideMetersOf(profile) * Prefs.CADENCE_STEPS_PER_MIN
    val kcalPerMin = (3.5 + 0.1 * speedMPerMin) * weight / 200.0
    return kcalPerMin * steps / Prefs.CADENCE_STEPS_PER_MIN
}

/**
 * Calorías NETAS de caminar: la misma ecuación sin el 3,5 de reposo, que ya
 * está contado en la TMB. Es lo que se suma al gasto de un día concreto para
 * no cobrar dos veces el metabolismo basal de esos minutos.
 */
fun stepsToKcalNet(steps: Long, profile: UserProfile): Double {
    val weight = profile.weightKg ?: 70.0
    val speedMPerMin = strideMetersOf(profile) * Prefs.CADENCE_STEPS_PER_MIN
    val kcalPerMin = 0.1 * speedMPerMin * weight / 200.0
    return kcalPerMin * steps / Prefs.CADENCE_STEPS_PER_MIN
}

class Prefs private constructor(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("mis_pasos", Context.MODE_PRIVATE)

    /** Meta en pasos (cuando goalType == GOAL_TYPE_STEPS). */
    var goal: Int
        get() = sp.getInt(KEY_GOAL, DEFAULT_GOAL)
        set(value) = sp.edit().putInt(KEY_GOAL, value).apply()

    /** Meta en metros (cuando goalType == GOAL_TYPE_DISTANCE). */
    var goalDistanceM: Int
        get() = sp.getInt(KEY_GOAL_DISTANCE, DEFAULT_GOAL_DISTANCE_M)
        set(value) = sp.edit().putInt(KEY_GOAL_DISTANCE, value).apply()

    var goalType: Int
        get() = sp.getInt(KEY_GOAL_TYPE, GOAL_TYPE_STEPS)
        set(value) = sp.edit().putInt(KEY_GOAL_TYPE, value).apply()

    /** Período de la meta: diaria o mantener un promedio semanal/mensual/anual. */
    var goalPeriod: Int
        get() = sp.getInt(KEY_GOAL_PERIOD, PERIOD_DAILY)
        set(value) = sp.edit().putInt(KEY_GOAL_PERIOD, value).apply()

    var themeMode: String
        get() = sp.getString(KEY_THEME, THEME_DARK) ?: THEME_DARK
        set(value) = sp.edit().putString(KEY_THEME, value).apply()

    /** Última lectura del sensor acumulativo TYPE_STEP_COUNTER; -1 = sin línea base. */
    var lastCounter: Long
        get() = sp.getLong(KEY_LAST_COUNTER, -1L)
        set(value) = sp.edit().putLong(KEY_LAST_COUNTER, value).apply()

    /** Último día (epochDay) en que se mostró la celebración de meta cumplida. */
    var lastCelebratedDay: Long
        get() = sp.getLong(KEY_LAST_CELEBRATED, -1L)
        set(value) = sp.edit().putLong(KEY_LAST_CELEBRATED, value).apply()

    // ---- Perfil local (para las recomendaciones de "Para ti") ----

    var userName: String
        get() = sp.getString(KEY_USER_NAME, "") ?: ""
        set(value) = sp.edit().putString(KEY_USER_NAME, value).apply()

    var userAge: Int
        get() = sp.getInt(KEY_USER_AGE, 0)
        set(value) = sp.edit().putInt(KEY_USER_AGE, value).apply()

    var userGender: Int
        get() = sp.getInt(KEY_USER_GENDER, -1)
        set(value) = sp.edit().putInt(KEY_USER_GENDER, value).apply()

    var userLat: Float
        get() = sp.getFloat(KEY_USER_LAT, Float.NaN)
        set(value) = sp.edit().putFloat(KEY_USER_LAT, value).apply()

    var userLon: Float
        get() = sp.getFloat(KEY_USER_LON, Float.NaN)
        set(value) = sp.edit().putFloat(KEY_USER_LON, value).apply()

    var profileDone: Boolean
        get() = sp.getBoolean(KEY_PROFILE_DONE, false)
        set(value) = sp.edit().putBoolean(KEY_PROFILE_DONE, value).apply()

    var userWeightKg: Float
        get() = sp.getFloat(KEY_USER_WEIGHT, Float.NaN)
        set(value) = sp.edit().putFloat(KEY_USER_WEIGHT, value).apply()

    var userHeightCm: Float
        get() = sp.getFloat(KEY_USER_HEIGHT, Float.NaN)
        set(value) = sp.edit().putFloat(KEY_USER_HEIGHT, value).apply()

    /** Versión del formulario de perfil; si crece, se vuelve a pedir una vez. */
    var profileVer: Int
        get() = sp.getInt(KEY_PROFILE_VER, 0)
        set(value) = sp.edit().putInt(KEY_PROFILE_VER, value).apply()

    /** true solo si el perfil se completó con el formulario vigente. */
    val profileComplete: Boolean
        get() = profileDone && profileVer >= PROFILE_VER_CURRENT

    var userBodyFat: Float
        get() = sp.getFloat(KEY_USER_BODYFAT, Float.NaN)
        set(value) = sp.edit().putFloat(KEY_USER_BODYFAT, value).apply()

    /** Objetivo del perfil: bajar grasa, mantener o ganar músculo. */
    var userGoal: Int
        get() = sp.getInt(KEY_USER_GOAL, GOAL_MAINTAIN)
        set(value) = sp.edit().putInt(KEY_USER_GOAL, value).apply()

    /** Horario real de sueño (minutos desde medianoche; -1 = sin definir). */
    var bedMinutes: Int
        get() = sp.getInt(KEY_BED_MIN, -1)
        set(value) = sp.edit().putInt(KEY_BED_MIN, value).apply()

    var wakeMinutes: Int
        get() = sp.getInt(KEY_WAKE_MIN, -1)
        set(value) = sp.edit().putInt(KEY_WAKE_MIN, value).apply()

    // ---- Detección automática de sueño (a partir de eventos de pantalla) ----

    /** Si está activa, la app deduce acostarse/despertar del uso del teléfono. */
    var sleepAutoDetect: Boolean
        get() = sp.getBoolean(KEY_SLEEP_AUTO, true)
        set(value) = sp.edit().putBoolean(KEY_SLEEP_AUTO, value).apply()

    /** true cuando el horario actual de sueño lo puso la detección automática. */
    var sleepBedWakeAuto: Boolean
        get() = sp.getBoolean(KEY_SLEEP_BEDWAKE_AUTO, false)
        set(value) = sp.edit().putBoolean(KEY_SLEEP_BEDWAKE_AUTO, value).apply()

    /** Marca de tiempo (ms) del último evento de pantalla; -1 = sin registrar. */
    var sleepLastScreenMs: Long
        get() = sp.getLong(KEY_SLEEP_LAST_MS, -1L)
        set(value) = sp.edit().putLong(KEY_SLEEP_LAST_MS, value).apply()

    /** Candidato a hora de acostarse: último apagado de pantalla nocturno. */
    var sleepBedCandidateMs: Long
        get() = sp.getLong(KEY_SLEEP_BED_CAND, -1L)
        set(value) = sp.edit().putLong(KEY_SLEEP_BED_CAND, value).apply()

    /** epochDay del último despertar detectado (evita duplicar en el mismo día). */
    var sleepWakeDay: Long
        get() = sp.getLong(KEY_SLEEP_WAKE_DAY, -1L)
        set(value) = sp.edit().putLong(KEY_SLEEP_WAKE_DAY, value).apply()

    /**
     * true si Android ya no muestra el diálogo del permiso de actividad física:
     * entonces el botón tiene que llevar a los ajustes del sistema.
     */
    var permissionBlocked: Boolean
        get() = sp.getBoolean(KEY_PERMISSION_BLOCKED, false)
        set(value) = sp.edit().putBoolean(KEY_PERMISSION_BLOCKED, value).apply()

    /** Hábitos de energía/glucosa: -1 sin responder, 0 no, 1 sí. */
    var energySweetBreakfast: Int
        get() = sp.getInt(KEY_ENERGY_Q1, -1)
        set(value) = sp.edit().putInt(KEY_ENERGY_Q1, value).apply()

    var energySugaryDrinks: Int
        get() = sp.getInt(KEY_ENERGY_Q2, -1)
        set(value) = sp.edit().putInt(KEY_ENERGY_Q2, value).apply()

    var energyLateDinner: Int
        get() = sp.getInt(KEY_ENERGY_Q3, -1)
        set(value) = sp.edit().putInt(KEY_ENERGY_Q3, value).apply()

    /**
     * Kcal consumidas hoy (opcional): UN solo número al día para estimar
     * déficit/superávit. No es un diario de comidas; se reinicia cada día.
     */
    var intakeDay: Long
        get() = sp.getLong(KEY_INTAKE_DAY, -1L)
        set(value) = sp.edit().putLong(KEY_INTAKE_DAY, value).apply()

    var intakeKcal: Int
        get() = sp.getInt(KEY_INTAKE_KCAL, 0)
        set(value) = sp.edit().putInt(KEY_INTAKE_KCAL, value).apply()

    val userProfile: UserProfile
        get() = UserProfile(
            name = userName,
            age = userAge,
            gender = userGender,
            lat = userLat.takeIf { !it.isNaN() }?.toDouble(),
            lon = userLon.takeIf { !it.isNaN() }?.toDouble(),
            weightKg = userWeightKg.takeIf { !it.isNaN() }?.toDouble(),
            heightCm = userHeightCm.takeIf { !it.isNaN() }?.toDouble(),
            bodyFat = userBodyFat.takeIf { !it.isNaN() }?.toDouble(),
            goal = userGoal,
            bedMin = bedMinutes.takeIf { it >= 0 },
            wakeMin = wakeMinutes.takeIf { it >= 0 }
        )

    /** Meta equivalente en pasos sin importar si se eligió en pasos o en distancia. */
    val effectiveGoalSteps: Int
        get() = if (goalType == GOAL_TYPE_DISTANCE) {
            (goalDistanceM / strideMetersOf(userProfile)).roundToInt().coerceAtLeast(1)
        } else {
            goal.coerceAtLeast(1)
        }

    val goalFlow: Flow<Int> = keyFlow(KEY_GOAL) { goal }
    val goalDistanceFlow: Flow<Int> = keyFlow(KEY_GOAL_DISTANCE) { goalDistanceM }
    val goalTypeFlow: Flow<Int> = keyFlow(KEY_GOAL_TYPE) { goalType }
    val goalPeriodFlow: Flow<Int> = keyFlow(KEY_GOAL_PERIOD) { goalPeriod }
    val themeModeFlow: Flow<String> = keyFlow(KEY_THEME) { themeMode }
    val profileDoneFlow: Flow<Boolean> =
        multiKeyFlow(setOf(KEY_PROFILE_DONE, KEY_PROFILE_VER)) { profileComplete }
    val effectiveGoalFlow: Flow<Int> = multiKeyFlow(
        setOf(KEY_GOAL, KEY_GOAL_DISTANCE, KEY_GOAL_TYPE, KEY_USER_HEIGHT, KEY_USER_GENDER)
    ) { effectiveGoalSteps }
    /** Estado del sueño para la UI: (detección activa, horario auto-detectado). */
    val sleepStateFlow: Flow<Pair<Boolean, Boolean>> = multiKeyFlow(
        setOf(KEY_SLEEP_AUTO, KEY_SLEEP_BEDWAKE_AUTO)
    ) { sleepAutoDetect to sleepBedWakeAuto }
    val userProfileFlow: Flow<UserProfile> = multiKeyFlow(
        setOf(
            KEY_USER_NAME, KEY_USER_AGE, KEY_USER_GENDER, KEY_USER_LAT, KEY_USER_LON,
            KEY_USER_WEIGHT, KEY_USER_HEIGHT, KEY_USER_BODYFAT, KEY_USER_GOAL,
            KEY_BED_MIN, KEY_WAKE_MIN
        )
    ) { userProfile }

    /** Perfil, metas y apariencia que van en la copia manual. */
    fun backupValues(): Map<String, Any> {
        val all = sp.all
        return BACKUP_KEYS.mapNotNull { (key, spec) ->
            all[key]?.takeIf(spec::accepts)?.let { key to it }
        }.toMap()
    }

    /** Deja las claves de la copia exactamente como en [values]. Escribe en disco ya. */
    fun restoreBackupValues(values: Map<String, Any>): Boolean {
        val edit = sp.edit()
        BACKUP_KEYS.keys.forEach { key ->
            when (val v = values[key]) {
                null -> edit.remove(key)
                is Int -> edit.putInt(key, v)
                is Long -> edit.putLong(key, v)
                is Float -> edit.putFloat(key, v)
                is Boolean -> edit.putBoolean(key, v)
                is String -> edit.putString(key, v)
            }
        }
        return edit.commit()
    }

    private fun <T> keyFlow(key: String, read: () -> T): Flow<T> = multiKeyFlow(setOf(key), read)

    private fun <T> multiKeyFlow(keys: Set<String>, read: () -> T): Flow<T> = callbackFlow {
        trySend(read())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed in keys) trySend(read())
        }
        sp.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { sp.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        const val GOAL_TYPE_STEPS = 0
        const val GOAL_TYPE_DISTANCE = 1

        const val PERIOD_DAILY = 0
        const val PERIOD_WEEKLY = 1
        const val PERIOD_MONTHLY = 2
        const val PERIOD_YEARLY = 3

        const val GENDER_MALE = 0
        const val GENDER_FEMALE = 1
        const val GENDER_OTHER = 2

        const val GOAL_LOSE = 0
        const val GOAL_MAINTAIN = 1
        const val GOAL_GAIN = 2
        const val GOAL_RECOMP = 3

        /** Subir cuando el formulario de perfil pida datos nuevos. */
        const val PROFILE_VER_CURRENT = 2

        const val DEFAULT_GOAL = 8000
        const val DEFAULT_GOAL_DISTANCE_M = 5000
        const val MIN_GOAL_STEPS = 1_000
        const val MAX_GOAL_STEPS = 200_000
        const val MIN_GOAL_METERS = 100
        const val MAX_GOAL_METERS = 100_000

        /** Zancada por defecto cuando el perfil no tiene estatura. */
        const val METERS_PER_STEP = 0.76

        /** Cadencia media asumida al caminar (pasos por minuto). */
        const val CADENCE_STEPS_PER_MIN = 100

        private const val KEY_GOAL = "daily_goal"
        private const val KEY_GOAL_DISTANCE = "goal_distance_m"
        private const val KEY_GOAL_TYPE = "goal_type"
        private const val KEY_GOAL_PERIOD = "goal_period"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LAST_COUNTER = "last_counter"
        private const val KEY_LAST_CELEBRATED = "last_celebrated_day"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_AGE = "user_age"
        private const val KEY_USER_GENDER = "user_gender"
        private const val KEY_USER_LAT = "user_lat"
        private const val KEY_USER_LON = "user_lon"
        private const val KEY_PROFILE_DONE = "profile_done"
        private const val KEY_USER_WEIGHT = "user_weight_kg"
        private const val KEY_USER_HEIGHT = "user_height_cm"
        private const val KEY_PROFILE_VER = "profile_ver"
        private const val KEY_USER_BODYFAT = "user_bodyfat"
        private const val KEY_USER_GOAL = "user_goal"
        private const val KEY_BED_MIN = "bed_minutes"
        private const val KEY_WAKE_MIN = "wake_minutes"
        private const val KEY_ENERGY_Q1 = "energy_q1"
        private const val KEY_ENERGY_Q2 = "energy_q2"
        private const val KEY_ENERGY_Q3 = "energy_q3"
        private const val KEY_INTAKE_DAY = "intake_day"
        private const val KEY_INTAKE_KCAL = "intake_kcal"
        private const val KEY_SLEEP_AUTO = "sleep_auto"
        private const val KEY_SLEEP_BEDWAKE_AUTO = "sleep_bedwake_auto"
        private const val KEY_SLEEP_LAST_MS = "sleep_last_ms"
        private const val KEY_SLEEP_BED_CAND = "sleep_bed_cand_ms"
        private const val KEY_SLEEP_WAKE_DAY = "sleep_wake_day"
        private const val KEY_PERMISSION_BLOCKED = "permission_blocked"

        private val ANSWER = PrefSpec.IntIn(-1..1)
        private val CLOCK = PrefSpec.IntIn(-1..1439)
        private val MEASURE = PrefSpec.FloatIn(0f, 1_000_000f)

        /**
         * Lo que viaja en la copia manual. Fuera quedan la lectura del sensor y
         * los apuntes pasajeros de este teléfono (pantalla, celebración, permiso).
         */
        val BACKUP_KEYS: Map<String, PrefSpec> = mapOf(
            KEY_GOAL to PrefSpec.IntIn(1..10_000_000),
            KEY_GOAL_DISTANCE to PrefSpec.IntIn(1..10_000_000),
            KEY_GOAL_TYPE to PrefSpec.IntIn(GOAL_TYPE_STEPS..GOAL_TYPE_DISTANCE),
            KEY_GOAL_PERIOD to PrefSpec.IntIn(PERIOD_DAILY..PERIOD_YEARLY),
            KEY_THEME to PrefSpec.Text(setOf(THEME_SYSTEM, THEME_LIGHT, THEME_DARK)),
            KEY_USER_NAME to PrefSpec.Text(),
            KEY_USER_AGE to PrefSpec.IntIn(0..999),
            KEY_USER_GENDER to PrefSpec.IntIn(-1..GENDER_OTHER),
            KEY_USER_LAT to PrefSpec.FloatIn(-90f, 90f),
            KEY_USER_LON to PrefSpec.FloatIn(-180f, 180f),
            KEY_PROFILE_DONE to PrefSpec.Bool,
            KEY_PROFILE_VER to PrefSpec.IntIn(0..1_000),
            KEY_USER_WEIGHT to MEASURE,
            KEY_USER_HEIGHT to MEASURE,
            KEY_USER_BODYFAT to MEASURE,
            KEY_USER_GOAL to PrefSpec.IntIn(GOAL_LOSE..GOAL_RECOMP),
            KEY_BED_MIN to CLOCK,
            KEY_WAKE_MIN to CLOCK,
            KEY_SLEEP_AUTO to PrefSpec.Bool,
            KEY_SLEEP_BEDWAKE_AUTO to PrefSpec.Bool,
            KEY_ENERGY_Q1 to ANSWER,
            KEY_ENERGY_Q2 to ANSWER,
            KEY_ENERGY_Q3 to ANSWER,
            KEY_INTAKE_DAY to PrefSpec.LongIn(-1L..400_000L),
            KEY_INTAKE_KCAL to PrefSpec.IntIn(0..1_000_000)
        )

        @Volatile
        private var instance: Prefs? = null

        fun get(context: Context): Prefs =
            instance ?: synchronized(this) {
                instance ?: Prefs(context.applicationContext).also { instance = it }
            }
    }
}
