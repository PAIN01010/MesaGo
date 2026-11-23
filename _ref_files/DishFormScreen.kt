package com.example.mesago.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mesago.model.Dish
import com.example.mesago.model.SampleData
import com.example.mesago.ui.theme.MesaGoBlack
import com.example.mesago.ui.theme.MesaGoGray
import com.example.mesago.ui.theme.MesaGoRed
import com.example.mesago.ui.theme.MesaGoWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishFormScreen(
    dishId: String?,      // null = agregar plato, con id = editar
    onBack: () -> Unit
) {
    val dishes = SampleData.managerDishes
    val existing = dishId?.let { id -> dishes.find { it.id == id } }

    var nombre by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var descripcion by rememberSaveable { mutableStateOf(existing?.description ?: "") }
    var precio by rememberSaveable { mutableStateOf(existing?.price?.toString() ?: "") }
    var agotado by rememberSaveable { mutableStateOf(existing?.soldOut ?: false) }
    var error by rememberSaveable { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MesaGoBlack,
        unfocusedTextColor = MesaGoBlack,
        focusedLabelColor = MesaGoRed,
        unfocusedLabelColor = MesaGoGray,
        cursorColor = MesaGoRed,
        focusedBorderColor = MesaGoRed,
        unfocusedBorderColor = MesaGoGray
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "Agregar plato" else "Editar plato") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MesaGoRed,
                    titleContentColor = MesaGoWhite,
                    navigationIconContentColor = MesaGoWhite
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MesaGoWhite)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del plato") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio ($)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = agotado,
                    onCheckedChange = { agotado = it },
                    colors = CheckboxDefaults.colors(checkedColor = MesaGoRed)
                )
                Text("Marcar como agotado", color = MesaGoBlack)
            }

            if (error) {
                Text(
                    text = "Completa el nombre y un precio válido",
                    color = MesaGoRed,
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = {
                    val p = precio.replace(',', '.').toDoubleOrNull()
                    if (nombre.isBlank() || p == null) {
                        error = true
                    } else {
                        val plato = Dish(
                            id = existing?.id ?: System.currentTimeMillis().toString(),
                            name = nombre.trim(),
                            description = descripcion.trim(),
                            price = p,
                            soldOut = agotado
                        )
                        if (existing == null) {
                            dishes.add(plato)
                        } else {
                            val i = dishes.indexOfFirst { it.id == existing.id }
                            if (i >= 0) dishes[i] = plato
                        }
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MesaGoRed)
            ) {
                Text(
                    text = "Guardar",
                    color = MesaGoWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        }
    }
}
