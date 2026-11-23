package com.example.mesago.data.model

data class User(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: UserRole,
    val tastyId: Int? = null
)

enum class UserRole {
    STUDENT,
    MANAGER
}