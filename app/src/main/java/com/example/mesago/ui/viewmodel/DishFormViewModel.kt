package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.Dish
import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.ui.state.DishFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DishFormViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val dishRepository: DishRepository
) : ViewModel() {

    fun onPhotoSelected(uri: String) {
        _uiState.update { it.copy(photoUri = uri, errorGeneral = null) }
    }

    fun onPhotoError() {
        _uiState.update { it.copy(errorGeneral = "No se pudo abrir la imagen seleccionada") }
    }

    private val _uiState =
        MutableStateFlow(DishFormUiState())

    val uiState: StateFlow<DishFormUiState> =
        _uiState.asStateFlow()

    private val _events =
        MutableSharedFlow<DishFormEvent>()

    val events: SharedFlow<DishFormEvent> =
        _events.asSharedFlow()

    fun inicializar(
        dishId: Int?
    ) {

        if (_uiState.value.tastyId != null) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    errorGeneral = null
                )
            }

            val usuario =
                userRepository
                    .getCurrentUser()
                    .first()

            if (usuario == null) {

                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorGeneral =
                            "No hay una sesión activa"
                    )
                }

                return@launch
            }

            val tastyId =
                usuario.tastyId

            if (tastyId == null) {

                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorGeneral =
                            "Este usuario no tiene un punto Tasty asignado"
                    )
                }

                return@launch
            }

            _uiState.update {
                it.copy(
                    tastyId = tastyId,
                    dishId = dishId,
                    editando = dishId != null
                )
            }

            if (dishId != null) {
                cargarPlato(
                    dishId = dishId,
                    tastyId = tastyId
                )
            } else {

                _uiState.update {
                    it.copy(
                        cargando = false
                    )
                }
            }
        }
    }

    private suspend fun cargarPlato(
        dishId: Int,
        tastyId: Int
    ) {

        val platos =
            dishRepository
                .getDishesByTasty(tastyId)
                .first()

        val dish =
            platos.find {
                it.id == dishId
            }

        if (dish == null) {

            _uiState.update {
                it.copy(
                    cargando = false,
                    errorGeneral =
                        "No se encontró el plato que deseas editar"
                )
            }

            return
        }

        _uiState.update {
            it.copy(
                dishId = dish.id,
                tastyId = dish.tastyId,
                nombre = dish.nombre,
                descripcion = dish.descripcion,
                precio = dish.precio.toString(),
                disponible = dish.disponible,
                photoUri = dish.photoUri,
                editando = true,
                cargando = false,
                errorGeneral = null
            )
        }
    }

    fun onNombreChange(
        nuevoNombre: String
    ) {

        _uiState.update {
            it.copy(
                nombre = nuevoNombre,
                errorNombre = null,
                errorGeneral = null
            )
        }
    }

    fun onDescripcionChange(
        nuevaDescripcion: String
    ) {

        _uiState.update {
            it.copy(
                descripcion = nuevaDescripcion,
                errorDescripcion = null,
                errorGeneral = null
            )
        }
    }

    fun onPrecioChange(
        nuevoPrecio: String
    ) {

        val valorPermitido =
            nuevoPrecio.all {
                it.isDigit() ||
                        it == '.' ||
                        it == ','
            }

        if (!valorPermitido) {
            return
        }

        _uiState.update {
            it.copy(
                precio = nuevoPrecio,
                errorPrecio = null,
                errorGeneral = null
            )
        }
    }

    fun onDisponibleChange(
        disponible: Boolean
    ) {

        _uiState.update {
            it.copy(
                disponible = disponible
            )
        }
    }

    fun guardar() {

        limpiarErrores()

        val estado =
            _uiState.value

        val tastyId =
            estado.tastyId

        if (tastyId == null) {

            _uiState.update {
                it.copy(
                    errorGeneral =
                        "No se encontró el punto Tasty asignado"
                )
            }

            return
        }

        val nombre =
            estado.nombre.trim()

        val descripcion =
            estado.descripcion.trim()

        val precioTexto =
            estado.precio
                .trim()
                .replace(",", ".")

        var hayError = false

        if (nombre.isBlank()) {

            _uiState.update {
                it.copy(
                    errorNombre =
                        "Ingresa el nombre del plato"
                )
            }

            hayError = true
        }

        if (descripcion.isBlank()) {

            _uiState.update {
                it.copy(
                    errorDescripcion =
                        "Ingresa una descripción del plato"
                )
            }

            hayError = true
        }

        val precio =
            precioTexto.toDoubleOrNull()

        if (precio == null) {

            _uiState.update {
                it.copy(
                    errorPrecio =
                        "Ingresa un precio válido"
                )
            }

            hayError = true

        } else if (precio <= 0.0) {

            _uiState.update {
                it.copy(
                    errorPrecio =
                        "El precio debe ser mayor que 0"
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
                    guardando = true,
                    errorGeneral = null
                )
            }

            if (
                estado.editando &&
                estado.dishId != null
            ) {

                val dishActualizado =
                    Dish(
                        id = estado.dishId,
                        tastyId = tastyId,
                        nombre = nombre,
                        descripcion = descripcion,
                        precio = precio!!,
                        disponible =
                            estado.disponible,
                        photoUri = estado.photoUri
                    )

                dishRepository
                    .updateDish(
                        dishActualizado
                    )
                    .onSuccess {

                        _uiState.update {
                            it.copy(
                                guardando = false
                            )
                        }

                        _events.emit(
                            DishFormEvent.Guardado
                        )
                    }
                    .onFailure { error ->

                        _uiState.update {
                            it.copy(
                                guardando = false,
                                errorGeneral =
                                    error.message
                                        ?: "No se pudo actualizar el plato"
                            )
                        }
                    }

            } else {

                val nuevoDish =
                    Dish(
                        id = 0,
                        tastyId = tastyId,
                        nombre = nombre,
                        descripcion = descripcion,
                        precio = precio!!,
                        disponible =
                            estado.disponible,
                        photoUri = estado.photoUri
                    )

                dishRepository
                    .addDish(
                        nuevoDish
                    )
                    .onSuccess {

                        _uiState.update {
                            it.copy(
                                guardando = false
                            )
                        }

                        _events.emit(
                            DishFormEvent.Guardado
                        )
                    }
                    .onFailure { error ->

                        _uiState.update {
                            it.copy(
                                guardando = false,
                                errorGeneral =
                                    error.message
                                        ?: "No se pudo agregar el plato"
                            )
                        }
                    }
            }
        }
    }

    private fun limpiarErrores() {

        _uiState.update {
            it.copy(
                errorNombre = null,
                errorDescripcion = null,
                errorPrecio = null,
                errorGeneral = null
            )
        }
    }
}

sealed interface DishFormEvent {

    data object Guardado : DishFormEvent
}