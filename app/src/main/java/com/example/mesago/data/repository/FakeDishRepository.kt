package com.example.mesago.data.repository

import com.example.mesago.data.model.Dish
import com.example.mesago.data.source.FakeDishDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeDishRepository @Inject constructor(
    private val fakeDishDataSource: FakeDishDataSource
) : DishRepository {

    override fun getDishesByTasty(
        tastyId: Int
    ): Flow<List<Dish>> {

        return fakeDishDataSource
            .getDishesByTasty(tastyId)
    }

    override suspend fun refreshDishes(
        tastyId: Int
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeDishDataSource.refreshDishes(
                tastyId = tastyId
            )
        }
    }

    override suspend fun addDish(
        dish: Dish
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeDishDataSource.addDish(
                dish = dish
            )
        }
    }

    override suspend fun updateDish(
        dish: Dish
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeDishDataSource.updateDish(
                dish = dish
            )
        }
    }

    override suspend fun deleteDish(
        dishId: Int
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeDishDataSource.deleteDish(
                dishId = dishId
            )
        }
    }

    override suspend fun setDishAvailability(
        dishId: Int,
        disponible: Boolean
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeDishDataSource.setDishAvailability(
                dishId = dishId,
                disponible = disponible
            )
        }
    }
}