package com.example.mesago.ui.state

import com.example.mesago.data.model.AppPreferences
import com.example.mesago.data.model.User

data class SettingsUiState(
    val usuario: User? = null,
    val tastyAsignado: String? = null,

    val preferences: AppPreferences = AppPreferences(),

    val cerrandoSesion: Boolean = false,
    val error: String? = null
)