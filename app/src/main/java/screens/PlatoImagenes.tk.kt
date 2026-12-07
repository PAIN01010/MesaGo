package com.example.mesago.screens

import androidx.annotation.DrawableRes
import com.example.mesago.R

// Miniatura cuadrada (lista del menú). Devuelve null si el plato no tiene foto asignada.
@DrawableRes
fun imagenDePlato(nombre: String): Int? = when (nombre.trim().lowercase()) {
    "pollo al horno" -> R.drawable.plato_pollo_al_horno
    "seco de carne" -> R.drawable.plato_seco_de_carne
    "encebollado" -> R.drawable.plato_encebollado
    "jugo natural" -> R.drawable.plato_jugo_natural
    "desayuno tradicional" -> R.drawable.plato_desayuno_tradicional
    "almuerzo del día" -> R.drawable.plato_almuerzo_del_dia
    "sándwich mixto" -> R.drawable.plato_sandwich_mixto
    "hamburguesa universitaria" -> R.drawable.plato_hamburguesa_universitaria
    "combo de pollo" -> R.drawable.plato_combo_de_pollo
    "empanada de queso" -> R.drawable.plato_empanada_de_queso
    "ensalada completa" -> R.drawable.plato_ensalada_completa
    "yogur con frutas" -> R.drawable.plato_yogur_con_frutas
    else -> null
}

// Foto horizontal (pantalla de detalle).
@DrawableRes
fun imagenDetalleDePlato(nombre: String): Int? = when (nombre.trim().lowercase()) {
    "pollo al horno" -> R.drawable.plato_detalle_pollo_al_horno
    "seco de carne" -> R.drawable.plato_detalle_seco_de_carne
    "encebollado" -> R.drawable.plato_detalle_encebollado
    "jugo natural" -> R.drawable.plato_detalle_jugo_natural
    "desayuno tradicional" -> R.drawable.plato_desayuno_tradicional
    "almuerzo del día" -> R.drawable.plato_almuerzo_del_dia
    "sándwich mixto" -> R.drawable.plato_sandwich_mixto
    "hamburguesa universitaria" -> R.drawable.plato_hamburguesa_universitaria
    "combo de pollo" -> R.drawable.plato_combo_de_pollo
    "empanada de queso" -> R.drawable.plato_empanada_de_queso
    "ensalada completa" -> R.drawable.plato_ensalada_completa
    "yogur con frutas" -> R.drawable.plato_yogur_con_frutas
    else -> null
}