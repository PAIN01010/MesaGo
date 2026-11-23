package com.example.mesago.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.ui.state.DetallePlatoUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetallePlatoViewModel @Inject constructor(
    private val dishRepository: DishRepository,
    private val tastyRepository: TastyRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(DetallePlatoUiState())

    val uiState: StateFlow<DetallePlatoUiState> =
        _uiState.asStateFlow()

    private var cargarJob: Job? = null

    fun cargarDetalle(
        platoId: Int,
        tastyId: Int
    ) {

        cargarJob?.cancel()

        cargarJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    error = null
                )
            }

            var platoEncontrado = false
            var tastyEncontrado = false

            launch {

                dishRepository
                    .getDishesByTasty(tastyId)
                    .collect { platos ->

                        val dish =
                            platos.find {
                                it.id == platoId
                            }

                        platoEncontrado =
                            dish != null

                        _uiState.update {
                            it.copy(
                                dish = dish
                            )
                        }

                        actualizarEstadoCarga(
                            platoEncontrado = platoEncontrado,
                            tastyEncontrado = tastyEncontrado
                        )
                    }
            }

            launch {

                tastyRepository
                    .getTastys()
                    .collect { tastys ->

                        val tasty =
                            tastys.find {
                                it.id == tastyId
                            }

                        tastyEncontrado =
                            tasty != null

                        _uiState.update {
                            it.copy(
                                tasty = tasty
                            )
                        }

                        actualizarEstadoCarga(
                            platoEncontrado = platoEncontrado,
                            tastyEncontrado = tastyEncontrado
                        )
                    }
            }
        }
    }

    fun onFavoritoChange() {

        _uiState.update {
            it.copy(
                favorito = !it.favorito
            )
        }
    }

    private fun actualizarEstadoCarga(
        platoEncontrado: Boolean,
        tastyEncontrado: Boolean
    ) {

        if (
            platoEncontrado &&
            tastyEncontrado
        ) {

            _uiState.update {
                it.copy(
                    cargando = false,
                    error = null
                )
            }

        } else if (
            !platoEncontrado &&
            !tastyEncontrado
        ) {

            _uiState.update {
                it.copy(
                    cargando = false,
                    error =
                        "No se pudo encontrar la información solicitada"
                )
            }
        }
    }
}