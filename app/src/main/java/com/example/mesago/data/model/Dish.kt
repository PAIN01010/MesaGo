package com.example.mesago.data.model

data class Dish(
    val id: Int,
    val tastyId: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val disponible: Boolean,
    val photoUri: String? = null
)