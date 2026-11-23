package com.example.mesago.ui.state

data class RegisterUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmarContrasena: String = "",

    val mostrarContrasena: Boolean = false,
    val mostrarConfirmarContrasena: Boolean = false,

    val cargando: Boolean = false,

    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmarContrasena: String? = null,
    val errorGeneral: String? = null
)