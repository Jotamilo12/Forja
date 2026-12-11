package com.jotam.mispasos.ui.gym

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.jotam.mispasos.R
import com.jotam.mispasos.data.ExerciseCatalog
import com.jotam.mispasos.data.ExerciseHowTo
import java.util.Locale

/**
 * Hoja "¿Cómo se hace?": la protagonista es la ANIMACIÓN del movimiento
 * (mini figura repitiendo el ejercicio) + el muñeco con el músculo que
 * trabaja. El texto queda plegado como extra y el botón de video abre
 * YouTube externo (FORJA sigue sin permiso de internet).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseHowToSheet(exercise: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val grp = ExerciseCatalog.groupOf(exercise)
    val steps = ExerciseHowTo.stepsFor(exercise, locale)
    val tip = ExerciseHowTo.tipFor(exercise, locale)
    var wordsOpen by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        ExerciseCatalog.nameOf(exercise, locale),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        ExerciseCatalog.groupLabel(grp, locale),
                        style = MaterialTheme.typography.bodySmall,
                        color = ExerciseCatalog.groupColor(grp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                // Muñeco con el músculo que trabaja, iluminado en su color
                MuscleFigure(groups = setOf(grp), size = 52.dp)
            }
            Spacer(Modifier.height(14.dp))

            // La estrella de la ficha: el movimiento repitiéndose en bucle
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AnimatedExercisePicto(exercise = exercise, size = 230.dp)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.howto_legend),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val url = ExerciseHowTo.videoSearchUrl(exercise, locale)
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    } catch (_: ActivityNotFoundException) {
                        // Sin YouTube ni navegador: no hay dónde abrirlo
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.howto_video), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.howto_video_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Extra: la técnica en palabras, plegada por defecto
            Spacer(Modifier.height(10.dp))
            if (steps.isNotEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.animateContentSize()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { wordsOpen = !wordsOpen }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.howto_steps),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (wordsOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (wordsOpen) {
                            Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
                                steps.forEachIndexed { i, step ->
                                    Row(Modifier.padding(vertical = 3.dp)) {
                                        Text(
                                            "${i + 1}.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.width(22.dp)
                                        )
                                        Text(
                                            step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                tip?.let {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "💡 $it",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Ejercicio personalizado: no hay pasos escritos, solo el video
                Text(
                    stringResource(R.string.howto_custom),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
