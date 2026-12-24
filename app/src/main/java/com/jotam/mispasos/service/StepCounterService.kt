package com.jotam.mispasos.service

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.jotam.mispasos.MainActivity
import com.jotam.mispasos.MisPasosApp
import com.jotam.mispasos.R
import com.jotam.mispasos.data.InstallId
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.READING_IGNORED
import com.jotam.mispasos.data.ResetWatch
import com.jotam.mispasos.data.SensorReading
import com.jotam.mispasos.data.StepDao
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.widget.DayRoll
import com.jotam.mispasos.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDateTime

fun hasActivityRecognitionPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACTIVITY_RECOGNITION
    ) == PackageManager.PERMISSION_GRANTED

fun trackingPermissions(): Array<String> = buildList {
    if (Build.VERSION.SDK_INT >= 29) add(Manifest.permission.ACTIVITY_RECOGNITION)
    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
}.toTypedArray()

/**
 * Servicio en primer plano que escucha el sensor TYPE_STEP_COUNTER (acumulativo
 * desde el arranque del teléfono) y guarda los incrementos por hora en Room.
 */
class StepCounterService : LifecycleService(), SensorEventListener {

    private lateinit var prefs: Prefs
    private lateinit var dao: StepDao
    private var sensorManager: SensorManager? = null
    private val counterLock = Mutex()
    private val resetWatch = ResetWatch()

    /** Número de arranques del teléfono: distingue un reinicio de una lectura atrasada. */
    private fun bootCount(): Int =
        Settings.Global.getInt(contentResolver, Settings.Global.BOOT_COUNT, -1)

    /** Detecta acostarse/despertar a partir de encender/apagar/desbloquear. */
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    // Al despertar puede cerrarse una noche: queda en el historial
                    val night = SleepTracker.onScreenEvent(prefs, screenOn = true)
                    lifecycleScope.launch {
                        if (night != null) dao.upsertNight(night)
                        // Estando quieto el sensor no entrega nada, así que el
                        // widget podía llevar horas mostrando el día anterior:
                        // al encender la pantalla se redibuja con la fecha de
                        // ahora (y con el huso horario de ahora).
                        refreshToday()
                    }
                    DayRoll.schedule(this@StepCounterService)
                }
                Intent.ACTION_SCREEN_OFF ->
                    SleepTracker.onScreenEvent(prefs, screenOn = false)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs.get(this)
        dao = StepDatabase.get(this).dao()

        val screenFilter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this, screenReceiver, screenFilter, ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH else 0
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(null), type)
        } catch (e: RuntimeException) {
            // Android 14+ lanza SecurityException si el sistema recrea el
            // servicio (START_STICKY) sin el permiso de actividad física.
            stopSelf()
            return
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor != null) {
            // Entrega por lotes de hasta 5 s para ahorrar batería
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL, 5_000_000)
        }

        DayRoll.schedule(this)
    }

    /** Redibuja notificación y widgets con el total del día en curso. */
    private suspend fun refreshToday() {
        val today = LocalDateTime.now().toLocalDate().toEpochDay()
        updateNotification(dao.totalForDayOnce(today))
        WidgetUpdater.update(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        // También al volver a la app o tras restaurar una copia: el total de hoy
        // pudo cambiar. Sin sensorManager el servicio no llegó a arrancar.
        if (sensorManager != null) lifecycleScope.launch { refreshToday() }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER) return
        // El sistema reutiliza el evento: se copia antes de salir de aquí. Con el
        // teléfono dormido las lecturas llegan tarde, por eso importa su marca.
        val counter = event.values[0].toLong()
        val eventNanos = event.timestamp
        val nowNanos = SystemClock.elapsedRealtimeNanos()
        val nowMs = System.currentTimeMillis()
        lifecycleScope.launch {
            // La lectura y los pasos se guardan juntos en una transacción, y en
            // orden de llegada, para no perder ni duplicar pasos.
            val delta = counterLock.withLock {
                val device = withContext(Dispatchers.IO) { InstallId.get(this@StepCounterService) }
                val reading = SensorReading(counter, bootCount(), device, eventNanos)
                val added = dao.recordCounter(reading, nowNanos, nowMs, prefs.lastCounter)
                when {
                    added != READING_IGNORED -> added.also { resetWatch.clear() }
                    // El contador bajó sin reiniciar el teléfono y ahí sigue
                    resetWatch.onLower(counter, eventNanos) -> {
                        resetWatch.clear()
                        dao.recordCounter(
                            reading, nowNanos, nowMs, prefs.lastCounter, resetConfirmed = true
                        )
                    }
                    else -> READING_IGNORED
                }
            }
            if (delta > 0) refreshToday()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: IllegalArgumentException) {
            // El receptor podría no estar registrado; se ignora.
        }
        super.onDestroy()
    }

    private fun buildNotification(todaySteps: Long?): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (todaySteps != null) {
            getString(R.string.notif_steps_today, NumberFormat.getIntegerInstance().format(todaySteps))
        } else {
            getString(R.string.notif_running)
        }
        return NotificationCompat.Builder(this, MisPasosApp.CHANNEL_TRACKING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(getString(R.string.notif_running))
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(todaySteps: Long) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(todaySteps))
    }

    companion object {
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            if (!hasActivityRecognitionPermission(context)) return
            try {
                ContextCompat.startForegroundService(
                    context, Intent(context, StepCounterService::class.java)
                )
            } catch (_: Exception) {
                // Restricciones de inicio en segundo plano: se reintenta al abrir la app
            }
        }
    }
}
