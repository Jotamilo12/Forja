package com.jotam.mispasos.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Scope propio para anotar lo comido, por el mismo motivo que el del peso: se
 * guarda desde una tarjeta que puede desaparecer de la composición en el mismo
 * clic y un `rememberCoroutineScope` cancelaría la escritura a medias.
 */
private val intakeIo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/** Techo de cordura: por encima de esto es un dedazo, no una comilona. */
const val MAX_KCAL = 20_000

/**
 * Anota (o corrige) las kcal de una fecha. Un 0 borra la anotación: dejar el
 * día en blanco es distinto de decir que comiste cero, y el balance necesita
 * distinguirlo para no dibujar un déficit imposible.
 *
 * Un valor fuera de rango se rechaza sin tocar lo guardado (antes borraba la
 * anotación del día sin avisar). Devuelve false en ese caso.
 */
fun logIntake(context: Context, kcal: Int, day: Long = LocalDate.now().toEpochDay()): Boolean {
    if (kcal != 0 && kcal !in 1..MAX_KCAL) return false
    val dao = StepDatabase.get(context).dao()
    intakeIo.launch {
        if (kcal == 0) dao.deleteIntake(day) else dao.upsertIntake(IntakeEntry(day, kcal))
    }
    return true
}

/** Minutos que se le suponen a una serie con su descanso. */
private const val MIN_PER_SET = 3.5

/** Tope de gimnasio que se cuenta en un día, por si un día anotas de más. */
private const val MAX_GYM_MIN = 150.0

/**
 * Gasto de UN día concreto. La TMB por 1,2 (vivir: digerir, moverte por casa,
 * trabajar sentado) más lo que de verdad hiciste ese día. Caminar y entrenar
 * entran NETOS, sin el metabolismo de reposo de esos minutos, que ya está
 * dentro de la TMB.
 *
 * Es distinto del gasto diario "medio" de la tarjeta de números, que multiplica
 * la TMB por tu actividad de los últimos 30 días: aquel sirve para decidir
 * cuánto comer en general, este para juzgar UN día, y por eso un domingo en el
 * sofá y un sábado de 15.000 pasos no dan la misma cifra.
 *
 * La fuerza se estima a 4,5 MET (3,5 netos), que es lo que suele medirse en
 * entrenamiento con pesas contando los descansos.
 */
fun dailyBurn(bmr: Double, profile: UserProfile, steps: Long, gymSets: Int): Int {
    val weight = profile.weightKg ?: 70.0
    val gymMin = (gymSets * MIN_PER_SET).coerceIn(0.0, MAX_GYM_MIN)
    val gymKcal = 3.5 * 1.05 * weight * gymMin / 60.0
    return (bmr * 1.2 + stepsToKcalNet(steps, profile) + gymKcal).roundToInt()
}
