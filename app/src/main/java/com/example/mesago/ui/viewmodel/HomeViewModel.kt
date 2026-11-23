package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.Tasty
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.ui.state.HomeEvent
import com.example.mesago.ui.state.HomeUiState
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
class HomeViewModel @Inject constructor(
    private val tastyRepository: TastyRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    private val _eventos =
        MutableSharedFlow<HomeEvent>()

    val eventos: SharedFlow<HomeEvent> =
        _eventos.asSharedFlow()

    private var todosLosTastys: List<Tasty> = emptyList()

    init {
        observarTastys()
        refrescarTastys()
    }

    private fun observarTastys() {

        viewModelScope.launch {

            tastyRepository
                .getTastys()
                .collect { lista ->

                    todosLosTastys = lista

                    _uiState.update {
                        it.copy(
                            tastys = filtrar(lista, it.busqueda),
                            tastysActivos = lista.count { tasty -> tasty.abierto }
                        )
                    }
                }
        }
    }

    private fun filtrar(
        lista: List<Tasty>,
        busqueda: String
    ): List<Tasty> {

        return lista.filter {
            it.nombre.contains(busqueda, ignoreCase = true) ||
                    it.ubicacion.contains(busqueda, ignoreCase = true)
        }
    }

    fun onBusquedaChange(
        nuevaBusqueda: String
    ) {
        _uiState.update {
            it.copy(
                busqueda = nuevaBusqueda,
                tastys = filtrar(todosLosTastys, nuevaBusqueda),
                error = null
            )
        }
    }

    fun onTastySeleccionado(
        tastyId: Int
    ) {
        viewModelScope.launch {
            _eventos.emit(HomeEvent.IrAlMenu(tastyId))
        }
    }

    fun limpiarBusqueda() {
        _uiState.update {
            it.copy(
                busqueda = "",
                tastys = todosLosTastys
            )
        }
    }

    fun refrescarTastys() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            tastyRepository
                .refreshTastys()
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
                                    ?: "No se pudieron cargar los puntos Tasty"
                        )
                    }
                }
        }
    }
}