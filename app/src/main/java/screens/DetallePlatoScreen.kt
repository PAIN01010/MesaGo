@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class
)

package com.example.mesago.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.ui.viewmodel.DetallePlatoViewModel


@Composable
fun DetallePlatoScreen(
    platoId: Int,
    tastyId: Int,
    onVolver: () -> Unit = {},
    viewModel: DetallePlatoViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(
        platoId,
        tastyId
    ) {
        viewModel.cargarDetalle(
            platoId = platoId,
            tastyId = tastyId
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,

        topBar = {
            CenterAlignedTopAppBar(
                colors =
                    TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),

                title = {
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MESAGO · CAMPUS",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )

                        Text(
                            text = "Detalle del plato",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },

                navigationIcon = {
                    IconButton(
                        onClick = onVolver
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al menú"
                        )
                    }
                },

                actions = {
                    IconButton(
                        onClick = {
                            viewModel.onFavoritoChange()
                        }
                    ) {
                        Icon(
                            imageVector =
                                if (uiState.favorito) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.FavoriteBorder
                                },
                            contentDescription =
                                if (uiState.favorito) {
                                    "Quitar de favoritos"
                                } else {
                                    "Agregar a favoritos"
                                },
                            tint =
                                if (uiState.favorito) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                        )
                    }
                }
            )
        },

        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    )
            ) {
                Button(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.inverseOnSurface
                        )
                ) {
                    Text(
                        text = "↩  Volver al menú",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->

        when {

            uiState.cargando -> {
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.semantics { contentDescription = "Cargando plato" },
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                "Cargando información del plato...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(18.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                    ) {
                        Column(
                            modifier =
                                Modifier.padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector =
                                    Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier =
                                    Modifier.size(36.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "No se pudo mostrar el plato",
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
                                    uiState.error
                                        ?: "No encontramos la información solicitada.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Button(
                                onClick = onVolver,
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                            ) {
                                Text(
                                    text = "Volver al menú",
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            uiState.dish != null -> {

                val dish = uiState.dish!!
                val tasty = uiState.tasty

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(
                            horizontal = 16.dp
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(
                                RoundedCornerShape(20.dp)
                            )
                            .background(
                                MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.12f
                                )
                            )
                    ) {

                        val photo = dishPainter(dish.photoUri, imagenDetalleDePlato(dish.nombre))

                        if (photo != null) {

                            Image(
                                painter = photo,
                                contentDescription =
                                    dish.nombre,
                                contentScale =
                                    ContentScale.Crop,
                                colorFilter =
                                    if (!dish.disponible) {
                                        ColorFilter.colorMatrix(
                                            ColorMatrix().apply {
                                                setToSaturation(0f)
                                            }
                                        )
                                    } else {
                                        null
                                    },
                                modifier =
                                    Modifier.fillMaxSize()
                            )

                        } else {

                            Text(
                                text = "🍽",
                                fontSize = 72.sp,
                                modifier =
                                    Modifier.align(
                                        Alignment.Center
                                    )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(
                                    Alignment.TopStart
                                )
                                .padding(10.dp)
                                .clip(
                                    RoundedCornerShape(50)
                                )
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 5.dp
                                ),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(6.dp)
                            )

                            Text(
                                text =
                                    if (tasty != null) {
                                        "${tasty.nombre} · ${tasty.ubicacion}"
                                    } else {
                                        "Tasty ULEAM"
                                    },
                                fontSize = 11.sp,
                                fontWeight =
                                    FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Menú del día",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.Medium,
                            modifier = Modifier
                                .align(
                                    Alignment.BottomStart
                                )
                                .padding(10.dp)
                                .clip(
                                    RoundedCornerShape(6.dp)
                                )
                                .background(
                                    Color.Black.copy(
                                        alpha = 0.6f
                                    )
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 3.dp
                                )
                        )
                    }

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(18.dp),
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

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = dish.nombre,
                                    fontSize = 24.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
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
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text = dish.descripcion,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            val context = LocalContext.current

                            OutlinedButton(
                                onClick = {
                                    val texto =
                                        "${dish.nombre} - " +
                                                "$%.2f".format(dish.precio) +
                                                "\n${dish.descripcion}\n" +
                                                "Mira el menú en MesaGo · Tasty Food ULEAM"

                                    val intent =
                                        Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                texto
                                            )
                                        }

                                    context.startActivity(
                                        Intent.createChooser(
                                            intent,
                                            "Compartir plato"
                                        )
                                    )
                                },
                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Text(
                                    text = "Compartir plato"
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            HorizontalDivider(
                                color =
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        if (dish.disponible) {
                                            Icons.Default.CheckCircle
                                        } else {
                                            Icons.Default.Warning
                                        },
                                    contentDescription = null,
                                    tint =
                                        if (dish.disponible) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                    modifier =
                                        Modifier.size(26.dp)
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Column(
                                    modifier =
                                        Modifier.weight(1f)
                                ) {

                                    Text(
                                        text =
                                            if (dish.disponible) {
                                                "Disponible hoy"
                                            } else {
                                                "No disponible hoy"
                                            },
                                        fontWeight =
                                            FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color =
                                            if (dish.disponible) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                    )

                                    Text(
                                        text =
                                            if (dish.disponible) {
                                                "Disponible durante el horario de atención o hasta agotar stock"
                                            } else {
                                                "Stock agotado por hoy"
                                            },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }

                                if (dish.disponible) {

                                    Text(
                                        text = "En barra",
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight =
                                            FontWeight.Medium,
                                        modifier =
                                            Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        6.dp
                                                    )
                                                )
                                                .background(
                                                    MaterialTheme.colorScheme.tertiaryContainer
                                                )
                                                .padding(
                                                    horizontal = 8.dp,
                                                    vertical = 3.dp
                                                )
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            FlowRow(
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        8.dp
                                    ),
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        8.dp
                                    )
                            ) {

                                listOf(
                                    "✓ Preparación del día",
                                    "Información del menú",
                                    "Consulta de disponibilidad"
                                ).forEach {
                                    Etiqueta(
                                        texto = it
                                    )
                                }
                            }
                        }
                    }

                    if (tasty != null) {

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),
                            shape =
                                RoundedCornerShape(
                                    18.dp
                                ),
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
                                    Modifier.padding(14.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier =
                                        Modifier.weight(1f)
                                ) {

                                    Text(
                                        text =
                                            tasty.nombre.uppercase(),
                                        fontWeight =
                                            FontWeight.Bold,
                                        fontSize = 13.sp
                                    )

                                    Text(
                                        text =
                                            tasty.ubicacion,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(2.dp)
                                    )

                                    Text(
                                        text =
                                            tasty.horario,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }

                                Text(
                                    text = "ULEAM",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    modifier =
                                        Modifier
                                            .clip(
                                                RoundedCornerShape(
                                                    6.dp
                                                )
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(
                                                    alpha = 0.1f
                                                )
                                            )
                                            .padding(
                                                horizontal = 8.dp,
                                                vertical = 3.dp
                                            )
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )
                }
            }

            else -> {

                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            "No se encontró el plato solicitado",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun Etiqueta(
    texto: String
) {

    Text(
        text = texto,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .clip(
                RoundedCornerShape(8.dp)
            )
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
    )
}