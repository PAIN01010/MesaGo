package com.example.mesago.data.source

import com.example.mesago.data.model.Tasty
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeTastyDataSource @Inject constructor() {

    private val _tastys = MutableStateFlow(
        listOf(
            Tasty(
                id = 1,
                nombre = "Tasty Central",
                sigla = "TC",
                ubicacion = "Edificio Central",
                horario = "07:00 - 15:00",
                descripcion = "Desayunos, almuerzos y bebidas",
                abierto = true
            ),
            Tasty(
                id = 2,
                nombre = "Tasty Ingeniería",
                sigla = "TI",
                ubicacion = "Facultad de Ingeniería",
                horario = "07:00 - 14:30",
                descripcion = "Comida rápida, almuerzos y snacks",
                abierto = true
            ),
            Tasty(
                id = 3,
                nombre = "Tasty Ciencias de la Salud",
                sigla = "TS",
                ubicacion = "Facultad de Ciencias de la Salud",
                horario = "07:30 - 14:00",
                descripcion = "Desayunos, almuerzos y bebidas",
                abierto = false
            )
        )
    )

    val tastys: StateFlow<List<Tasty>> =
        _tastys.asStateFlow()

    fun getTastyById(tastyId: Int): Flow<Tasty?> {
        return _tastys.map { lista ->
            lista.find { it.id == tastyId }
        }
    }

    suspend fun refreshTastys(): Result<Unit> {

        delay(800)

        return Result.success(Unit)
    }
}