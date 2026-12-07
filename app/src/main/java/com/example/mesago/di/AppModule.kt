package com.example.mesago.di

import com.example.mesago.data.repository.DishRepository
import com.example.mesago.data.repository.RoomDishRepository
import com.example.mesago.data.repository.RoomTastyRepository
import com.example.mesago.data.repository.RoomUserRepository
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
        roomUserRepository: RoomUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindTastyRepository(
        roomTastyRepository: RoomTastyRepository
    ): TastyRepository

    @Binds
    @Singleton
    abstract fun bindDishRepository(
        roomDishRepository: RoomDishRepository
    ): DishRepository
}
