package com.jotam.mispasos.data

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.util.zip.CRC32

/** Todo lo que se guarda en una copia manual: perfil, metas e historial. */
data class BackupData(
    val createdAt: Long,
    val profile: Map<String, Any>,   // clave de preferencias -> valor
    val hourlySteps: List<HourlySteps>,
    val manualWalks: List<ManualWalk>,
    val sleepNights: List<SleepNight>,
    val weights: List<WeightEntry>,
    val intakes: List<IntakeEntry>,
    val workouts: List<Workout>,
    val workoutSets: List<WorkoutSet>,
    val routines: List<Routine>,
    val routineExercises: List<RoutineExercise>,
    val customExercises: List<CustomExercise>
)

class BackupException(val reason: Reason) : Exception(reason.name) {
    enum class Reason { NOT_A_BACKUP, NEWER_VERSION, DAMAGED }
}

/** Tipo y valores aceptables de una preferencia que viaja en la copia. */
sealed interface PrefSpec {
    fun parse(text: String): Any?
    fun accepts(value: Any?): Boolean

    data class IntIn(val range: IntRange) : PrefSpec {
        override fun parse(text: String) = text.toIntOrNull()?.takeIf(::accepts)
        override fun accepts(value: Any?) = value is Int && value in range
    }

    data class LongIn(val range: LongRange) : PrefSpec {
        override fun parse(text: String) = text.toLongOrNull()?.takeIf(::accepts)
        override fun accepts(value: Any?) = value is Long && value in range
    }

    /** Número decimal; NaN es "sin definir" en el perfil. */
    data class FloatIn(val min: Float, val max: Float) : PrefSpec {
        override fun parse(text: String) = text.toFloatOrNull()?.takeIf(::accepts)
        override fun accepts(value: Any?) =
            value is Float && (value.isNaN() || value in min..max)
    }

    data object Bool : PrefSpec {
        override fun parse(text: String) = text.toBooleanStrictOrNull()
        override fun accepts(value: Any?) = value is Boolean
    }

    data class Text(val allowed: Set<String>? = null) : PrefSpec {
        override fun parse(text: String) = text.takeIf(::accepts)
        override fun accepts(value: Any?) =
            value is String && (allowed == null || value in allowed)
    }
}

/**
 * Formato de la copia: texto UTF-8 con una sección por tabla y las columnas
 * separadas por tabuladores. La última línea lleva el número de filas y una suma
 * de control, así que un archivo cortado o alterado se rechaza entero antes de
 * tocar nada.
 */
object BackupCodec {
    private const val MAGIC = "FORJA-BACKUP"
    private const val VERSION = 1
    private const val END = "@end"

    /** Fechas con las que la app puede trabajar (unos mil años alrededor de hoy). */
    private val DAYS = -200_000L..400_000L
    private val MINUTES = 0..1439
    private val STEPS = 0L..1_000_000_000_000L
    private val POSITIVE = 1L..Long.MAX_VALUE

    private class Row(private val cells: List<String>) {
        fun text(i: Int) = cells[i]
        fun long(i: Int, range: LongRange) =
            cells[i].toLongOrNull()?.takeIf { it in range } ?: damaged()
        fun int(i: Int, range: IntRange = Int.MIN_VALUE..Int.MAX_VALUE) =
            cells[i].toIntOrNull()?.takeIf { it in range } ?: damaged()
        fun double(i: Int) = cells[i].toDoubleOrNull()?.takeIf { it.isFinite() } ?: damaged()
        fun bool(i: Int) = cells[i].toBooleanStrictOrNull() ?: damaged()
    }

    private class Table<T>(
        val name: String,
        val columns: List<String>,
        val rows: (BackupData) -> List<T>,
        val key: (T) -> Any,              // lo que no se puede repetir
        val write: (T) -> List<Any>,
        val read: (Row) -> T
    )

    private val hourly = Table(
        "hourly_steps", listOf("day", "hour", "steps"),
        BackupData::hourlySteps, { it.day to it.hour },
        { listOf(it.day, it.hour, it.steps) },
        { HourlySteps(it.long(0, DAYS), it.int(1, 0..23), it.long(2, STEPS)) }
    )
    private val walks = Table(
        "manual_walks", listOf("id", "day", "startMin", "steps", "meters", "createdAt"),
        BackupData::manualWalks, ManualWalk::id,
        { listOf(it.id, it.day, it.startMin, it.steps, it.meters, it.createdAt) },
        {
            ManualWalk(
                id = it.long(0, POSITIVE), day = it.long(1, DAYS), startMin = it.int(2, MINUTES),
                steps = it.long(3, STEPS), meters = it.long(4, STEPS),
                createdAt = it.long(5, 0..Long.MAX_VALUE)
            )
        }
    )
    private val nights = Table(
        "sleep_nights", listOf("day", "bedMin", "wakeMin", "durMin", "auto"),
        BackupData::sleepNights, SleepNight::day,
        { listOf(it.day, it.bedMin, it.wakeMin, it.durMin, it.auto) },
        {
            SleepNight(
                it.long(0, DAYS), it.int(1, MINUTES), it.int(2, MINUTES),
                it.int(3, 0..1440), it.bool(4)
            )
        }
    )
    private val weights = Table(
        "weight_log", listOf("day", "kg"),
        BackupData::weights, WeightEntry::day,
        { listOf(it.day, it.kg) },
        { r -> WeightEntry(r.long(0, DAYS), r.double(1).takeIf { it > 0.0 } ?: damaged()) }
    )
    private val intakes = Table(
        "intake_log", listOf("day", "kcal"),
        BackupData::intakes, IntakeEntry::day,
        { listOf(it.day, it.kcal) },
        { IntakeEntry(it.long(0, DAYS), it.int(1, 0..Int.MAX_VALUE)) }
    )
    private val workouts = Table(
        "workouts", listOf("id", "name", "startAt", "endAt"),
        BackupData::workouts, Workout::id,
        { listOf(it.id, it.name, it.startAt, it.endAt) },
        {
            Workout(
                it.long(0, POSITIVE), it.text(1),
                it.long(2, 0..Long.MAX_VALUE), it.long(3, 0..Long.MAX_VALUE)
            )
        }
    )
    private val sets = Table(
        "workout_sets",
        listOf("id", "workoutId", "day", "exercise", "grp", "kg", "reps", "done", "ord"),
        BackupData::workoutSets, WorkoutSet::id,
        {
            listOf(
                it.id, it.workoutId, it.day, it.exercise, it.grp, it.kg, it.reps, it.done, it.ord
            )
        },
        {
            WorkoutSet(
                it.long(0, POSITIVE), it.long(1, 0..Long.MAX_VALUE), it.long(2, DAYS),
                it.text(3), it.text(4), it.double(5), it.int(6), it.bool(7), it.int(8)
            )
        }
    )
    private val routines = Table(
        "routines", listOf("id", "name"),
        BackupData::routines, Routine::id,
        { listOf(it.id, it.name) },
        { Routine(it.long(0, POSITIVE), it.text(1)) }
    )
    private val routineExercises = Table(
        "routine_exercises", listOf("id", "routineId", "exercise", "grp", "targetSets", "ord"),
        BackupData::routineExercises, RoutineExercise::id,
        { listOf(it.id, it.routineId, it.exercise, it.grp, it.targetSets, it.ord) },
        {
            RoutineExercise(
                it.long(0, POSITIVE), it.long(1, 0..Long.MAX_VALUE), it.text(2), it.text(3),
                it.int(4), it.int(5)
            )
        }
    )
    private val customExercises = Table(
        "custom_exercises", listOf("id", "name", "grp"),
        BackupData::customExercises, CustomExercise::id,
        { listOf(it.id, it.name, it.grp) },
        { CustomExercise(it.long(0, POSITIVE), it.text(1), it.text(2)) }
    )

    /**
     * Texto de la copia. Antes de devolverlo se vuelve a leer: si algún dato no
     * se pudiera recuperar es mejor saberlo ahora que el día que haga falta. Se
     * comparan los textos y no los objetos para que un carácter roto (medio emoji
     * en un nombre), que sale como «?», no impida guardar todo lo demás.
     */
    fun encode(data: BackupData): ByteArray {
        val (body, count) = render(data)
        val bytes = body + "$END\t$count\t${checksum(body)}\n".toByteArray(Charsets.UTF_8)
        if (!render(decode(bytes)).first.contentEquals(body)) damaged()
        return bytes
    }

    /** Todas las secciones, sin la línea final, y cuántas filas tienen. */
    private fun render(data: BackupData): Pair<ByteArray, Int> {
        val out = StringBuilder()
        var count = 0
        fun line(cells: List<Any>) {
            cells.joinTo(out, "\t") { escape(it.toString()) }
            out.append('\n')
        }

        fun <T> section(table: Table<T>) {
            line(listOf("@" + table.name) + table.columns)
            table.rows(data).forEach { line(table.write(it)); count++ }
        }
        line(listOf(MAGIC, VERSION, data.createdAt))
        line(listOf("@profile", "key", "value"))
        data.profile.toSortedMap().forEach { (k, v) -> line(listOf(k, v)); count++ }
        section(hourly)
        section(walks)
        section(nights)
        section(weights)
        section(intakes)
        section(workouts)
        section(sets)
        section(routines)
        section(routineExercises)
        section(customExercises)
        return out.toString().toByteArray(Charsets.UTF_8) to count
    }

    /** Lee y valida la copia entera; lanza [BackupException] sin devolver nada a medias. */
    fun decode(bytes: ByteArray): BackupData {
        val text = try {
            Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
        } catch (_: CharacterCodingException) {
            throw BackupException(BackupException.Reason.NOT_A_BACKUP)
        }
        val header = text.substringBefore('\n').trimEnd('\r').split('\t')
        if (header[0] != MAGIC) throw BackupException(BackupException.Reason.NOT_A_BACKUP)
        val version = header.getOrNull(1)?.toIntOrNull() ?: damaged()
        if (version > VERSION) throw BackupException(BackupException.Reason.NEWER_VERSION)
        if (version != VERSION || header.size != 3) damaged()
        val createdAt = header[2].toLongOrNull()?.takeIf { it >= 0L } ?: damaged()

        val endAt = text.lastIndexOf("\n$END\t")
        if (endAt < 0) damaged()
        val body = text.substring(0, endAt + 1)
        val footer = text.substring(endAt + 1).removeSuffix("\n").split('\t')
        if (footer.size != 3 || footer[2] != checksum(body.toByteArray(Charsets.UTF_8))) damaged()

        val lines = body.removeSuffix("\n").split('\n')
        var at = 1
        var count = 0
        fun rows(name: String, columns: List<String>): List<List<String>> {
            if (lines.getOrNull(at) != (listOf("@$name") + columns).joinToString("\t")) damaged()
            at++
            val out = ArrayList<List<String>>()
            while (at < lines.size && !lines[at].startsWith("@")) {
                val cells = lines[at++].split('\t').map(::unescape)
                if (cells.size != columns.size) damaged()
                out += cells
            }
            count += out.size
            return out
        }

        fun <T> section(table: Table<T>): List<T> {
            val out = rows(table.name, table.columns).map { table.read(Row(it)) }
            if (out.mapTo(HashSet(), table.key).size != out.size) damaged()
            return out
        }

        val profile = HashMap<String, Any>()
        rows("profile", listOf("key", "value")).forEach { (key, value) ->
            val parsed = Prefs.BACKUP_KEYS[key]?.parse(value) ?: damaged()
            if (profile.put(key, parsed) != null) damaged()
        }
        // Los argumentos se evalúan en orden, que es el orden de las secciones
        val data = BackupData(
            createdAt = createdAt,
            profile = profile,
            hourlySteps = section(hourly),
            manualWalks = section(walks),
            sleepNights = section(nights),
            weights = section(weights),
            intakes = section(intakes),
            workouts = section(workouts),
            workoutSets = section(sets),
            routines = section(routines),
            routineExercises = section(routineExercises),
            customExercises = section(customExercises)
        )
        if (at != lines.size || footer[1].toIntOrNull() != count) damaged()
        return data
    }

    private fun checksum(bytes: ByteArray): String =
        "%08x".format(java.util.Locale.ROOT, CRC32().apply { update(bytes) }.value)

    private fun escape(s: String) =
        s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r")

    private fun unescape(s: String): String {
        if ('\\' !in s) return s
        val out = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i++]
            if (c != '\\') {
                out.append(c)
                continue
            }
            when (s.getOrNull(i++)) {
                '\\' -> out.append('\\')
                't' -> out.append('\t')
                'n' -> out.append('\n')
                'r' -> out.append('\r')
                else -> damaged()
            }
        }
        return out.toString()
    }

    private fun damaged(): Nothing = throw BackupException(BackupException.Reason.DAMAGED)
}
