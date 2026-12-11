package com.example.mesago.data.repository

import androidx.room.withTransaction
import com.example.mesago.data.local.MesaGoDatabase
import com.example.mesago.data.local.MenuNotice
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
    private val database: MesaGoDatabase,
    private val users: RoomUserRepository,
    private val preferences: PreferencesRepository
) : DishRepository {
    private val menu = database.menu()

    override fun getDishesByTasty(tastyId: Int) =
        menu.observeDishes(tastyId).map { rows -> rows.map(DishRow::toModel) }.flowOn(Dispatchers.IO)

    override suspend fun refreshDishes(tastyId: Int) =
        databaseResult { getDishesByTasty(tastyId).first(); Unit }

    override suspend fun addDish(dish: Dish) = write { tastyId ->
        require(dish.tastyId == tastyId) { "El plato pertenece a otro Tasty" }
        menu.insertDish(DishRow(0, tastyId, dish.nombre, dish.descripcion, dish.precio, dish.disponible, dish.photoUri))
        MenuNotice(tastyId = tastyId, dishName = dish.nombre, action = "Agregado al menú")
    }

    override suspend fun updateDish(dish: Dish) = write { tastyId ->
        require(dish.tastyId == tastyId) { "El plato pertenece a otro Tasty" }
        val previous = findDish(dish.id, tastyId)
        if (previous.toModel() == dish) return@write null
        check(menu.updateDish(
            dish.id, tastyId, dish.nombre, dish.descripcion, dish.precio, dish.disponible, dish.photoUri
        ) == 1)
        MenuNotice(tastyId = tastyId, dishName = dish.nombre, action = "Plato actualizado")
    }

    override suspend fun deleteDish(dishId: Int) = write { tastyId ->
        val previous = findDish(dishId, tastyId)
        check(menu.deleteDish(dishId, tastyId) == 1)
        MenuNotice(tastyId = tastyId, dishName = previous.nombre, action = "Retirado del menú")
    }

    override suspend fun setDishAvailability(dishId: Int, disponible: Boolean) = write { tastyId ->
        val previous = findDish(dishId, tastyId)
        if (previous.disponible == disponible) return@write null
        check(menu.setAvailability(dishId, tastyId, disponible) == 1)
        val action = if (disponible) "Disponible" else "Agotado"
        MenuNotice(tastyId = tastyId, dishName = previous.nombre, action = action)
    }

    private fun findDish(id: Int, tastyId: Int): DishRow =
        checkNotNull(menu.findDish(id, tastyId)) { "No se encontró el plato de este Tasty" }

    private suspend fun write(operation: (Int) -> MenuNotice?): Result<Unit> =
        databaseResult {
            users.withManagerTasty { tastyId ->
                val enabled = preferences.preferences.first().notificaciones
                database.withTransaction {
                    val notice = operation(tastyId)
                    if (enabled && notice != null) database.notices().insert(notice)
                }
            }
        }
}
