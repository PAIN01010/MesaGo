@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mesago.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.mesago.R
import com.example.mesago.data.model.Tasty
import com.example.mesago.ui.state.HomeEvent
import com.example.mesago.ui.viewmodel.HomeViewModel


@Composable
fun HomeScreen(
    onNotificationsClick: () -> Unit,
    onTasty: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val onTastyActual by rememberUpdatedState(onTasty)

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is HomeEvent.IrAlMenu -> onTastyActual(evento.tastyId)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,

        topBar = {

            TopAppBar(

                navigationIcon = {

                    IconButton(
                        onClick = onSettingsClick
                    ) {

                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir configuración",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                title = {

                    Column {

                        Text(
                            text = "MesaGo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "ULEAM · Inicio",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            viewModel.refrescarTastys()
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar puntos Tasty",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick
                    ) {

                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.padding(
                            end = 4.dp
                        )
                    ) {

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.12f
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Perfil del usuario",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Image(
                        painter = painterResource(R.drawable.tasty_canchas),
                        contentDescription = "Fachada del Tasty Food frente a las canchas múltiples",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(154.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "¿Qué comemos hoy en la U?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Elige un Tasty del campus para ver su menú, precios y horario.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "En la foto · Tasty Food frente a las canchas múltiples",
                            modifier = Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {

                OutlinedTextField(
                    value = uiState.busqueda,

                    onValueChange = {
                        viewModel.onBusquedaChange(it)
                    },

                    placeholder = {

                        Text(
                            text = "Buscar Tasty por facultad o edificio...",
                            fontSize = 14.sp
                        )
                    },

                    leadingIcon = {

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar Tasty",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(28.dp),

                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor =
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = 0.5f
                                )
                        ),

                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.cargando) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.semantics { contentDescription = "Cargando restaurantes" },
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = "Actualizando puntos Tasty...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            if (uiState.error != null) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.08f
                                    )
                            )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = "No se pudieron cargar los puntos Tasty",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    uiState.error
                                        ?: "Inténtalo nuevamente.",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Button(
                                onClick = {
                                    viewModel.refrescarTastys()
                                },
                                colors =
                                    ButtonDefaults.buttonColors(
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
            }

            item {

                Column {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Tasty Food disponibles",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "● ${uiState.tastysActivos} activos",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(50)
                                )
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 4.dp
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Consulta el menú del día disponible en cada cafetería universitaria.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }

            if (
                uiState.tastys.isEmpty() &&
                !uiState.cargando &&
                uiState.error == null
            ) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = 0.08f
                                    )
                            )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "No encontramos puntos Tasty",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    if (uiState.busqueda.isBlank()) {
                                        "No hay puntos Tasty disponibles en este momento."
                                    } else {
                                        "Prueba buscando por otro nombre, facultad o edificio."
                                    },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

            } else {

                items(
                    items = uiState.tastys,
                    key = { it.id }
                ) { tasty ->

                    TastyCard(
                        tasty = tasty,
                        onVerMenu = {
                            viewModel.onTastySeleccionado(tasty.id)
                        }
                    )
                }
            }

            item {
                AvisoHorario()
            }
        }
    }
}

@Composable
private fun TastyCard(
    tasty: Tasty,
    onVerMenu: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
        elevation =
            CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            TastyIllustration(tasty.id)

            Row {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = tasty.nombre,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text =
                                if (tasty.abierto) {
                                    "Abierto"
                                } else {
                                    "Cerrado"
                                },
                            color =
                                if (tasty.abierto) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(50)
                                )
                                .background(
                                    if (tasty.abierto) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(
                                            alpha = 0.12f
                                        )
                                    }
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 3.dp
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Row(
                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.LocationOn,
                            contentDescription =
                                "Ubicación",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier =
                                Modifier.size(15.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(4.dp)
                        )

                        Text(
                            text = tasty.ubicacion,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow =
                                TextOverflow.Ellipsis
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "🕒 ${tasty.horario}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text =
                        "🍴 ${tasty.descripcion}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Button(
                    onClick = onVerMenu,
                    shape =
                        RoundedCornerShape(24.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.primary
                        )
                ) {

                    Text(
                        text = "Ver menú",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight =
                            FontWeight.SemiBold
                    )

                    Icon(
                        imageVector =
                            Icons.AutoMirrored
                                .Filled
                                .KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun AvisoHorario() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = 0.1f
                    )
            )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Información",
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column {

                Text(
                    text = "Horario de servicio ULEAM",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                )

                Text(
                    text =
                        "Los menús se actualizan a diario a las 07:00. Acércate directamente a tu punto asignado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}