package com.jotam.mispasos.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * El día de hoy (epochDay), siempre al día: cambia al pasar la medianoche y se
 * vuelve a mirar al regresar a la app, que puede llevar abierta desde ayer.
 */
@Composable
fun rememberTodayEpoch(): Long {
    var today by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    LaunchedEffect(Unit) {
        while (true) {
            today = LocalDate.now().toEpochDay()
            delay(30_000)
        }
    }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now().toEpochDay()
        onPauseOrDispose { }
    }
    return today
}
