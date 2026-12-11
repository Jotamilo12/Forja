package com.jotam.mispasos.data

import androidx.compose.ui.graphics.Color
import java.util.Locale

/**
 * Catálogo de ejercicios de FORJA (portado de la versión web, ids estables).
 * Los ejercicios personalizados se guardan como "c:Nombre".
 */
data class CatalogExercise(val id: String, val es: String, val en: String, val group: String)

object ExerciseCatalog {

    val GROUPS = listOf(
        "Pecho", "Espalda", "Piernas", "Glúteos", "Hombros", "Bíceps", "Tríceps", "Core", "Otro"
    )

    // Colores por zona muscular (pedidos por el usuario: pierna roja,
    // pecho azul, espalda verde). Se usan en pictogramas y en el muñeco.
    val GROUP_COLORS = mapOf(
        "Pecho" to Color(0xFF4D8FE8),
        "Espalda" to Color(0xFF2FA97C),
        "Piernas" to Color(0xFFE8524D),
        "Glúteos" to Color(0xFFB06CE8),
        "Hombros" to Color(0xFFE8A23C),
        "Bíceps" to Color(0xFFE86A92),
        "Tríceps" to Color(0xFF3CB8B8),
        "Core" to Color(0xFF8FA378),
        "Otro" to Color(0xFF8B8F98)
    )

    private val GROUP_EN = mapOf(
        "Pecho" to "Chest", "Espalda" to "Back", "Piernas" to "Legs", "Glúteos" to "Glutes",
        "Hombros" to "Shoulders", "Bíceps" to "Biceps", "Tríceps" to "Triceps",
        "Core" to "Core", "Otro" to "Other"
    )

    // 163 ejercicios: los más comunes del gimnasio (barra, mancuerna,
    // máquina, polea, banda y peso corporal), al estilo de las bibliotecas
    // de Hevy/StrengthLog, más los de casa (peso corporal y banda elástica)
    // que añadió la v3.9. Los ids son estables: no cambiarlos.
    val LIBRARY = listOf(
        // Pecho (23)
        CatalogExercise("bench", "Press banca con barra", "Barbell bench press", "Pecho"),
        CatalogExercise("incline", "Press banca inclinado", "Incline bench press", "Pecho"),
        CatalogExercise("declinebench", "Press banca declinado", "Decline bench press", "Pecho"),
        CatalogExercise("dbpress", "Press banca con mancuernas", "Dumbbell bench press", "Pecho"),
        CatalogExercise("machinepress", "Press de pecho en máquina", "Chest press (machine)", "Pecho"),
        CatalogExercise("pecdeck", "Aperturas pec deck (máquina)", "Pec deck (machine)", "Pecho"),
        CatalogExercise("cablefly", "Aperturas en polea", "Cable fly", "Pecho"),
        CatalogExercise("dips", "Fondos en paralelas", "Dips", "Pecho"),
        CatalogExercise("pushup", "Flexiones", "Push-ups", "Pecho"),
        CatalogExercise("smithbench", "Press banca en Smith", "Smith machine bench press", "Pecho"),
        CatalogExercise("inclinedb", "Press inclinado con mancuernas", "Incline dumbbell press", "Pecho"),
        CatalogExercise("dbfly", "Aperturas con mancuernas", "Dumbbell fly", "Pecho"),
        CatalogExercise("lowcablefly", "Aperturas en polea baja", "Low-to-high cable fly", "Pecho"),
        CatalogExercise("crossover", "Cruce de poleas", "Cable crossover", "Pecho"),
        CatalogExercise("inclinemachine", "Press inclinado en máquina", "Incline chest press (machine)", "Pecho"),
        CatalogExercise("floorpress", "Press en el suelo", "Floor press", "Pecho"),
        CatalogExercise("pullover", "Pullover con mancuerna", "Dumbbell pullover", "Pecho"),
        CatalogExercise("weightedpushup", "Flexiones lastradas", "Weighted push-ups", "Pecho"),
        CatalogExercise("declinedb", "Press declinado con mancuernas", "Decline dumbbell press", "Pecho"),
        CatalogExercise("kneepushup", "Flexiones de rodillas", "Knee push-ups", "Pecho"),
        CatalogExercise("declinepushup", "Flexiones con pies elevados", "Feet-elevated push-ups", "Pecho"),
        CatalogExercise("bandchestpress", "Press de pecho con banda", "Band chest press", "Pecho"),
        CatalogExercise("bandcrossover", "Cruce de pecho con banda", "Band crossover", "Pecho"),
        // Espalda (24)
        CatalogExercise("pullup", "Dominadas", "Pull-ups", "Espalda"),
        CatalogExercise("assistpullup", "Dominadas asistidas (máquina)", "Assisted pull-up (machine)", "Espalda"),
        CatalogExercise("bbrow", "Remo con barra", "Barbell row", "Espalda"),
        CatalogExercise("tbarrow", "Remo en barra T", "T-bar row", "Espalda"),
        CatalogExercise("latpulldown", "Jalón al pecho", "Lat pulldown", "Espalda"),
        CatalogExercise("cablerow", "Remo en polea baja", "Seated cable row", "Espalda"),
        CatalogExercise("machinerow", "Remo en máquina", "Seated row (machine)", "Espalda"),
        CatalogExercise("dbrow", "Remo con mancuerna a un brazo", "One-arm dumbbell row", "Espalda"),
        CatalogExercise("deadlift", "Peso muerto", "Deadlift", "Espalda"),
        CatalogExercise("backext", "Extensión lumbar", "Back extension", "Espalda"),
        CatalogExercise("chinup", "Dominadas supinas", "Chin-ups", "Espalda"),
        CatalogExercise("straightarm", "Jalón con brazos rectos", "Straight-arm pulldown", "Espalda"),
        CatalogExercise("rackpull", "Rack pull", "Rack pull", "Espalda"),
        CatalogExercise("invrow", "Remo invertido", "Inverted row", "Espalda"),
        CatalogExercise("pendlayrow", "Remo Pendlay", "Pendlay row", "Espalda"),
        CatalogExercise("chestrow", "Remo con apoyo al pecho", "Chest-supported row", "Espalda"),
        CatalogExercise("sealrow", "Remo foca (tumbado en banco)", "Seal row", "Espalda"),
        CatalogExercise("meadowsrow", "Remo Meadows (landmine)", "Meadows row", "Espalda"),
        CatalogExercise("closegrippulldown", "Jalón con agarre cerrado", "Close-grip lat pulldown", "Espalda"),
        CatalogExercise("trapbardeadlift", "Peso muerto con barra hexagonal", "Trap bar deadlift", "Espalda"),
        CatalogExercise("machinepullover", "Pullover en máquina", "Machine pullover", "Espalda"),
        CatalogExercise("renegaderow", "Remo renegado", "Renegade row", "Espalda"),
        CatalogExercise("superman", "Superman (lumbares)", "Supermans", "Espalda"),
        CatalogExercise("bandrow", "Remo con banda", "Band row", "Espalda"),
        // Piernas (35)
        CatalogExercise("squat", "Sentadilla con barra", "Barbell squat", "Piernas"),
        CatalogExercise("frontsquat", "Sentadilla frontal", "Front squat", "Piernas"),
        CatalogExercise("smithsquat", "Sentadilla en Smith", "Smith machine squat", "Piernas"),
        CatalogExercise("hacksquat", "Sentadilla hack (máquina)", "Hack squat (machine)", "Piernas"),
        CatalogExercise("legpress", "Prensa de piernas", "Leg press", "Piernas"),
        CatalogExercise("bulgarian", "Sentadilla búlgara", "Bulgarian split squat", "Piernas"),
        CatalogExercise("lunge", "Zancadas con mancuernas", "Dumbbell lunges", "Piernas"),
        CatalogExercise("legext", "Extensión de cuádriceps", "Leg extension", "Piernas"),
        CatalogExercise("legcurl", "Curl femoral tumbado", "Lying leg curl", "Piernas"),
        CatalogExercise("rdl", "Peso muerto rumano", "Romanian deadlift", "Piernas"),
        CatalogExercise("calf", "Elevación de talones de pie", "Standing calf raise", "Piernas"),
        CatalogExercise("seatedcalf", "Elevación de talones sentado", "Seated calf raise", "Piernas"),
        CatalogExercise("sumodeadlift", "Peso muerto sumo", "Sumo deadlift", "Piernas"),
        CatalogExercise("gobletsquat", "Sentadilla goblet", "Goblet squat", "Piernas"),
        CatalogExercise("stepup", "Subidas al cajón", "Step-ups", "Piernas"),
        CatalogExercise("goodmorning", "Buenos días con barra", "Good morning", "Piernas"),
        CatalogExercise("walkinglunge", "Zancadas caminando", "Walking lunges", "Piernas"),
        CatalogExercise("presscalf", "Talones en prensa", "Calf raise on leg press", "Piernas"),
        CatalogExercise("nordiccurl", "Curl nórdico", "Nordic hamstring curl", "Piernas"),
        CatalogExercise("sledpush", "Empuje de trineo", "Sled push", "Piernas"),
        CatalogExercise("boxsquat", "Sentadilla al cajón", "Box squat", "Piernas"),
        CatalogExercise("pistolsquat", "Sentadilla pistola", "Pistol squat", "Piernas"),
        CatalogExercise("sissysquat", "Sentadilla sissy", "Sissy squat", "Piernas"),
        CatalogExercise("beltsquat", "Sentadilla con cinturón (máquina)", "Belt squat", "Piernas"),
        CatalogExercise("seatedlegcurl", "Curl femoral sentado", "Seated leg curl", "Piernas"),
        CatalogExercise("stiffdeadlift", "Peso muerto con piernas rígidas", "Stiff-leg deadlift", "Piernas"),
        CatalogExercise("singlelegrdl", "Peso muerto rumano a una pierna", "Single-leg Romanian deadlift", "Piernas"),
        CatalogExercise("reverselunge", "Zancada hacia atrás", "Reverse lunge", "Piernas"),
        CatalogExercise("donkeycalf", "Elevación de talones tipo burro", "Donkey calf raise", "Piernas"),
        CatalogExercise("wallsit", "Sentadilla en pared (seg)", "Wall sit (sec)", "Piernas"),
        CatalogExercise("jumpsquat", "Sentadilla con salto", "Jump squat", "Piernas"),
        CatalogExercise("bwsquat", "Sentadilla sin peso", "Bodyweight squat", "Piernas"),
        CatalogExercise("bwlunge", "Zancadas sin peso", "Bodyweight lunges", "Piernas"),
        CatalogExercise("bandsquat", "Sentadilla con banda", "Band squat", "Piernas"),
        CatalogExercise("bandcalf", "Elevación de talones con banda", "Band calf raise", "Piernas"),
        // Glúteos (13)
        CatalogExercise("hipthrust", "Hip thrust", "Hip thrust", "Glúteos"),
        CatalogExercise("kickback", "Patada de glúteo en polea", "Cable glute kickback", "Glúteos"),
        CatalogExercise("abduction", "Abducción de cadera (máquina)", "Hip abduction (machine)", "Glúteos"),
        CatalogExercise("adduction", "Aducción de cadera (máquina)", "Hip adduction (machine)", "Glúteos"),
        CatalogExercise("glutebridge", "Puente de glúteo", "Glute bridge", "Glúteos"),
        CatalogExercise("kickbackmachine", "Patada de glúteo en máquina", "Glute kickback (machine)", "Glúteos"),
        CatalogExercise("sumosquat", "Sentadilla sumo", "Sumo squat", "Glúteos"),
        CatalogExercise("pullthrough", "Pull-through en polea", "Cable pull-through", "Glúteos"),
        CatalogExercise("frogpump", "Frog pump", "Frog pump", "Glúteos"),
        CatalogExercise("singlehipthrust", "Hip thrust a una pierna", "Single-leg hip thrust", "Glúteos"),
        CatalogExercise("curtsylunge", "Zancada cruzada (curtsy)", "Curtsy lunge", "Glúteos"),
        CatalogExercise("lateralwalk", "Caminata lateral con banda", "Banded lateral walk", "Glúteos"),
        CatalogExercise("standingkickback", "Elevación de pierna atrás", "Standing glute kickback", "Glúteos"),
        // Hombros (21)
        CatalogExercise("ohp", "Press militar con barra", "Overhead press", "Hombros"),
        CatalogExercise("seateddb", "Press de hombros con mancuernas", "Seated dumbbell shoulder press", "Hombros"),
        CatalogExercise("arnold", "Press Arnold", "Arnold press", "Hombros"),
        CatalogExercise("machinesp", "Press de hombro en máquina", "Shoulder press (machine)", "Hombros"),
        CatalogExercise("lateral", "Elevaciones laterales", "Lateral raises", "Hombros"),
        CatalogExercise("cablelateral", "Elevación lateral en polea", "Cable lateral raise", "Hombros"),
        CatalogExercise("frontraise", "Elevación frontal", "Front raise", "Hombros"),
        CatalogExercise("reversefly", "Pájaros (posterior)", "Reverse fly", "Hombros"),
        CatalogExercise("facepull", "Face pull", "Face pull", "Hombros"),
        CatalogExercise("shrug", "Encogimientos con barra", "Barbell shrug", "Hombros"),
        CatalogExercise("uprightrow", "Remo al mentón", "Upright row", "Hombros"),
        CatalogExercise("dbshrug", "Encogimientos con mancuernas", "Dumbbell shrug", "Hombros"),
        CatalogExercise("landminepress", "Press landmine", "Landmine press", "Hombros"),
        CatalogExercise("lateralmachine", "Elevaciones laterales en máquina", "Lateral raise (machine)", "Hombros"),
        CatalogExercise("reversepec", "Pájaros en pec deck", "Reverse pec deck", "Hombros"),
        CatalogExercise("pushpress", "Push press", "Push press", "Hombros"),
        CatalogExercise("smithpress", "Press militar en Smith", "Smith machine shoulder press", "Hombros"),
        CatalogExercise("platefrontraise", "Elevación frontal con disco", "Plate front raise", "Hombros"),
        CatalogExercise("dbuprightrow", "Remo al mentón con mancuernas", "Dumbbell upright row", "Hombros"),
        CatalogExercise("bandpullapart", "Aperturas con banda", "Band pull-apart", "Hombros"),
        CatalogExercise("yraise", "Elevaciones en Y", "Y-raise", "Hombros"),
        // Bíceps (17)
        CatalogExercise("bbcurl", "Curl con barra", "Barbell curl", "Bíceps"),
        CatalogExercise("dbcurl", "Curl con mancuernas", "Dumbbell curl", "Bíceps"),
        CatalogExercise("hammer", "Curl martillo", "Hammer curl", "Bíceps"),
        CatalogExercise("inclinecurl", "Curl inclinado con mancuernas", "Incline dumbbell curl", "Bíceps"),
        CatalogExercise("preacher", "Curl en predicador", "Preacher curl", "Bíceps"),
        CatalogExercise("cablecurl", "Curl en polea", "Cable curl", "Bíceps"),
        CatalogExercise("concentration", "Curl concentrado", "Concentration curl", "Bíceps"),
        CatalogExercise("ezcurl", "Curl con barra EZ", "EZ-bar curl", "Bíceps"),
        CatalogExercise("spidercurl", "Curl araña", "Spider curl", "Bíceps"),
        CatalogExercise("cablehammer", "Curl martillo en polea (cuerda)", "Rope hammer curl", "Bíceps"),
        CatalogExercise("machinecurl", "Curl en máquina", "Machine bicep curl", "Bíceps"),
        CatalogExercise("reversecurl", "Curl invertido", "Reverse curl", "Bíceps"),
        CatalogExercise("curl21s", "Curl 21", "21s bicep curl", "Bíceps"),
        CatalogExercise("dragcurl", "Curl de arrastre", "Drag curl", "Bíceps"),
        CatalogExercise("zottman", "Curl Zottman", "Zottman curl", "Bíceps"),
        CatalogExercise("bayesiancurl", "Curl bayesiano en polea", "Bayesian cable curl", "Bíceps"),
        CatalogExercise("bandcurl", "Curl de bíceps con banda", "Band biceps curl", "Bíceps"),
        // Tríceps (14)
        CatalogExercise("skull", "Press francés", "Skull crusher", "Tríceps"),
        CatalogExercise("pushdown", "Extensión de tríceps en polea", "Triceps pushdown", "Tríceps"),
        CatalogExercise("overheadtri", "Extensión sobre la cabeza en polea", "Overhead cable triceps extension", "Tríceps"),
        CatalogExercise("closegrip", "Press banca agarre cerrado", "Close-grip bench press", "Tríceps"),
        CatalogExercise("benchdip", "Fondos en banco", "Bench dips", "Tríceps"),
        CatalogExercise("ropepushdown", "Extensión en polea con cuerda", "Rope pushdown", "Tríceps"),
        CatalogExercise("overheaddb", "Extensión sobre la cabeza con mancuerna", "Overhead dumbbell extension", "Tríceps"),
        CatalogExercise("kickbacktri", "Patada de tríceps", "Triceps kickback", "Tríceps"),
        CatalogExercise("machinedip", "Fondos en máquina", "Machine dips", "Tríceps"),
        CatalogExercise("diamondpushup", "Flexiones diamante", "Diamond push-ups", "Tríceps"),
        CatalogExercise("onearmpushdown", "Extensión en polea a un brazo", "Single-arm pushdown", "Tríceps"),
        CatalogExercise("jmpress", "Press JM", "JM press", "Tríceps"),
        CatalogExercise("dbskull", "Press francés con mancuernas", "Dumbbell skull crusher", "Tríceps"),
        CatalogExercise("tatepress", "Press Tate", "Tate press", "Tríceps"),
        // Core (16)
        CatalogExercise("plank", "Plancha (seg)", "Plank (sec)", "Core"),
        CatalogExercise("crunch", "Crunch abdominal", "Crunch", "Core"),
        CatalogExercise("situp", "Abdominales (sit-up)", "Sit-up", "Core"),
        CatalogExercise("cablecrunch", "Crunch en polea", "Cable crunch", "Core"),
        CatalogExercise("russiantwist", "Giro ruso", "Russian twist", "Core"),
        CatalogExercise("legraise", "Elevación de piernas colgado", "Hanging leg raise", "Core"),
        CatalogExercise("abwheel", "Rueda abdominal", "Ab wheel rollout", "Core"),
        CatalogExercise("machinecrunch", "Crunch en máquina", "Ab crunch (machine)", "Core"),
        CatalogExercise("declinesitup", "Abdominales en banco declinado", "Decline sit-up", "Core"),
        CatalogExercise("woodchopper", "Leñador en polea", "Cable woodchopper", "Core"),
        CatalogExercise("sideplank", "Plancha lateral (seg)", "Side plank (sec)", "Core"),
        CatalogExercise("mountainclimber", "Escaladores", "Mountain climbers", "Core"),
        CatalogExercise("deadbug", "Bicho muerto (dead bug)", "Dead bug", "Core"),
        CatalogExercise("birddog", "Perro de caza (bird dog)", "Bird dog", "Core"),
        CatalogExercise("bicyclecrunch", "Crunch bicicleta", "Bicycle crunch", "Core"),
        CatalogExercise("reversecrunch", "Crunch invertido", "Reverse crunch", "Core")
    )

    // Los ~83 más usados del gimnasio (según lo más registrado en apps tipo
    // Hevy/Strong): el selector ENSEÑA solo estos; el buscador sigue viendo
    // los 150 de LIBRARY. Ordenados por popularidad dentro de cada grupo.
    val POPULAR = listOf(
        // Pecho
        "bench", "incline", "inclinedb", "dbpress", "machinepress", "pecdeck",
        "cablefly", "crossover", "dbfly", "dips", "pushup", "smithbench",
        "kneepushup", "declinepushup", "bandchestpress", "bandcrossover",
        // Espalda
        "latpulldown", "pullup", "chinup", "assistpullup", "cablerow", "machinerow",
        "bbrow", "tbarrow", "dbrow", "chestrow", "deadlift", "backext", "straightarm",
        "invrow", "superman", "bandrow",
        // Piernas
        "squat", "frontsquat", "smithsquat", "hacksquat", "legpress", "bulgarian",
        "lunge", "legext", "legcurl", "seatedlegcurl", "rdl", "sumodeadlift",
        "gobletsquat", "calf", "seatedcalf", "stepup",
        "bwsquat", "bwlunge", "bandsquat", "bandcalf",
        // Glúteos
        "hipthrust", "glutebridge", "kickback", "kickbackmachine", "abduction",
        "adduction", "sumosquat", "standingkickback",
        // Hombros
        "ohp", "seateddb", "arnold", "machinesp", "lateral", "cablelateral",
        "frontraise", "reversepec", "facepull", "shrug", "uprightrow",
        "bandpullapart",
        // Bíceps
        "bbcurl", "ezcurl", "dbcurl", "hammer", "preacher", "cablecurl",
        "inclinecurl", "concentration", "bandcurl",
        // Tríceps
        "pushdown", "ropepushdown", "skull", "overheadtri", "overheaddb",
        "closegrip", "benchdip", "kickbacktri", "diamondpushup",
        // Core
        "plank", "sideplank", "crunch", "situp", "cablecrunch", "russiantwist",
        "legraise", "abwheel", "bicyclecrunch", "reversecrunch"
    )

    /**
     * Ejercicios que se pueden hacer EN CASA sin ningún aparato: solo el
     * peso del cuerpo y muebles (silla, mesa, escalón). Los usa el asistente
     * "Tu plan ideal" cuando eliges entrenar en casa.
     */
    val HOME_BODY = setOf(
        "pushup", "kneepushup", "declinepushup", "diamondpushup", "benchdip",
        "invrow", "superman", "bwsquat", "bwlunge", "stepup", "donkeycalf",
        "glutebridge", "standingkickback", "crunch", "sideplank", "legraise",
        "bicyclecrunch", "reversecrunch"
    )

    /** Los de casa que además necesitan banda elástica. */
    val HOME_BAND = setOf(
        "bandchestpress", "bandcrossover", "bandrow", "bandpullapart",
        "bandcurl", "bandsquat", "bandcalf"
    )

    /**
     * Ejercicios cuyo peso ERES TÚ: si no apuntas lastre, la carga es tu
     * cuerpo. El número es la parte de tu peso que levanta ese movimiento
     * (una dominada te sube entero; una flexión, unos dos tercios; un crunch,
     * poco más que el tronco). Sin este reparto, 3×12 flexiones sumarían más
     * volumen que un press de banca, que es justo lo que no queremos.
     *
     * "weightedpushup" NO está: ese ejercicio existe precisamente para apuntar
     * el lastre a mano.
     */
    val BODYWEIGHT_SHARE = mapOf(
        // Pecho y tríceps
        "pushup" to 0.65, "kneepushup" to 0.50, "declinepushup" to 0.72,
        "diamondpushup" to 0.65, "dips" to 1.0, "benchdip" to 0.45,
        // Espalda
        "pullup" to 1.0, "chinup" to 1.0, "invrow" to 0.55, "superman" to 0.30,
        // Piernas
        "bwsquat" to 0.70, "bwlunge" to 0.70, "pistolsquat" to 0.85,
        "sissysquat" to 0.70, "jumpsquat" to 0.70, "wallsit" to 0.60,
        "nordiccurl" to 0.60, "stepup" to 0.70, "donkeycalf" to 0.80,
        // Glúteos
        "glutebridge" to 0.50, "singlehipthrust" to 0.60, "frogpump" to 0.50,
        "standingkickback" to 0.20,
        // Core
        "plank" to 0.60, "sideplank" to 0.50, "crunch" to 0.30, "situp" to 0.35,
        "declinesitup" to 0.40, "legraise" to 0.50, "bicyclecrunch" to 0.30,
        "reversecrunch" to 0.35, "mountainclimber" to 0.60, "deadbug" to 0.25,
        "birddog" to 0.25, "russiantwist" to 0.30, "abwheel" to 0.60
    )

    fun isBodyweight(exercise: String): Boolean = exercise in BODYWEIGHT_SHARE

    /**
     * Kg que mueves con tu propio cuerpo en este ejercicio, redondeados a
     * medio kilo. null si el ejercicio no es de peso corporal o si todavía no
     * hay peso en el perfil.
     */
    fun bodyweightLoad(exercise: String, bodyKg: Double?): Double? {
        val share = BODYWEIGHT_SHARE[exercise] ?: return null
        if (bodyKg == null || bodyKg <= 0) return null
        return Math.round(bodyKg * share * 2.0) / 2.0
    }

    private val byId = LIBRARY.associateBy { it.id }

    fun groupOf(exercise: String): String =
        if (exercise.startsWith("c:")) "Otro" else byId[exercise]?.group ?: "Otro"

    fun nameOf(exercise: String, locale: Locale): String {
        if (exercise.startsWith("c:")) return exercise.substring(2)
        val e = byId[exercise] ?: return exercise
        return if (locale.language == "en") e.en else e.es
    }

    fun groupLabel(group: String, locale: Locale): String =
        if (locale.language == "en") GROUP_EN[group] ?: group else group

    fun groupColor(group: String): Color = GROUP_COLORS[group] ?: GROUP_COLORS.getValue("Otro")

    /** 1RM estimado (fórmula de Epley), igual que en la web. */
    fun e1rm(kg: Double, reps: Int): Double =
        if (reps > 0) Math.round(kg * (1 + reps / 30.0) * 10.0) / 10.0 else kg
}
