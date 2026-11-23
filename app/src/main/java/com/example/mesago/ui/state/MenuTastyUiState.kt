package com.example.mesago.ui.state

import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.Tasty

data class MenuTastyUiState(
    val tasty: Tasty? = null,
    val dishes: List<Dish> = emptyList(),

    val tabSeleccionado: Int = 0,
    val favorito: Boolean = false,

    val cargando: Boolean = false,
    val error: String? = null
)

// Eventos de una sola ejecución (se emiten por SharedFlow).
sealed interface MenuTastyEvent {
    data class IrAlDetalle(val platoId: Int) : MenuTastyEvent
}