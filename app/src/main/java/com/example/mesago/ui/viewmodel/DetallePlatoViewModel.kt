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
import kotlinx.coroutines.flow.combine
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

            combine(
                dishRepository.getDishesByTasty(tastyId),
                tastyRepository.getTastyById(tastyId)
            ) { platos, tasty ->
                platos.find { it.id == platoId } to tasty
            }.collect { (dish, tasty) ->

                _uiState.update {
                    it.copy(
                        dish = dish,
                        tasty = tasty,
                        cargando = false,
                        error =
                            if (dish == null) {
                                "No se pudo encontrar la información solicitada"
                            } else {
                                null
                            }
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
}