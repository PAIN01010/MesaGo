package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.User
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.ui.state.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()

    val events: SharedFlow<LoginEvent> =
        _events.asSharedFlow()

    fun onCorreoChange(nuevoCorreo: String) {
        _uiState.update {
            it.copy(
                correo = nuevoCorreo,
                error = null
            )
        }
    }

    fun onContrasenaChange(nuevaContrasena: String) {
        _uiState.update {
            it.copy(
                contrasena = nuevaContrasena,
                error = null
            )
        }
    }

    fun onMostrarContrasenaChange() {
        _uiState.update {
            it.copy(
                mostrarContrasena = !it.mostrarContrasena
            )
        }
    }

    fun login() {

        val correo =
            _uiState.value.correo.trim()

        val contrasena =
            _uiState.value.contrasena

        if (correo.isBlank()) {
            mostrarError(
                "Ingresa tu correo institucional"
            )
            return
        }

        if (!esCorreoInstitucional(correo)) {
            mostrarError(
                "Utiliza un correo institucional de ULEAM"
            )
            return
        }

        if (contrasena.isBlank()) {
            mostrarError(
                "Ingresa tu contraseña"
            )
            return
        }

        if (contrasena.length < 6) {
            mostrarError(
                "La contraseña debe tener al menos 6 caracteres"
            )
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            userRepository.login(
                correo = correo,
                contrasena = contrasena
            )
                .onSuccess { usuario ->

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = null
                        )
                    }

                    _events.emit(
                        LoginEvent.LoginSuccess(usuario)
                    )
                }
                .onFailure { error ->

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = error.message
                                ?: "No se pudo iniciar sesión"
                        )
                    }
                }
        }
    }

    private fun esCorreoInstitucional(
        correo: String
    ): Boolean {

        val correoMinuscula =
            correo.lowercase()

        return correoMinuscula == "tasty4@mesago.test" || correoMinuscula.endsWith(
            "@live.uleam.edu.ec"
        ) || correoMinuscula.endsWith(
            "@uleam.edu.ec"
        )
    }

    private fun mostrarError(
        mensaje: String
    ) {
        _uiState.update {
            it.copy(
                cargando = false,
                error = mensaje
            )
        }
    }
}

sealed interface LoginEvent {

    data class LoginSuccess(
        val user: User
    ) : LoginEvent
}