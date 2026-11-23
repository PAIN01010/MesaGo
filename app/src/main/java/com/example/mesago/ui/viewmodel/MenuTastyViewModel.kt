package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.ui.state.MenuTastyEvent
import com.example.mesago.ui.state.MenuTastyUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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

    private val _eventos =
        MutableSharedFlow<MenuTastyEvent>()

    val eventos: SharedFlow<MenuTastyEvent> =
        _eventos.asSharedFlow()

    private var menuJob: Job? = null

    fun cargarMenu(
        tastyId: Int
    ) {

        menuJob?.cancel()

        menuJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            combine(
                tastyRepository.getTastyById(tastyId),
                dishRepository.getDishesByTasty(tastyId)
            ) { tasty, platos ->
                tasty to platos
            }.collect { (tasty, platos) ->

                _uiState.update {
                    it.copy(
                        tasty = tasty,
                        dishes = platos,
                        cargando = false,
                        error =
                            if (tasty == null) {
                                "No se encontró el punto Tasty"
                            } else {
                                null
                            }
                    )
                }
            }
        }
    }

    fun onPlatoSeleccionado(
        platoId: Int
    ) {
        viewModelScope.launch {
            _eventos.emit(MenuTastyEvent.IrAlDetalle(platoId))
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