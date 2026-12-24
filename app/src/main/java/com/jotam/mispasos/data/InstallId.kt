package com.jotam.mispasos.data

import android.content.Context
import java.io.File
import java.util.UUID

/**
 * Identificador al azar de esta instalación. Vive en la carpeta que Android no
 * copia a otros teléfonos: así, si el historial llega a un teléfono nuevo con la
 * lectura del sensor del viejo, se nota y no se suman pasos que no son.
 */
object InstallId {
    @Volatile
    private var cached: String? = null

    fun get(context: Context): String = cached ?: synchronized(this) {
        cached ?: read(context).also { if (it.isNotEmpty()) cached = it }
    }

    private fun read(context: Context): String = runCatching {
        val file = File(context.noBackupFilesDir, "install_id")
        val saved = if (file.exists()) file.readText().trim() else ""
        saved.ifEmpty { UUID.randomUUID().toString().also { file.writeText(it) } }
    }.getOrDefault("")
}
