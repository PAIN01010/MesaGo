package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.repository.PreferencesRepository
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.data.repository.TastyRepository
import kotlinx.coroutines.flow.collectLatest
import com.example.mesago.ui.state.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferencesRepository: PreferencesRepository,
    private val tastyRepository: TastyRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(SettingsUiState())

    val uiState: StateFlow<SettingsUiState> =
        _uiState.asStateFlow()

    private val _events =
        MutableSharedFlow<SettingsEvent>()

    val events: SharedFlow<SettingsEvent> =
        _events.asSharedFlow()

    init {
        observarUsuario()
        viewModelScope.launch {
            preferencesRepository.preferences.collect { preferences ->
                _uiState.update { it.copy(preferences = preferences) }
            }
        }
    }

    private fun observarUsuario() {

        viewModelScope.launch {
            userRepository.getCurrentUser().collectLatest { usuario ->
                _uiState.update { it.copy(usuario = usuario, tastyAsignado = null) }
                usuario?.tastyId?.let { id ->
                    tastyRepository.getTastyById(id).collect { tasty ->
                        _uiState.update { it.copy(tastyAsignado = tasty?.nombre) }
                    }
                }
            }
        }
    }

    fun onModoOscuroChange(activado: Boolean) = guardarPreferencia {
        preferencesRepository.setDarkMode(activado)
    }

    fun onMantenerSesionChange(activado: Boolean) = guardarPreferencia {
        userRepository.setKeepSession(activado)
    }

    fun onNotificacionesChange(activado: Boolean) = guardarPreferencia {
        preferencesRepository.setNotifications(activado)
    }

    private fun guardarPreferencia(update: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                update()
            } catch (_: IOException) {
                _uiState.update { it.copy(error = "No se pudo guardar la preferencia") }
            }
        }
    }

    fun cambiarNombre(userId: Int, nombre: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(userRepository.updateProfileName(userId, nombre))
        }
    }

    fun cerrarSesion() {

        if (_uiState.value.cerrandoSesion) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cerrandoSesion = true,
                    error = null
                )
            }

            try {

                userRepository.logout()

                _uiState.update {
                    it.copy(
                        cerrandoSesion = false
                    )
                }

                _events.emit(
                    SettingsEvent.LogoutSuccess
                )

            } catch (error: Exception) {

                _uiState.update {
                    it.copy(
                        cerrandoSesion = false,
                        error =
                            error.message
                                ?: "No se pudo cerrar la sesión"
                    )
                }
            }
        }
    }

    fun limpiarError() {

        _uiState.update {
            it.copy(
                error = null
            )
        }
    }
}

sealed interface SettingsEvent {

    data object LogoutSuccess : SettingsEvent
}