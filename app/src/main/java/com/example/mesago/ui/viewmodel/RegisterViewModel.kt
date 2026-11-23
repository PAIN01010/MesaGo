package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.User
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.ui.state.RegisterUiState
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
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> =
        _uiState.asStateFlow()

    private val _events =
        MutableSharedFlow<RegisterEvent>()

    val events: SharedFlow<RegisterEvent> =
        _events.asSharedFlow()

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(
                nombre = nuevoNombre,
                errorNombre = null,
                errorGeneral = null
            )
        }
    }

    fun onCorreoChange(nuevoCorreo: String) {
        _uiState.update {
            it.copy(
                correo = nuevoCorreo,
                errorCorreo = null,
                errorGeneral = null
            )
        }
    }

    fun onContrasenaChange(nuevaContrasena: String) {
        _uiState.update {
            it.copy(
                contrasena = nuevaContrasena,
                errorContrasena = null,
                errorConfirmarContrasena = null,
                errorGeneral = null
            )
        }
    }

    fun onConfirmarContrasenaChange(
        nuevaConfirmacion: String
    ) {
        _uiState.update {
            it.copy(
                confirmarContrasena = nuevaConfirmacion,
                errorConfirmarContrasena = null,
                errorGeneral = null
            )
        }
    }

    fun onMostrarContrasenaChange() {
        _uiState.update {
            it.copy(
                mostrarContrasena =
                    !it.mostrarContrasena
            )
        }
    }

    fun onMostrarConfirmarContrasenaChange() {
        _uiState.update {
            it.copy(
                mostrarConfirmarContrasena =
                    !it.mostrarConfirmarContrasena
            )
        }
    }

    fun register() {

        limpiarErrores()

        val estado =
            _uiState.value

        val nombre =
            estado.nombre.trim()

        val correo =
            estado.correo.trim()

        val contrasena =
            estado.contrasena

        val confirmarContrasena =
            estado.confirmarContrasena

        var hayError = false

        if (nombre.isBlank()) {
            _uiState.update {
                it.copy(
                    errorNombre =
                        "Ingresa tu nombre completo"
                )
            }

            hayError = true
        }

        if (correo.isBlank()) {

            _uiState.update {
                it.copy(
                    errorCorreo =
                        "Ingresa tu correo institucional"
                )
            }

            hayError = true

        } else if (!esCorreoInstitucional(correo)) {

            _uiState.update {
                it.copy(
                    errorCorreo =
                        "Utiliza tu correo institucional de ULEAM"
                )
            }

            hayError = true
        }

        if (contrasena.isBlank()) {

            _uiState.update {
                it.copy(
                    errorContrasena =
                        "Ingresa una contraseña"
                )
            }

            hayError = true

        } else if (!esContrasenaSegura(contrasena)) {

            _uiState.update {
                it.copy(
                    errorContrasena =
                        "La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula, un número y un carácter especial"
                )
            }

            hayError = true
        }

        if (confirmarContrasena.isBlank()) {

            _uiState.update {
                it.copy(
                    errorConfirmarContrasena =
                        "Confirma tu contraseña"
                )
            }

            hayError = true

        } else if (
            contrasena != confirmarContrasena
        ) {

            _uiState.update {
                it.copy(
                    errorConfirmarContrasena =
                        "Las contraseñas no coinciden"
                )
            }

            hayError = true
        }

        if (hayError) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    errorGeneral = null
                )
            }

            userRepository.register(
                nombre = nombre,
                correo = correo,
                contrasena = contrasena
            )
                .onSuccess { usuario ->

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            errorGeneral = null
                        )
                    }

                    _events.emit(
                        RegisterEvent.RegisterSuccess(
                            usuario
                        )
                    )
                }

                .onFailure { error ->

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            errorGeneral =
                                error.message
                                    ?: "No se pudo crear la cuenta"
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

        return correoMinuscula.endsWith(
            "@live.uleam.edu.ec"
        ) || correoMinuscula.endsWith(
            "@uleam.edu.ec"
        )
    }

    private fun esContrasenaSegura(
        contrasena: String
    ): Boolean {

        val tieneMayuscula =
            contrasena.any {
                it.isUpperCase()
            }

        val tieneMinuscula =
            contrasena.any {
                it.isLowerCase()
            }

        val tieneNumero =
            contrasena.any {
                it.isDigit()
            }

        val tieneCaracterEspecial =
            contrasena.any {
                !it.isLetterOrDigit()
            }

        return contrasena.length >= 8 &&
                tieneMayuscula &&
                tieneMinuscula &&
                tieneNumero &&
                tieneCaracterEspecial
    }

    private fun limpiarErrores() {
        _uiState.update {
            it.copy(
                errorNombre = null,
                errorCorreo = null,
                errorContrasena = null,
                errorConfirmarContrasena = null,
                errorGeneral = null
            )
        }
    }
}

sealed interface RegisterEvent {

    data class RegisterSuccess(
        val user: User
    ) : RegisterEvent
}