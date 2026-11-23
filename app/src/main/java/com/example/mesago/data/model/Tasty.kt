package com.example.mesago.data.model

data class Tasty(
    val id: Int,
    val nombre: String,
    val sigla: String,
    val ubicacion: String,
    val horario: String,
    val descripcion: String,
    val abierto: Boolean
)