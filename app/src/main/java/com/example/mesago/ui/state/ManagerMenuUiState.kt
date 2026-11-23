package com.example.mesago.ui.state

import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.Tasty

data class ManagerMenuUiState(
    val tasty: Tasty? = null,
    val dishes: List<Dish> = emptyList(),

    val cargando: Boolean = false,
    val error: String? = null
)