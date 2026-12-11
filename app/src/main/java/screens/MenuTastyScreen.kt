@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mesago.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.data.model.Dish
import com.example.mesago.ui.viewmodel.MenuTastyViewModel


@Composable
fun MenuTastyScreen(
    tastyId: Int,
    onPlato: (Int) -> Unit = {},
    onVolver: () -> Unit = {},
    viewModel: MenuTastyViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(tastyId) {
        viewModel.cargarMenu(tastyId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,

        topBar = {

            CenterAlignedTopAppBar(
                colors =
                    TopAppBarDefaults
                        .centerAlignedTopAppBarColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceContainerLow
                        ),

                title = {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text =
                                uiState.tasty?.nombre
                                    ?: "Menú",
                            fontWeight =
                                FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow =
                                TextOverflow.Ellipsis
                        )

                        uiState.tasty?.let { tasty ->

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.LocationOn,
                                    contentDescription =
                                        "Ubicación",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier =
                                        Modifier.size(12.dp)
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(3.dp)
                                )

                                Text(
                                    text =
                                        tasty.ubicacion,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow =
                                        TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },

                navigationIcon = {

                    IconButton(
                        onClick = onVolver
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored
                                    .Filled
                                    .ArrowBack,
                            contentDescription =
                                "Volver"
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            viewModel.refrescarMenu(
                                tastyId
                            )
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
                        onClick = {
                            viewModel
                                .onFavoritoChange()
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (
                                    uiState.favorito
                                ) {
                                    Icons.Default
                                        .Favorite
                                } else {
                                    Icons.Default
                                        .FavoriteBorder
                                },
                            contentDescription =
                                if (
                                    uiState.favorito
                                ) {
                                    "Quitar de favoritos"
                                } else {
                                    "Agregar a favoritos"
                                },
                            tint =
                                if (
                                    uiState.favorito
                                ) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Pestanas(
                seleccion =
                    uiState.tabSeleccionado,
                onSelect = {
                    viewModel
                        .onTabSeleccionado(it)
                }
            )

            if (uiState.tabSeleccionado == 0) {

                MenuDelDia(
                    uiState = uiState,
                    onPlato = onPlato,
                    onReintentar = {
                        viewModel
                            .refrescarMenu(tastyId)
                    }
                )

            } else {

                InformacionTasty(
                    tastyId = tastyId,
                    ubicacion =
                        uiState.tasty
                            ?.ubicacion
                            ?: "-",
                    horario =
                        uiState.tasty
                            ?.horario
                            ?: "-",
                    abierto =
                        uiState.tasty
                            ?.abierto
                            ?: false
                )
            }
        }
    }
}

@Composable
private fun MenuDelDia(
    uiState:
    com.example.mesago.ui.state.MenuTastyUiState,
    onPlato: (Int) -> Unit,
    onReintentar: () -> Unit
) {

    if (uiState.cargando) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            CircularProgressIndicator(
                modifier = Modifier.semantics { contentDescription = "Cargando menú" },
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(
                text =
                    "Cargando menú del día...",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        return
    }

    if (uiState.error != null) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape =
                RoundedCornerShape(16.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.08f
                        )
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(16.dp)
            ) {

                Text(
                    text =
                        "No se pudo cargar el menú",
                    fontWeight =
                        FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        uiState.error
                            ?: "Inténtalo nuevamente.",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Button(
                    onClick = onReintentar,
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

        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 4.dp
            ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    Color(0xFF26A69A)
                )
        )

        Spacer(
            modifier =
                Modifier.width(6.dp)
        )

        Text(
            text = "Menú disponible hoy",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.weight(1f)
        )

        Text(
            text = "Datos locales",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (uiState.dishes.isEmpty()) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape =
                RoundedCornerShape(16.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = "🍽",
                    fontSize = 32.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text =
                        "No hay platos disponibles",
                    fontWeight =
                        FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Este punto Tasty todavía no tiene un menú disponible para hoy.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign =
                        TextAlign.Center
                )
            }
        }

    } else {

        ListaPlatosFiltrable(
            dishes = uiState.dishes,
            onPlato = onPlato
        )
    }
}

@Composable
private fun InformacionTasty(
    tastyId: Int,
    ubicacion: String,
    horario: String,
    abierto: Boolean
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        TastyIllustration(tastyId)

        Text(
            text = "Ubicación",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(
            modifier =
                Modifier.height(2.dp)
        )

        Text(
            text = ubicacion,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(
            text = "Horario",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(
            modifier =
                Modifier.height(2.dp)
        )

        Text(
            text = horario,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(
            text = "Estado",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(
            modifier =
                Modifier.height(2.dp)
        )

        Text(
            text =
                if (abierto) {
                    "Abierto"
                } else {
                    "Cerrado"
                },
            color =
                if (abierto) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
            fontWeight =
                FontWeight.SemiBold
        )
    }
}

@Composable
private fun Pestanas(
    seleccion: Int,
    onSelect: (Int) -> Unit
) {

    val titulos =
        listOf(
            "Menú del día",
            "Información"
        )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .padding(3.dp)
    ) {

        titulos.forEachIndexed {
                indice,
                titulo ->

            val activa =
                indice == seleccion

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(
                        RoundedCornerShape(
                            10.dp
                        )
                    )
                    .background(
                        if (activa) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            Color.Transparent
                        }
                    )
                    .then(
                        if (activa) {
                            Modifier.border(
                                BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha =
                                            0.35f
                                    )
                                ),
                                RoundedCornerShape(
                                    10.dp
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable {
                        onSelect(indice)
                    }
                    .padding(
                        vertical = 9.dp
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = titulo,
                    fontSize = 13.sp,
                    fontWeight =
                        if (activa) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                    color =
                        if (activa) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                )
            }
        }
    }
}

@Composable
private fun PlatoItem(
    dish: Dish,
    onClick: () -> Unit
) {

    val disponible =
        dish.disponible

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        shape =
            RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ),
        elevation =
            CardDefaults.cardElevation(
                1.dp
            )
    ) {

        Row(
            modifier =
                Modifier.padding(12.dp)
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
                        if (disponible) {
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.12f
                            )
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                val photo = dishPainter(dish.photoUri, imagenDePlato(dish.nombre))

                if (photo != null) {
                    Image(
                        painter = photo,
                        contentDescription = dish.nombre,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (!disponible) {
                            ColorFilter.colorMatrix(
                                ColorMatrix().apply {
                                    setToSaturation(0f)
                                }
                            )
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "🍽",
                        fontSize = 28.sp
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
                        text = dish.nombre,
                        fontWeight =
                            FontWeight.Bold,
                        fontSize = 15.sp,
                        color =
                            if (disponible) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = 1,
                        overflow =
                            TextOverflow.Ellipsis,
                        modifier =
                            Modifier.weight(1f)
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
                        fontSize = 15.sp,
                        color =
                            if (disponible) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = 0.6f
                                )
                            }
                    )
                }

                Text(
                    text =
                        dish.descripcion,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow =
                        TextOverflow.Ellipsis,
                    modifier =
                        Modifier.padding(
                            top = 2.dp
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    if (disponible) {

                        Etiqueta(
                            texto =
                                "Disponible",
                            fondo =
                                MaterialTheme.colorScheme.tertiaryContainer,
                            colorTexto =
                                MaterialTheme.colorScheme.onTertiaryContainer
                        )

                    } else {

                        Etiqueta(
                            texto =
                                "Agotado",
                            fondo =
                                MaterialTheme.colorScheme.inverseSurface,
                            colorTexto =
                                MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.weight(1f)
                    )

                    Text(
                        text =
                            if (disponible) {
                                "Ver detalle"
                            } else {
                                "Detalles"
                            },
                        color =
                            if (disponible) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        fontSize = 12.sp,
                        fontWeight =
                            FontWeight.Medium
                    )

                    Icon(
                        imageVector =
                            Icons.AutoMirrored
                                .Filled
                                .KeyboardArrowRight,
                        contentDescription =
                            null,
                        tint =
                            if (disponible) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        modifier =
                            Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Etiqueta(
    texto: String,
    fondo: Color,
    colorTexto: Color
) {

    Box(
        modifier = Modifier
            .clip(
                RoundedCornerShape(6.dp)
            )
            .background(fondo)
            .padding(
                horizontal = 8.dp,
                vertical = 3.dp
            )
    ) {

        Text(
            text = texto,
            color = colorTexto,
            fontSize = 11.sp,
            fontWeight =
                FontWeight.Medium
        )
    }
}

@Composable
private fun ListaPlatosFiltrable(
    dishes: List<Dish>,
    onPlato: (Int) -> Unit
) {

    var soloDisponibles by remember { mutableStateOf(false) }

    val platosVisibles =
        if (soloDisponibles) dishes.filter { it.disponible } else dishes

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = soloDisponibles,
                    onClick = { soloDisponibles = !soloDisponibles },
                    label = { Text("Solo disponibles") }
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${platosVisibles.size} de ${dishes.size} platos",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        itemsIndexed(platosVisibles) { _, dish ->
            PlatoItem(
                dish = dish,
                onClick = { onPlato(dish.id) }
            )
        }

        item {
            Text(
                text = "Consulta de platos · Campus Universitario ULEAM",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}