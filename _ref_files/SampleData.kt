package com.example.mesago.model

import androidx.compose.runtime.mutableStateListOf

object SampleData {
    // Lista compartida entre el menú del encargado y el formulario (sin ViewModel en esta etapa)
    val managerDishes = mutableStateListOf(
        Dish("1", "Encebollado", "Pescado, yuca y cebolla encurtida", 3.50),
        Dish("2", "Arroz con pollo", "Con menestra y ensalada", 3.00),
        Dish("3", "Jugo natural", "Fruta de temporada", 1.00, soldOut = true)
    )
}
