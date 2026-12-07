package com.example.mesago.data.repository

import com.example.mesago.data.local.DishRow
import com.example.mesago.data.local.MenuDao
import com.example.mesago.data.local.TastyRow
import com.example.mesago.data.model.Dish
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal suspend fun <T> databaseResult(operation: suspend () -> T): Result<T> =
    withContext(Dispatchers.IO) {
        try {
            Result.success(operation())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

class RoomTastyRepository @Inject constructor(private val menu: MenuDao) : TastyRepository {
    override fun getTastys() =
        menu.observeTastys().map { rows -> rows.map(TastyRow::toModel) }.flowOn(Dispatchers.IO)

    override fun getTastyById(tastyId: Int) =
        menu.observeTasty(tastyId).map { it?.toModel() }.flowOn(Dispatchers.IO)

    override suspend fun refreshTastys() = databaseResult { getTastys().first(); Unit }
}

class RoomDishRepository @Inject constructor(
    private val menu: MenuDao,
    private val users: RoomUserRepository
) : DishRepository {
    override fun getDishesByTasty(tastyId: Int) =
        menu.observeDishes(tastyId).map { rows -> rows.map(DishRow::toModel) }.flowOn(Dispatchers.IO)

    override suspend fun refreshDishes(tastyId: Int) =
        databaseResult { getDishesByTasty(tastyId).first(); Unit }

    override suspend fun addDish(dish: Dish) = write { tastyId ->
        require(dish.tastyId == tastyId) { "El plato pertenece a otro Tasty" }
        menu.insertDish(DishRow(0, tastyId, dish.nombre, dish.descripcion, dish.precio, dish.disponible, dish.photoUri))
    }

    override suspend fun updateDish(dish: Dish) = write { tastyId ->
        require(dish.tastyId == tastyId) { "El plato pertenece a otro Tasty" }
        check(menu.updateDish(
            dish.id, tastyId, dish.nombre, dish.descripcion, dish.precio, dish.disponible, dish.photoUri
        ) == 1) { "No se encontró el plato de este Tasty" }
    }

    override suspend fun deleteDish(dishId: Int) = write { tastyId ->
        check(menu.deleteDish(dishId, tastyId) == 1) { "No se encontró el plato de este Tasty" }
    }

    override suspend fun setDishAvailability(dishId: Int, disponible: Boolean) = write { tastyId ->
        check(menu.setAvailability(dishId, tastyId, disponible) == 1) {
            "No se encontró el plato de este Tasty"
        }
    }

    private suspend fun write(operation: suspend (Int) -> Unit) =
        databaseResult { users.withManagerTasty(operation) }
}
