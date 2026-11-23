package com.example.mesago.data.repository

import com.example.mesago.data.model.Tasty
import com.example.mesago.data.source.FakeTastyDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeTastyRepository @Inject constructor(
    private val fakeTastyDataSource: FakeTastyDataSource
) : TastyRepository {

    override fun getTastys(): Flow<List<Tasty>> {
        return fakeTastyDataSource.tastys
    }

    override fun getTastyById(tastyId: Int): Flow<Tasty?> {
        return fakeTastyDataSource.getTastyById(tastyId)
    }

    override suspend fun refreshTastys(): Result<Unit> {

        return withContext(Dispatchers.IO) {
            fakeTastyDataSource.refreshTastys()
        }
    }
}