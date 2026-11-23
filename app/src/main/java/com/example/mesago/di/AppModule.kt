package com.example.mesago.di

import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.FakeDishRepository
import com.example.mesago.data.repository.FakeTastyRepository
import com.example.mesago.data.repository.FakeUserRepository
import com.example.mesago.data.repository.TastyRepository
import com.example.mesago.data.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        fakeUserRepository: FakeUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindTastyRepository(
        fakeTastyRepository: FakeTastyRepository
    ): TastyRepository

    @Binds
    @Singleton
    abstract fun bindDishRepository(
        fakeDishRepository: FakeDishRepository
    ): DishRepository
}