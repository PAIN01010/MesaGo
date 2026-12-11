package com.example.mesago.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.mesago.data.local.AccountDao
import com.example.mesago.data.local.AccountRow
import com.example.mesago.data.model.User
import com.example.mesago.data.model.UserRole
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class RoomUserRepository @Inject constructor(
    private val accounts: AccountDao,
    private val preferences: PreferencesRepository
) : UserRepository {
    private val sessionMutex = Mutex()
    private val currentUser = MutableStateFlow<User?>(null)
    private var sessionRestored = false

    override fun getCurrentUser() = currentUser.asStateFlow()

    override suspend fun login(correo: String, contrasena: String): Result<User> =
        sessionMutex.withLock {
            databaseResult {
                val account = accounts.find(normalize(correo))
                require(account != null && MessageDigest.isEqual(
                    account.passwordHash, passwordHash(contrasena, account.salt)
                )) { "El correo o la contraseña no son correctos" }
                signIn(account.toModel())
            }
        }

    override suspend fun register(nombre: String, correo: String, contrasena: String): Result<User> =
        sessionMutex.withLock {
            databaseResult {
                val salt = ByteArray(16).also(SecureRandom()::nextBytes)
                val account = AccountRow(
                    0, nombre.trim(), normalize(correo), UserRole.STUDENT.name, null,
                    salt, passwordHash(contrasena, salt)
                )
                val id = try {
                    accounts.insert(account).toInt()
                } catch (error: SQLiteConstraintException) {
                    throw IllegalArgumentException("Este correo ya tiene una cuenta registrada", error)
                }
                signIn(account.copy(id = id).toModel())
            }
        }

    override suspend fun updateProfileName(userId: Int, name: String): Result<Unit> =
        sessionMutex.withLock {
            databaseResult {
                val user = currentUser.value
                check(user != null && user.id == userId) { "Vuelve a iniciar sesión" }
                val trimmedName = name.trim()
                require(trimmedName.length in 2..60) { "Escribe un nombre de 2 a 60 caracteres" }
                check(accounts.updateName(user.id, trimmedName) == 1) { "No se encontró la cuenta" }
                currentUser.value = user.copy(nombre = trimmedName)
            }
        }

    override suspend fun restoreSession() {
        sessionMutex.withLock {
            if (!sessionRestored) {
                currentUser.value = withContext(Dispatchers.IO) {
                    preferences.rememberedEmail()?.let { accounts.find(it)?.toModel() }
                }
                sessionRestored = true
            }
        }
    }

    override suspend fun setKeepSession(enabled: Boolean) {
        sessionMutex.withLock { preferences.setKeepSession(enabled, currentUser.value?.correo) }
    }

    override suspend fun logout() {
        sessionMutex.withLock {
            preferences.saveSession(null)
            currentUser.value = null
            sessionRestored = true
        }
    }

    internal suspend fun <T> withManagerTasty(action: suspend (Int) -> T): T =
        sessionMutex.withLock {
            val user = currentUser.value
            check(user != null && user.rol == UserRole.MANAGER) { "Solo un encargado puede modificar platos" }
            action(checkNotNull(user.tastyId) { "El encargado no tiene un Tasty asignado" })
        }

    private suspend fun signIn(user: User): User {
        preferences.saveSession(user.correo)
        currentUser.value = user
        sessionRestored = true
        return user
    }

    private fun normalize(email: String) = email.trim().lowercase(Locale.ROOT)

    private fun passwordHash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 600_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
