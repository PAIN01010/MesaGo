package com.example.mesago.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.ui.viewmodel.NoticesViewModel

@Composable
fun NoticesScreen(onBack: () -> Unit, viewModel: NoticesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InformationPage("Notificaciones", onBack) {
        if (state.error) {
            Text("No se pudieron cargar los avisos o guardar su estado.",
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error)
        }
        when {
            state.loading -> CircularProgressIndicator(
                Modifier.semantics { contentDescription = "Cargando notificaciones" }
            )
            !state.enabled -> Text("Notificaciones desactivadas. Puedes activarlas en Configuración.")
            state.notices.isEmpty() && !state.error -> Text("Aún no hay avisos de cambios en el menú.")
            else -> {
                if (state.notices.any { it.id > state.readThrough }) {
                    TextButton(onClick = viewModel::markAllRead) { Text("Marcar todos como leídos") }
                }
                state.notices.forEach { notice ->
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(notice.dishName, style = MaterialTheme.typography.titleMedium)
                            Text(notice.action)
                            Text(state.tastyNames[notice.tastyId] ?: "Tasty Food")
                            Text(if (notice.id > state.readThrough) "No leído" else "Leído",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
