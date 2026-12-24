package com.jotam.mispasos.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jotam.mispasos.widget.DayRoll

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Actualizar la app también detiene el servicio, y Android no lo vuelve a
        // levantar solo: sin esto no se contaba hasta abrir Forja.
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            StepCounterService.start(context)
            // El reinicio borra las alarmas: hay que volver a pedir la de
            // medianoche aunque el servicio no arranque (permiso denegado).
            DayRoll.schedule(context)
        }
    }
}
