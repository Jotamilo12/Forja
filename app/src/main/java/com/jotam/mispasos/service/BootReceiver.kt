package com.jotam.mispasos.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jotam.mispasos.widget.DayRoll

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            StepCounterService.start(context)
            // El reinicio borra las alarmas: hay que volver a pedir la de
            // medianoche aunque el servicio no arranque (permiso denegado).
            DayRoll.schedule(context)
        }
    }
}
