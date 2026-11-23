package com.example.mesago.data.repository

import com.example.mesago.data.model.User
import com.example.mesago.data.source.FakeUserDataSource
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeUserRepository @Inject constructor(
    private val fakeUserDataSource: FakeUserDataSource,
    private val preferencesRepository: PreferencesRepository
) : UserRepository {

    private val sessionMutex = Mutex()
    private var sessionRestored = false

    override fun getCurrentUser(): Flow<User?> {
        return fakeUserDataSource.currentUser
    }

    override suspend fun login(correo: String, contrasena: String): Result<User> =
        sessionMutex.withLock {
            try {
                withContext(Dispatchers.IO) {
                    fakeUserDataSource.login(correo, contrasena) { user ->
                        preferencesRepository.saveSession(fakeUserDataSource.demoEmail(user))
                    }
                }
            } catch (error: IOException) {
                Result.failure(IllegalStateException("No se pudo guardar la sesión", error))
            }
        }

    override suspend fun register(nombre: String, correo: String, contrasena: String): Result<User> =
        sessionMutex.withLock {
            try {
                withContext(Dispatchers.IO) {
                    fakeUserDataSource.register(nombre, correo, contrasena) {
                        preferencesRepository.saveSession(null)
                    }
                }
            } catch (error: IOException) {
                Result.failure(IllegalStateException("No se pudo actualizar la sesión", error))
            }
        }

    override suspend fun restoreSession() {
        sessionMutex.withLock {
            if (!sessionRestored) {
                fakeUserDataSource.restoreDemoSession(preferencesRepository.rememberedEmail())
                sessionRestored = true
            }
        }
    }

    override suspend fun setKeepSession(enabled: Boolean) {
        sessionMutex.withLock {
            val email = fakeUserDataSource.demoEmail(fakeUserDataSource.currentUser.value)
            preferencesRepository.setKeepSession(enabled, email)
        }
    }

    override suspend fun logout() {
        sessionMutex.withLock {
            preferencesRepository.saveSession(null)
            fakeUserDataSource.logout()
        }
    }
}
