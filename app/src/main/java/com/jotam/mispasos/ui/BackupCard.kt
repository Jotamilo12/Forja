package com.jotam.mispasos.ui

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jotam.mispasos.R
import com.jotam.mispasos.data.BackupData
import com.jotam.mispasos.data.BackupException
import com.jotam.mispasos.data.BackupStore
import com.jotam.mispasos.service.StepCounterService
import com.jotam.mispasos.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Scope propio: cambiar de pestaña no debe cortar una copia a medias. */
private val backupIo = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

/** Contenido de la tarjeta de Ajustes para exportar e importar una copia. */
@Composable
fun BackupSection() {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    var busy by remember { mutableStateOf(false) }
    // Resultado de la última operación: texto y si es un error
    var message by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }
    // Copia ya leída y validada, a la espera de que el usuario confirme
    var pending by remember { mutableStateOf<BackupData?>(null) }

    fun run(errorText: Int, action: suspend () -> Int?) {
        busy = true
        message = null
        backupIo.launch {
            message = try {
                action()?.let { it to false }
            } catch (e: BackupException) {
                Log.w("Forja", "Copia: ${e.reason}", e)
                when (e.reason) {
                    BackupException.Reason.NOT_A_BACKUP -> R.string.backup_not_a_backup
                    BackupException.Reason.NEWER_VERSION -> R.string.backup_newer
                    BackupException.Reason.DAMAGED ->
                        if (errorText == R.string.backup_import_error) R.string.backup_damaged
                        else errorText
                } to true
            } catch (e: Exception) {
                Log.w("Forja", "Copia", e)
                errorText to true
            } finally {
                busy = false
            }
        }
    }

    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) run(R.string.backup_export_error) {
            BackupStore.export(app, uri)
            R.string.backup_export_ok
        }
    }
    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) run(R.string.backup_import_error) {
            pending = BackupStore.load(app, uri)
            null
        }
    }

    Text(
        stringResource(R.string.backup_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = { runCatching { exporter.launch("Forja-${LocalDate.now()}.txt") } },
            enabled = !busy,
            modifier = Modifier.weight(1f)
        ) { Text(stringResource(R.string.backup_export)) }
        OutlinedButton(
            // Cada gestor de archivos etiqueta los .txt a su manera: se muestran
            // todos y es la validación la que decide si es una copia.
            onClick = { runCatching { importer.launch(arrayOf("*/*")) } },
            enabled = !busy,
            modifier = Modifier.weight(1f)
        ) { Text(stringResource(R.string.backup_import)) }
    }
    message?.let { (text, isError) ->
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
        )
    }

    pending?.let { data ->
        val date = remember(data, locale) {
            Instant.ofEpochMilli(data.createdAt).atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                    .withLocale(locale))
        }
        val days = remember(data) {
            data.hourlySteps.filter { it.steps > 0 }.distinctBy { it.day }.size
        }
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.backup_replace_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.backup_replace_body, date,
                        NumberFormat.getIntegerInstance(locale).format(days)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    run(R.string.backup_import_error) {
                        BackupStore.restore(app, data)
                        // Los datos ya están a salvo: un fallo al redibujar no es un error
                        runCatching { WidgetUpdater.update(app) }
                        StepCounterService.start(app)
                        R.string.backup_import_ok
                    }
                }) { Text(stringResource(R.string.backup_replace_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
