@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mesago.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.R
import com.example.mesago.data.model.Dish
import com.example.mesago.ui.viewmodel.ManagerMenuViewModel


@Composable
fun ManagerMenuScreen(
    onNotificationsClick: () -> Unit,
    onAddDish: () -> Unit = {},
    onEditDish: (String) -> Unit = {},
    onSettings: () -> Unit = {},
    onStatisticsTab: () -> Unit = {},
    onProfileTab: () -> Unit = {},
    viewModel: ManagerMenuViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val total = uiState.dishes.size

    val agotados =
        uiState.dishes.count {
            !it.disponible
        }

    val disponibles =
        uiState.dishes.count {
            it.disponible
        }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,

        topBar = {

            TopAppBar(
                navigationIcon = {

                    IconButton(
                        onClick = onSettings
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Menu,
                            contentDescription =
                                "Abrir configuración",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                title = {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Image(
                            painter =
                                painterResource(
                                    R.drawable.mesago_logo
                                ),
                            contentDescription =
                                "Logo MesaGo",
                            modifier =
                                Modifier.size(28.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(
                            text = "Menú",
                            fontWeight =
                                FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            viewModel.refrescarMenu()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Refresh,
                            contentDescription =
                                "Actualizar menú",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Notifications,
                            contentDescription =
                                "Notificaciones",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onProfileTab
                    ) {

                        Box(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.12f
                                    )
                                ),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Person,
                                contentDescription =
                                    "Perfil",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },

                colors =
                    TopAppBarDefaults
                        .topAppBarColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceContainerLow
                        )
            )
        },

        bottomBar = {

            NavigationBar(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ) {

                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.Restaurant,
                            contentDescription =
                                "Menú"
                        )
                    },
                    label = {

                        Text(
                            text = "Menú",
                            fontSize = 11.sp
                        )
                    },
                    colors =
                        managerNavColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onStatisticsTab,
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.BarChart,
                            contentDescription =
                                "Estadísticas"
                        )
                    },
                    label = {

                        Text(
                            text = "Estadísticas",
                            fontSize = 11.sp
                        )
                    },
                    colors =
                        managerNavColors()
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onProfileTab,
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.Person,
                            contentDescription =
                                "Perfil"
                        )
                    },
                    label = {

                        Text(
                            text = "Perfil",
                            fontSize = 11.sp
                        )
                    },
                    colors =
                        managerNavColors()
                )
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment =
                Alignment.TopCenter
        ) {

            when {

                uiState.cargando -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.semantics { contentDescription = "Cargando platos del local" },
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                "Cargando menú del Tasty...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }

                uiState.error != null -> {

                    Card(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(20.dp),
                        shape =
                            RoundedCornerShape(18.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surface
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text =
                                    "No se pudo cargar el menú",
                                fontWeight =
                                    FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 17.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    uiState.error
                                        ?: "Inténtalo nuevamente.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                textAlign =
                                    TextAlign.Center
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Button(
                                onClick = {
                                    viewModel.refrescarMenu()
                                },
                                colors =
                                    ButtonDefaults
                                        .buttonColors(
                                            containerColor =
                                                MaterialTheme.colorScheme.primary
                                        )
                            ) {

                                Text(
                                    text = "Reintentar",
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize(),

                        contentPadding =
                            PaddingValues(
                                start = 16.dp,
                                top = 8.dp,
                                end = 16.dp,
                                bottom = 24.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                12.dp
                            )
                    ) {

                        item {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Store,
                                    contentDescription =
                                        null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier =
                                        Modifier.size(
                                            16.dp
                                        )
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            6.dp
                                        )
                                )

                                Text(
                                    text =
                                        uiState.tasty
                                            ?.let {
                                                "${it.nombre.uppercase()} · ${it.ubicacion.uppercase()}"
                                            }
                                            ?: "TASTY ASIGNADO",
                                    fontSize = 11.sp,
                                    fontWeight =
                                        FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing =
                                        0.5.sp
                                )
                            }
                        }

                        item {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Menú del día",
                                    fontSize = 24.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier =
                                        Modifier.weight(1f)
                                )

                                Button(
                                    onClick = onAddDish,
                                    shape =
                                        RoundedCornerShape(
                                            24.dp
                                        ),
                                    colors =
                                        ButtonDefaults
                                            .buttonColors(
                                                containerColor =
                                                    MaterialTheme.colorScheme.primary
                                            ),
                                    contentPadding =
                                        PaddingValues(
                                            horizontal =
                                                14.dp,
                                            vertical =
                                                8.dp
                                        )
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Add,
                                        contentDescription =
                                            null,
                                        modifier =
                                            Modifier.size(
                                                18.dp
                                            )
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(
                                                4.dp
                                            )
                                    )

                                    Text(
                                        text =
                                            "Agregar plato",
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        item {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        10.dp
                                    )
                            ) {

                                StatChip(
                                    label =
                                        "Total platos",
                                    value =
                                        total.toString(),
                                    valueColor =
                                        MaterialTheme.colorScheme.onSurface
                                )

                                StatChip(
                                    label =
                                        "Disponibles",
                                    value =
                                        disponibles.toString(),
                                    valueColor =
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                )

                                StatChip(
                                    label =
                                        "Agotados",
                                    value =
                                        agotados.toString(),
                                    valueColor =
                                        MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        item {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer
                                    )
                                    .padding(12.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "⚡",
                                    fontSize = 14.sp
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            8.dp
                                        )
                                )

                                Text(
                                    text =
                                        "Los cambios en disponibilidad se reflejan de inmediato en la app estudiantil ULEAM.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        if (
                            uiState.dishes.isEmpty()
                        ) {

                            item {

                                Card(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    shape =
                                        RoundedCornerShape(
                                            16.dp
                                        ),
                                    colors =
                                        CardDefaults
                                            .cardColors(
                                                containerColor =
                                                    MaterialTheme.colorScheme.surface
                                            )
                                ) {

                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    24.dp
                                                ),
                                        horizontalAlignment =
                                            Alignment.CenterHorizontally
                                    ) {

                                        Text(
                                            text = "🍽",
                                            fontSize = 34.sp
                                        )

                                        Spacer(
                                            modifier =
                                                Modifier.height(
                                                    8.dp
                                                )
                                        )

                                        Text(
                                            text =
                                                "Todavía no hay platos",
                                            fontWeight =
                                                FontWeight.Bold,
                                            color =
                                                MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(
                                            modifier =
                                                Modifier.height(
                                                    4.dp
                                                )
                                        )

                                        Text(
                                            text =
                                                "Agrega el primer plato para comenzar a crear el menú de este Tasty.",
                                            color =
                                                MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize =
                                                13.sp,
                                            textAlign =
                                                TextAlign.Center
                                        )
                                    }
                                }
                            }

                        } else {

                            items(
                                items =
                                    uiState.dishes,
                                key = {
                                    it.id
                                }
                            ) { dish ->

                                ManagerDishCard(
                                    dish = dish,

                                    onEdit = {
                                        onEditDish(
                                            dish.id
                                                .toString()
                                        )
                                    },

                                    onToggleAvailability = {
                                        viewModel
                                            .cambiarDisponibilidad(
                                                dishId =
                                                    dish.id,
                                                disponibleActual =
                                                    dish.disponible
                                            )
                                    },

                                    onDelete = {
                                        viewModel
                                            .eliminarPlato(
                                                dish.id
                                            )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.StatChip(
    label: String,
    value: String,
    valueColor: Color
) {

    Card(
        modifier =
            Modifier.weight(1f),
        shape =
            RoundedCornerShape(12.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ),
        border =
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = 0.12f
                )
            )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                )
        ) {

            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight =
                    FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManagerDishCard(
    dish: Dish,
    onEdit: () -> Unit,
    onToggleAvailability: () -> Unit,
    onDelete: () -> Unit
) {

    val photo = dishPainter(dish.photoUri, imagenDePlato(dish.nombre))

    Card(
        modifier =
            Modifier.fillMaxWidth(),
        shape =
            RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ),
        elevation =
            CardDefaults.cardElevation(
                2.dp
            )
    ) {

        Column(
            modifier =
                Modifier.padding(14.dp)
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(
                            RoundedCornerShape(
                                12.dp
                            )
                        )
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = 0.15f
                            )
                        )
                ) {

                    if (photo != null) {

                        Image(
                            painter = photo,
                            contentDescription =
                                dish.nombre,
                            contentScale =
                                ContentScale.Crop,
                            modifier =
                                Modifier.fillMaxSize()
                        )

                    } else {

                        Text(
                            text = "🍽",
                            fontSize = 28.sp,
                            modifier =
                                Modifier.align(
                                    Alignment.Center
                                )
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.width(12.dp)
                )

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Text(
                            text =
                                dish.nombre,
                            fontWeight =
                                FontWeight.Bold,
                            fontSize = 16.sp,
                            color =
                                if (
                                    dish.disponible
                                ) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
                            maxLines = 2,
                            overflow =
                                TextOverflow.Ellipsis
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(
                            text =
                                "$%.2f".format(
                                    dish.precio
                                ),
                            fontWeight =
                                FontWeight.Bold,
                            color =
                                if (
                                    dish.disponible
                                ) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            fontSize = 16.sp
                        )
                    }

                    Text(
                        text =
                            dish.descripcion,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow =
                            TextOverflow.Ellipsis
                    )

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    if (dish.disponible) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier =
                                    Modifier
                                        .size(7.dp)
                                        .clip(
                                            CircleShape
                                        )
                                        .background(
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        6.dp
                                    )
                            )

                            Text(
                                text = "Disponible",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }

                    } else {

                        Text(
                            text = "Agotado",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight =
                                FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    ),
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                OutlinedButton(
                    onClick = onEdit,
                    shape =
                        RoundedCornerShape(
                            20.dp
                        ),
                    border =
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = 0.3f
                            )
                        ),
                    contentPadding =
                        PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Edit,
                        contentDescription =
                            null,
                        modifier =
                            Modifier.size(
                                16.dp
                            ),
                        tint = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                4.dp
                            )
                    )

                    Text(
                        text = "Editar",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick =
                        onToggleAvailability,
                    shape =
                        RoundedCornerShape(
                            20.dp
                        ),
                    border =
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.35f
                            )
                        ),
                    colors =
                        ButtonDefaults
                            .outlinedButtonColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha =
                                            0.08f
                                    )
                            ),
                    contentPadding =
                        PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {

                    Icon(
                        imageVector =
                            if (
                                dish.disponible
                            ) {
                                Icons.Default.Block
                            } else {
                                Icons.Default.Check
                            },
                        contentDescription =
                            null,
                        modifier =
                            Modifier.size(
                                16.dp
                            ),
                        tint =
                            if (
                                dish.disponible
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                4.dp
                            )
                    )

                    Text(
                        text =
                            if (
                                dish.disponible
                            ) {
                                "Marcar agotado"
                            } else {
                                "Marcar disponible"
                            },
                        fontSize = 12.sp,
                        color =
                            if (
                                dish.disponible
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                    )
                }

                OutlinedButton(
                    onClick = onDelete,
                    shape =
                        RoundedCornerShape(
                            20.dp
                        ),
                    border =
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.35f
                            )
                        ),
                    contentPadding =
                        PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,
                        contentDescription =
                            null,
                        modifier =
                            Modifier.size(
                                16.dp
                            ),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                4.dp
                            )
                    )

                    Text(
                        text = "Eliminar",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun managerNavColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor =
            MaterialTheme.colorScheme.primary,
        selectedTextColor =
            MaterialTheme.colorScheme.primary,
        indicatorColor =
            MaterialTheme.colorScheme.primary.copy(
                alpha = 0.12f
            ),
        unselectedIconColor =
            MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor =
            MaterialTheme.colorScheme.onSurfaceVariant
    )