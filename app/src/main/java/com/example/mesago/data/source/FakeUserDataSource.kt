package com.example.mesago.data.source

import com.example.mesago.data.model.User
import com.example.mesago.data.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeUserDataSource @Inject constructor() {

    private val _currentUser =
        MutableStateFlow<User?>(null)

    val currentUser: StateFlow<User?> =
        _currentUser.asStateFlow()

    private val cuentasDemo =
        listOf(

            UsuarioRegistrado(
                user = User(
                    id = 1,
                    nombre = "Estudiante Demo",
                    correo = "estudiante@live.uleam.edu.ec",
                    rol = UserRole.STUDENT,
                    tastyId = null
                ),
                contrasena = "MesaGo123@"
            ),

            UsuarioRegistrado(
                user = User(
                    id = 2,
                    nombre = "Encargado Tasty Central",
                    correo = "central@uleam.edu.ec",
                    rol = UserRole.MANAGER,
                    tastyId = 1
                ),
                contrasena = "MesaGo123@"
            ),

            UsuarioRegistrado(
                user = User(
                    id = 3,
                    nombre = "Encargado Tasty Ingeniería",
                    correo = "ingenieria@uleam.edu.ec",
                    rol = UserRole.MANAGER,
                    tastyId = 2
                ),
                contrasena = "MesaGo123@"
            ),

            UsuarioRegistrado(
                user = User(
                    id = 4,
                    nombre = "Encargado Tasty Salud",
                    correo = "salud@uleam.edu.ec",
                    rol = UserRole.MANAGER,
                    tastyId = 3
                ),
                contrasena = "MesaGo123@"
            )
        )

    private val usuariosRegistrados = cuentasDemo.toMutableList()

    fun demoEmail(user: User?): String? =
        cuentasDemo.firstOrNull { it.user == user }?.user?.correo

    fun restoreDemoSession(email: String?) {
        _currentUser.value = cuentasDemo.firstOrNull { it.user.correo == email }?.user
    }

    suspend fun login(
        correo: String,
        contrasena: String,
        beforeSignIn: suspend (User) -> Unit
    ): Result<User> {

        delay(800)

        val correoLimpio =
            correo.trim()

        val usuarioRegistrado =
            usuariosRegistrados.find {

                it.user.correo.equals(
                    correoLimpio,
                    ignoreCase = true
                ) &&
                        it.contrasena == contrasena
            }

        return if (usuarioRegistrado != null) {
            beforeSignIn(usuarioRegistrado.user)

            _currentUser.value =
                usuarioRegistrado.user

            Result.success(
                usuarioRegistrado.user
            )

        } else {

            Result.failure(
                IllegalArgumentException(
                    "El correo o la contraseña no son correctos"
                )
            )
        }
    }

    suspend fun register(
        nombre: String,
        correo: String,
        contrasena: String,
        beforeSignIn: suspend (User) -> Unit
    ): Result<User> {

        delay(800)

        val nombreLimpio =
            nombre.trim()

        val correoLimpio =
            correo.trim()

        val correoYaExiste =
            usuariosRegistrados.any {

                it.user.correo.equals(
                    correoLimpio,
                    ignoreCase = true
                )
            }

        if (correoYaExiste) {

            return Result.failure(
                IllegalArgumentException(
                    "Este correo ya tiene una cuenta registrada"
                )
            )
        }

        val nuevoId =
            (usuariosRegistrados.maxOfOrNull {
                it.user.id
            } ?: 0) + 1

        val nuevoUsuario =
            User(
                id = nuevoId,
                nombre = nombreLimpio,
                correo = correoLimpio,
                rol = UserRole.STUDENT,
                tastyId = null
            )

        beforeSignIn(nuevoUsuario)
        usuariosRegistrados.add(
            UsuarioRegistrado(
                user = nuevoUsuario,
                contrasena = contrasena
            )
        )

        _currentUser.value =
            nuevoUsuario

        return Result.success(
            nuevoUsuario
        )
    }

    suspend fun logout() {

        delay(300)

        _currentUser.value = null
    }
}

private data class UsuarioRegistrado(
    val user: User,
    val contrasena: String
)