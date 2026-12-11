package com.jotam.mispasos.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * El widget solo se redibujaba cuando el sensor entregaba un lote de pasos. De
 * noche, con el teléfono quieto, no llega ningún lote: a las 00:10 el widget
 * seguía mostrando el total de ayer aunque la app ya había cambiado de día. Lo
 * mismo pasaba al cambiar de huso horario (por ejemplo, al viajar), que mueve la
 * medianoche una hora.
 *
 * Este receptor despierta en la medianoche local —la alarma se reprograma cada
 * vez, así que sigue al huso vigente— y también atiende los cambios de hora y
 * de zona horaria del sistema. En los tres casos redibuja los widgets.
 */
class DayRollReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetUpdater.update(app)
            } finally {
                DayRoll.schedule(app)
                result.finish()
            }
        }
    }
}

object DayRoll {

    /** Programa (o reprograma) el aviso de la próxima medianoche local. */
    fun schedule(context: Context) {
        val app = context.applicationContext
        val am = app.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val zone = ZoneId.systemDefault()
        // 5 s de margen para que LocalDate.now() ya esté del lado del día nuevo
        val next = LocalDate.now(zone).plusDays(1).atStartOfDay(zone)
            .toInstant().toEpochMilli() + 5_000L
        try {
            // Inexacta pero permitida en Doze y sin permiso de alarma exacta:
            // basta con acertar dentro de unos minutos tras la medianoche.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending(app))
        } catch (_: SecurityException) {
            // Algún fabricante restringe las alarmas: quedan el refresco al
            // encender la pantalla y el periódico del propio widget.
        }
    }

    private fun pending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, DayRollReceiver::class.java).setAction(ACTION_DAY_ROLL),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private const val ACTION_DAY_ROLL = "com.jotam.mispasos.DAY_ROLL"
}
