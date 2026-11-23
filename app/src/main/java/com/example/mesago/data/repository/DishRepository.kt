package com.example.mesago.data.repository

import com.example.mesago.data.model.Dish
import kotlinx.coroutines.flow.Flow

interface DishRepository {

    fun getDishesByTasty(
        tastyId: Int
    ): Flow<List<Dish>>

    suspend fun refreshDishes(
        tastyId: Int
    ): Result<Unit>

    suspend fun addDish(
        dish: Dish
    ): Result<Unit>

    suspend fun updateDish(
        dish: Dish
    ): Result<Unit>

    suspend fun deleteDish(
        dishId: Int
    ): Result<Unit>

    suspend fun setDishAvailability(
        dishId: Int,
        disponible: Boolean
    ): Result<Unit>
}