package com.jotam.mispasos.data

/** Una lectura del sensor acumulativo, con lo necesario para saber de cuándo es. */
data class SensorReading(
    val counter: Long,
    val boot: Int,       // Settings.Global.BOOT_COUNT; -1 si el sistema no lo da
    val device: String,  // identificador de esta instalación; "" si no se pudo leer
    val nanos: Long      // SensorEvent.timestamp (ns desde el arranque)
)

/** La lectura es menor que la guardada en el mismo arranque: no se guardó nada. */
const val READING_IGNORED = -1L

private const val NANOS_PER_MS = 1_000_000L

/** Más vieja que esto, la marca de tiempo del sensor ya no es de fiar. */
private const val MAX_READING_AGE_NANOS = 24L * 60 * 60 * 1000 * NANOS_PER_MS

private fun SensorState.sameDevice(r: SensorReading) =
    device.isEmpty() || r.device.isEmpty() || device == r.device

private fun SensorState.sameBoot(r: SensorReading) =
    boot < 0 || r.boot < 0 || boot == r.boot

/**
 * Pasos que aporta una lectura respecto a la guardada, o [READING_IGNORED].
 * [legacyCounter] es la lectura que guardaban las versiones anteriores en
 * preferencias (-1 si no hay). [resetConfirmed] indica que el contador bajó sin
 * reiniciar el teléfono y que no era una lectura suelta (ver [ResetWatch]).
 */
fun stepsToAdd(
    prev: SensorState?,
    reading: SensorReading,
    legacyCounter: Long,
    resetConfirmed: Boolean = false
): Long {
    val last = prev?.counter ?: legacyCounter
    return when {
        last < 0 -> 0L                                   // primera lectura: solo la línea base
        // El historial vino de otro teléfono: su contador no tiene nada que ver
        // con el de este, así que solo se toma la nueva línea base.
        prev != null && !prev.sameDevice(reading) -> 0L
        prev != null && !prev.sameBoot(reading) -> reading.counter // reinicio: contador desde 0
        reading.counter >= last -> reading.counter - last
        // Sin arranque conocido, bajar solo puede significar un reinicio
        prev == null || prev.boot < 0 || reading.boot < 0 -> reading.counter
        resetConfirmed -> reading.counter
        else -> READING_IGNORED
    }
}

/** Lo que queda guardado tras aceptar una lectura. */
fun nextSensorState(prev: SensorState?, reading: SensorReading, nowNanos: Long) = SensorState(
    counter = reading.counter,
    boot = reading.boot,
    // Una marca imposible no se guarda: haría dudar de todas las siguientes
    nanos = if (reading.nanos in 1..nowNanos) reading.nanos else 0L,
    device = reading.device.ifEmpty { prev?.device.orEmpty() }
)

/**
 * Momento real (ms) de una lectura. Con el teléfono dormido el sensor guarda sus
 * lecturas y las entrega al despertar, así que la hora de entrega puede ser otra
 * hora u otro día. Si la marca no es creíble (futura, de hace más de un día o
 * anterior a la última lectura guardada) se usa la hora actual.
 */
fun readingTimeMs(prev: SensorState?, reading: SensorReading, nowNanos: Long, nowMs: Long): Long {
    val age = nowNanos - reading.nanos
    val lastNanos =
        if (prev != null && prev.sameDevice(reading) && prev.sameBoot(reading)) prev.nanos else 0L
    val reliable = reading.nanos > 0L && age in 0..MAX_READING_AGE_NANOS &&
        reading.nanos >= lastNanos
    return if (reliable) nowMs - age / NANOS_PER_MS else nowMs
}

/**
 * Distingue una lectura atrasada de un contador que volvió a empezar sin
 * reiniciar el teléfono. Una lectura suelta no cuenta: el reinicio se da por
 * bueno cuando las lecturas menores siguen llegando, sin bajar, durante diez
 * minutos. Si antes vuelve el valor de siempre, no se suma nada dos veces.
 */
class ResetWatch {
    private var since = 0L
    private var lastCounter = -1L

    /** Anota una lectura menor que la guardada; true si ya es un reinicio seguro. */
    fun onLower(counter: Long, nanos: Long): Boolean {
        if (since <= 0L || counter < lastCounter || nanos < since) {
            since = nanos
            lastCounter = counter
            return false
        }
        lastCounter = counter
        return nanos - since >= CONFIRM_NANOS
    }

    fun clear() {
        since = 0L
        lastCounter = -1L
    }

    companion object {
        const val CONFIRM_NANOS = 10L * 60 * 1000 * 1_000_000L
    }
}
