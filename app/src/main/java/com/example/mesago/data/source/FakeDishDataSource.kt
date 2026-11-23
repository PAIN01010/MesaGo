package com.example.mesago.data.source

import com.example.mesago.data.model.Dish
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeDishDataSource @Inject constructor() {

    private val _dishes = MutableStateFlow(
        listOf(
            Dish(
                id = 1,
                tastyId = 1,
                nombre = "Desayuno tradicional",
                descripcion = "Bolón, huevo y café.",
                precio = 2.50,
                disponible = true
            ),
            Dish(
                id = 2,
                tastyId = 1,
                nombre = "Almuerzo del día",
                descripcion = "Sopa, plato fuerte y bebida.",
                precio = 3.50,
                disponible = true
            ),
            Dish(
                id = 3,
                tastyId = 1,
                nombre = "Sándwich mixto",
                descripcion = "Jamón, queso y vegetales.",
                precio = 2.00,
                disponible = false
            ),
            Dish(
                id = 4,
                tastyId = 2,
                nombre = "Hamburguesa universitaria",
                descripcion = "Carne, queso, vegetales y papas.",
                precio = 3.00,
                disponible = true
            ),
            Dish(
                id = 5,
                tastyId = 2,
                nombre = "Combo de pollo",
                descripcion = "Pollo, arroz, ensalada y bebida.",
                precio = 3.75,
                disponible = true
            ),
            Dish(
                id = 6,
                tastyId = 2,
                nombre = "Empanada de queso",
                descripcion = "Empanada horneada rellena de queso.",
                precio = 1.25,
                disponible = true
            ),
            Dish(
                id = 7,
                tastyId = 3,
                nombre = "Ensalada completa",
                descripcion = "Vegetales frescos, pollo y aderezo.",
                precio = 3.25,
                disponible = false
            ),
            Dish(
                id = 8,
                tastyId = 3,
                nombre = "Yogur con frutas",
                descripcion = "Yogur natural con frutas y granola.",
                precio = 2.25,
                disponible = false
            )
        )
    )

    fun getDishesByTasty(
        tastyId: Int
    ): Flow<List<Dish>> {

        return _dishes.map { dishes ->
            dishes.filter {
                it.tastyId == tastyId
            }
        }
    }

    suspend fun refreshDishes(
        tastyId: Int
    ): Result<Unit> {

        delay(800)

        return Result.success(Unit)
    }

    suspend fun addDish(
        dish: Dish
    ): Result<Unit> {

        delay(500)

        val nuevoId =
            (_dishes.value.maxOfOrNull {
                it.id
            } ?: 0) + 1

        val nuevoDish =
            dish.copy(
                id = nuevoId
            )

        _dishes.value =
            _dishes.value + nuevoDish

        return Result.success(Unit)
    }

    suspend fun updateDish(
        dish: Dish
    ): Result<Unit> {

        delay(500)

        val existe =
            _dishes.value.any {
                it.id == dish.id
            }

        if (!existe) {
            return Result.failure(
                IllegalArgumentException(
                    "No se encontró el plato que deseas editar"
                )
            )
        }

        _dishes.value =
            _dishes.value.map {
                if (it.id == dish.id) {
                    dish
                } else {
                    it
                }
            }

        return Result.success(Unit)
    }

    suspend fun deleteDish(
        dishId: Int
    ): Result<Unit> {

        delay(500)

        val existe =
            _dishes.value.any {
                it.id == dishId
            }

        if (!existe) {
            return Result.failure(
                IllegalArgumentException(
                    "No se encontró el plato que deseas eliminar"
                )
            )
        }

        _dishes.value =
            _dishes.value.filter {
                it.id != dishId
            }

        return Result.success(Unit)
    }

    suspend fun setDishAvailability(
        dishId: Int,
        disponible: Boolean
    ): Result<Unit> {

        delay(400)

        val existe =
            _dishes.value.any {
                it.id == dishId
            }

        if (!existe) {
            return Result.failure(
                IllegalArgumentException(
                    "No se encontró el plato"
                )
            )
        }

        _dishes.value =
            _dishes.value.map { dish ->

                if (dish.id == dishId) {
                    dish.copy(
                        disponible = disponible
                    )
                } else {
                    dish
                }
            }

        return Result.success(Unit)
    }
}