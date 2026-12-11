package com.jotam.mispasos.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Scope propio para anotar el peso. El peso se guarda desde pantallas que se
 * cierran en el mismo clic (la hoja de perfil, el asistente inicial) y el
 * `rememberCoroutineScope` de un composable se CANCELA al salir de la
 * composición: la escritura moriría antes de llegar a Room.
 */
private val weightIo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/** Pesos que se aceptan como reales; fuera de ahí es un dedazo. */
private val PLAUSIBLE_KG = 20.0..400.0

/**
 * Anota el peso del día en el historial. Una fila por día: si te pesas dos
 * veces, manda la última.
 */
fun logWeight(context: Context, kg: Float, day: Long = LocalDate.now().toEpochDay()) {
    if (kg.isNaN() || kg.toDouble() !in PLAUSIBLE_KG) return
    val dao = StepDatabase.get(context).dao()
    weightIo.launch { dao.upsertWeight(WeightEntry(day, kg.toDouble())) }
}
