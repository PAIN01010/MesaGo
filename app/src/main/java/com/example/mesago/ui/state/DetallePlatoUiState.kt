package com.example.mesago.ui.state

import com.example.mesago.data.model.Dish
import com.example.mesago.data.model.Tasty

data class DetallePlatoUiState(
    val dish: Dish? = null,
    val tasty: Tasty? = null,

    val favorito: Boolean = false,

    val cargando: Boolean = false,
    val error: String? = null
)