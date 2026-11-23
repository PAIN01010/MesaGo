package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.data.repository.UserRepository
import com.example.mesago.ui.state.ManagerMenuUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagerMenuViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tastyRepository: TastyRepository,
    private val dishRepository: DishRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ManagerMenuUiState())

    val uiState: StateFlow<ManagerMenuUiState> =
        _uiState.asStateFlow()

    private var dishesJob: Job? = null
    private var tastyJob: Job? = null

    init {
        cargarDatosDelEncargado()
    }

    private fun cargarDatosDelEncargado() {

        viewModelScope.launch {

            userRepository
                .getCurrentUser()
                .collect { usuario ->

                    if (usuario == null) {

                        _uiState.update {
                            it.copy(
                                cargando = false,
                                error = "No hay una sesión activa"
                            )
                        }

                        return@collect
                    }

                    val tastyId =
                        usuario.tastyId

                    if (tastyId == null) {

                        _uiState.update {
                            it.copy(
                                cargando = false,
                                error =
                                    "Este usuario no tiene un punto Tasty asignado"
                            )
                        }

                        return@collect
                    }

                    cargarTasty(tastyId)
                    cargarPlatos(tastyId)
                }
        }
    }

    private fun cargarTasty(
        tastyId: Int
    ) {

        tastyJob?.cancel()

        tastyJob = viewModelScope.launch {

            tastyRepository
                .getTastys()
                .collect { tastys ->

                    val tasty =
                        tastys.find {
                            it.id == tastyId
                        }

                    if (tasty == null) {

                        _uiState.update {
                            it.copy(
                                error =
                                    "No se encontró el punto Tasty asignado"
                            )
                        }

                    } else {

                        _uiState.update {
                            it.copy(
                                tasty = tasty,
                                error = null
                            )
                        }
                    }
                }
        }
    }

    private fun cargarPlatos(
        tastyId: Int
    ) {

        dishesJob?.cancel()

        dishesJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            dishRepository
                .getDishesByTasty(tastyId)
                .collect { dishes ->

                    _uiState.update {
                        it.copy(
                            dishes = dishes,
                            cargando = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun cambiarDisponibilidad(
        dishId: Int,
        disponibleActual: Boolean
    ) {

        viewModelScope.launch {

            dishRepository
                .setDishAvailability(
                    dishId = dishId,
                    disponible = !disponibleActual
                )
                .onFailure { error ->

                    _uiState.update {
                        it.copy(
                            error =
                                error.message
                                    ?: "No se pudo cambiar la disponibilidad del plato"
                        )
                    }
                }
        }
    }

    fun eliminarPlato(
        dishId: Int
    ) {

        val perteneceAlTasty =
            _uiState.value.dishes.any {
                it.id == dishId
            }

        if (!perteneceAlTasty) {

            _uiState.update {
                it.copy(
                    error =
                        "No puedes eliminar un plato que no pertenece a tu Tasty"
                )
            }

            return
        }

        viewModelScope.launch {

            dishRepository
                .deleteDish(
                    dishId = dishId
                )
                .onFailure { error ->

                    _uiState.update {
                        it.copy(
                            error =
                                error.message
                                    ?: "No se pudo eliminar el plato"
                        )
                    }
                }
        }
    }

    fun refrescarMenu() {

        val tastyId =
            _uiState.value.tasty?.id

        if (tastyId == null) {

            _uiState.update {
                it.copy(
                    error =
                        "No se encontró el punto Tasty asignado"
                )
            }

            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            dishRepository
                .refreshDishes(tastyId)
                .onSuccess {

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = null
                        )
                    }
                }
                .onFailure { error ->

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error =
                                error.message
                                    ?: "No se pudo actualizar el menú"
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