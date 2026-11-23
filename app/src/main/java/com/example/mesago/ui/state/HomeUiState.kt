package com.example.mesago.ui.state

data class HomeUiState(
    val busqueda: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)