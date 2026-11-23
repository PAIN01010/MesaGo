package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.model.Tasty
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.ui.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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

    private val _tastys =
        MutableStateFlow<List<Tasty>>(emptyList())

    val tastys: StateFlow<List<Tasty>> =
        _tastys.asStateFlow()

    init {
        observarTastys()
        refrescarTastys()
    }

    private fun observarTastys() {

        viewModelScope.launch {

            tastyRepository
                .getTastys()
                .collect { lista ->

                    _tastys.value = lista
                }
        }
    }

    fun onBusquedaChange(
        nuevaBusqueda: String
    ) {
        _uiState.update {
            it.copy(
                busqueda = nuevaBusqueda,
                error = null
            )
        }
    }

    fun limpiarBusqueda() {
        _uiState.update {
            it.copy(
                busqueda = ""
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