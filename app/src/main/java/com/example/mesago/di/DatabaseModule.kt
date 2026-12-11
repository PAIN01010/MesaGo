package com.example.mesago.di

import android.content.Context
import androidx.room.Room
import com.example.mesago.data.local.migration2To3
import com.example.mesago.data.local.InitialCatalog
import com.example.mesago.data.local.MesaGoDatabase
import com.example.mesago.data.local.AccountDao
import com.example.mesago.data.local.MenuDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): MesaGoDatabase =
        Room.databaseBuilder(context, MesaGoDatabase::class.java, "mesago.db")
            .setQueryExecutor(Dispatchers.IO.asExecutor())
            .setTransactionExecutor(Dispatchers.IO.asExecutor())
            .addMigrations(InitialCatalog.migration1To2, migration2To3)
            .addCallback(InitialCatalog)
            .build()

    @Provides
    fun menus(database: MesaGoDatabase): MenuDao = database.menu()

    @Provides
    fun accounts(database: MesaGoDatabase): AccountDao = database.accounts()
}
