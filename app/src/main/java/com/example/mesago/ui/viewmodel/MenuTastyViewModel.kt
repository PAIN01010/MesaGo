package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.Tasty
import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.ui.state.MenuTastyUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuTastyViewModel @Inject constructor(
    private val dishRepository: DishRepository,
    private val tastyRepository: TastyRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(MenuTastyUiState())

    val uiState: StateFlow<MenuTastyUiState> =
        _uiState.asStateFlow()

    private var dishesJob: Job? = null
    private var tastyJob: Job? = null

    fun cargarMenu(
        tastyId: Int
    ) {

        cargarTasty(tastyId)
        cargarPlatos(tastyId)
    }

    private fun cargarTasty(
        tastyId: Int
    ) {

        tastyJob?.cancel()

        tastyJob = viewModelScope.launch {

            tastyRepository
                .getTastys()
                .collect { tastys ->

                    val tastyEncontrado =
                        tastys.find {
                            it.id == tastyId
                        }

                    _uiState.update {
                        it.copy(
                            tasty = tastyEncontrado
                        )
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
                .collect { lista ->

                    _uiState.update {
                        it.copy(
                            dishes = lista,
                            cargando = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun onTabSeleccionado(
        tab: Int
    ) {

        _uiState.update {
            it.copy(
                tabSeleccionado = tab
            )
        }
    }

    fun onFavoritoChange() {

        _uiState.update {
            it.copy(
                favorito = !it.favorito
            )
        }
    }

    fun refrescarMenu(
        tastyId: Int
    ) {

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
}