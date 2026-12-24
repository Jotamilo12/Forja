package com.jotam.mispasos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.jotam.mispasos.MainActivity
import com.jotam.mispasos.R
import com.jotam.mispasos.data.Prefs
import com.jotam.mispasos.data.StepDatabase
import com.jotam.mispasos.data.goalAverage
import com.jotam.mispasos.data.goalPercent
import com.jotam.mispasos.data.stepsToKm
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

/**
 * Refresca los widgets de la pantalla de inicio con los datos de hoy.
 * El servicio de conteo lo llama en cada lote del sensor (~5 s).
 */
object WidgetUpdater {

    suspend fun update(context: Context) {
        val app = context.applicationContext
        val db = StepDatabase.get(app)
        val today = LocalDate.now().toEpochDay()
        val steps = db.dao().totalForDayOnce(today)
        // Con meta por promedio, el avance es el del período y no el de hoy
        val period = Prefs.get(app).goalPeriod
        val average = if (period == Prefs.PERIOD_DAILY) null
                      else db.dao().goalAverage(period, today)
        render(app, steps, average)
    }

    private fun render(
        context: Context,
        steps: Long,
        average: Long?
    ) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val prefs = Prefs.get(context)
        val profile = prefs.userProfile
        val goal = prefs.effectiveGoalSteps
        val progress = average ?: steps
        val percent = goalPercent(progress, goal)
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        val nf = NumberFormat.getIntegerInstance()
        val stepsText = nf.format(steps)
        // Con meta por distancia, los textos de meta se muestran en km
        val distanceGoal = prefs.goalType == Prefs.GOAL_TYPE_DISTANCE
        val goalText = if (distanceGoal) "%.1f km".format(locale, prefs.goalDistanceM / 1000.0)
                       else nf.format(goal)
        val currentText = if (distanceGoal) "%.1f".format(locale, stepsToKm(progress, profile))
                          else nf.format(progress)
        val averageText = context.getString(R.string.widget_average_of, currentText, goalText)
        val openApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

        fun push(cls: Class<*>, build: () -> RemoteViews) {
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            ids.forEach { id -> manager.updateAppWidget(id, build()) }
        }

        push(StepsWidgetSmall::class.java) {
            RemoteViews(context.packageName, R.layout.widget_steps_small).apply {
                setTextViewText(R.id.widget_steps, stepsText)
                setOnClickPendingIntent(R.id.widget_root, openApp)
            }
        }

        push(StepsWidgetProgress::class.java) {
            RemoteViews(context.packageName, R.layout.widget_steps_progress).apply {
                setTextViewText(R.id.widget_steps, stepsText)
                setTextViewText(R.id.widget_percent, "$percent %")
                setProgressBar(R.id.widget_bar, 100, percent.coerceIn(0, 100), false)
                setTextViewText(
                    R.id.widget_goal,
                    if (average != null) averageText
                    else context.getString(R.string.goal_progress, goalText)
                )
                setOnClickPendingIntent(R.id.widget_root, openApp)
            }
        }

        // Porcentaje gigante de la meta
        push(StepsWidgetPercent::class.java) {
            RemoteViews(context.packageName, R.layout.widget_percent).apply {
                setTextViewText(R.id.widget_percent, "$percent %")
                setTextViewText(
                    R.id.widget_sub,
                    if (average != null) averageText
                    else context.getString(R.string.widget_of, currentText, goalText)
                )
                setOnClickPendingIntent(R.id.widget_root, openApp)
            }
        }
    }
}

/** Todos los widgets se refrescan igual; solo cambia el layout. */
abstract class BaseStepsWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetUpdater.update(context)
            } finally {
                result.finish()
            }
        }
    }
}

class StepsWidgetSmall : BaseStepsWidget()
class StepsWidgetProgress : BaseStepsWidget()
class StepsWidgetPercent : BaseStepsWidget()
