package com.example.mesago.ui.state

data class DishFormUiState(
    val dishId: Int? = null,
    val tastyId: Int? = null,

    val nombre: String = "",
    val descripcion: String = "",
    val precio: String = "",
    val disponible: Boolean = true,
    val photoUri: String? = null,

    val editando: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,

    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorPrecio: String? = null,
    val errorGeneral: String? = null
)