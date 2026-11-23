package com.example.mesago.data.repository

import com.example.mesago.data.model.Tasty
import kotlinx.coroutines.flow.Flow

interface TastyRepository {

    fun getTastys(): Flow<List<Tasty>>

    fun getTastyById(tastyId: Int): Flow<Tasty?>

    suspend fun refreshTastys(): Result<Unit>
}