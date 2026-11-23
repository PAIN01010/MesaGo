package com.example.mesago.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mesago.model.Dish
import com.example.mesago.model.SampleData
import com.example.mesago.ui.theme.MesaGoBlack
import com.example.mesago.ui.theme.MesaGoGray
import com.example.mesago.ui.theme.MesaGoLightGray
import com.example.mesago.ui.theme.MesaGoRed
import com.example.mesago.ui.theme.MesaGoWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerMenuScreen(
    onAddDish: () -> Unit,
    onEditDish: (String) -> Unit,
    onSettings: () -> Unit
) {
    val dishes = SampleData.managerDishes

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi menú") },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MesaGoRed,
                    titleContentColor = MesaGoWhite,
                    actionIconContentColor = MesaGoWhite
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddDish,
                containerColor = MesaGoRed,
                contentColor = MesaGoWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar plato")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MesaGoWhite)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                // 88.dp abajo para que el botón flotante no tape el último plato
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(dishes, key = { it.id }) { dish ->
                    ManagerDishCard(
                        dish = dish,
                        onEdit = { onEditDish(dish.id) },
                        onToggleSoldOut = {
                            val i = dishes.indexOfFirst { it.id == dish.id }
                            if (i >= 0) dishes[i] = dish.copy(soldOut = !dish.soldOut)
                        },
                        onDelete = { dishes.remove(dish) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManagerDishCard(
    dish: Dish,
    onEdit: () -> Unit,
    onToggleSoldOut: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MesaGoLightGray.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dish.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MesaGoBlack,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$%.2f".format(dish.price),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MesaGoRed
                )
            }
            Text(text = dish.description, fontSize = 14.sp, color = MesaGoGray)

            if (dish.soldOut) {
                AssistChip(onClick = {}, label = { Text("Agotado") })
            }

            FlowRow {
                TextButton(onClick = onEdit) { Text("Editar", color = MesaGoRed) }
                TextButton(onClick = onToggleSoldOut) {
                    Text(if (dish.soldOut) "Disponible" else "Agotado", color = MesaGoRed)
                }
                TextButton(onClick = onDelete) { Text("Eliminar", color = MesaGoGray) }
            }
        }
    }
}
