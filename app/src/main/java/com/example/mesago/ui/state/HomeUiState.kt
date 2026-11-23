package com.example.mesago.ui.state

import com.example.mesago.data.model.Tasty

data class HomeUiState(
    val busqueda: String = "",
    // Tasty ya filtrados por la búsqueda (la lógica de filtrado vive en el ViewModel).
    val tastys: List<Tasty> = emptyList(),
    val tastysActivos: Int = 0,
    val cargando: Boolean = false,
    val error: String? = null
)

// Eventos de una sola ejecución (se emiten por SharedFlow).
sealed interface HomeEvent {
    data class IrAlMenu(val tastyId: Int) : HomeEvent
}