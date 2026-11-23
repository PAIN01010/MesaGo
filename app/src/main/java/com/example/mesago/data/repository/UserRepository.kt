package com.example.mesago.data.repository

import com.example.mesago.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun getCurrentUser(): Flow<User?>

    suspend fun login(
        correo: String,
        contrasena: String
    ): Result<User>

    suspend fun register(
        nombre: String,
        correo: String,
        contrasena: String
    ): Result<User>

    suspend fun restoreSession()

    suspend fun setKeepSession(enabled: Boolean)

    suspend fun logout()
}