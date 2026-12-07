@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mesago.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.ui.viewmodel.DishFormEvent
import com.example.mesago.ui.viewmodel.DishFormViewModel


@Composable
fun DishFormScreen(
    dishId: String? = null,
    onBack: () -> Unit = {},
    onCancel: () -> Unit = onBack,
    viewModel: DishFormViewModel = hiltViewModel()
) {

    val uiState by
    viewModel.uiState.collectAsStateWithLifecycle()

    val resolver = LocalContext.current.contentResolver
    val photo = rememberDishPhoto(uiState.photoUri)
    val selectPhoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                viewModel.onPhotoSelected(uri.toString())
            } catch (_: SecurityException) {
                viewModel.onPhotoError()
            }
        }
    }

    val dishIdInt =
        dishId?.toIntOrNull()

    LaunchedEffect(dishIdInt) {

        viewModel.inicializar(
            dishId = dishIdInt
        )
    }

    LaunchedEffect(Unit) {

        viewModel.events.collect { event ->

            when (event) {

                DishFormEvent.Guardado -> {
                    onBack()
                }
            }
        }
    }

    val fieldColors =
        OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor =
                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = 0.5f
                )
        )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,

        topBar = {

            TopAppBar(

                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored
                                    .Filled.ArrowBack,
                            contentDescription =
                                "Volver",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                title = {

                    Column {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text =
                                    if (
                                        uiState.editando
                                    ) {
                                        "Editar plato"
                                    } else {
                                        "Agregar plato"
                                    },
                                fontWeight =
                                    FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!uiState.editando) {

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            8.dp
                                        )
                                )

                                Text(
                                    text = "Nuevo",
                                    fontSize = 10.sp,
                                    fontWeight =
                                        FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier =
                                        Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                RoundedCornerShape(
                                                    50
                                                )
                                            )
                                            .padding(
                                                horizontal =
                                                    8.dp,
                                                vertical =
                                                    2.dp
                                            )
                                )
                            }
                        }

                        Text(
                            text =
                                "Menú del Tasty asignado",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },

                actions = {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .padding(
                                    end = 12.dp
                                )
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.1f
                                    ),
                                    RoundedCornerShape(
                                        50
                                    )
                                )
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 4.dp
                                )
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Shield,
                            contentDescription =
                                null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier =
                                Modifier.size(
                                    14.dp
                                )
                        )

                        Spacer(
                            modifier =
                                Modifier.width(
                                    4.dp
                                )
                        )

                        Text(
                            text = "Encargado",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                },

                colors =
                    TopAppBarDefaults
                        .topAppBarColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceContainerLow
                        )
            )
        }
    ) { padding ->

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            contentAlignment =
                Alignment.TopCenter
        ) {

            when {

                uiState.cargando -> {

                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    10.dp
                                )
                        )

                        Text(
                            text =
                                "Cargando información del plato...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }

                else -> {

                    Column(
                        modifier =
                            Modifier
                                .widthIn(
                                    max = 640.dp
                                )
                                .fillMaxWidth()
                                .verticalScroll(
                                    rememberScrollState()
                                )
                                .padding(
                                    horizontal =
                                        16.dp,
                                    vertical =
                                        8.dp
                                ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                14.dp
                            )
                    ) {

                        FormSection(
                            title =
                                "FOTOGRAFÍA DEL PLATO"
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Box(
                                    modifier =
                                        Modifier
                                            .size(
                                                88.dp
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                    alpha =
                                                        0.12f
                                                ),
                                                RoundedCornerShape(
                                                    12.dp
                                                )
                                            ),
                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    if (photo != null) {
                                        Image(
                                            bitmap = photo,
                                            contentDescription = "Foto seleccionada",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else
                                    Icon(
                                        imageVector =
                                            Icons.Default
                                                .BrokenImage,
                                        contentDescription =
                                            null,
                                        tint =
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier =
                                            Modifier.size(
                                                32.dp
                                            )
                                    )

                                    Icon(
                                        imageVector =
                                            Icons.Default
                                                .AddAPhoto,
                                        contentDescription =
                                            null,
                                        tint =
                                            MaterialTheme.colorScheme.primary,
                                        modifier =
                                            Modifier
                                                .align(
                                                    Alignment.BottomEnd
                                                )
                                                .padding(
                                                    6.dp
                                                )
                                                .size(
                                                    18.dp
                                                )
                                    )
                                }

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            14.dp
                                        )
                                )

                                Column(
                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    OutlinedButton(
                                        onClick = { selectPhoto.launch(arrayOf("image/jpeg", "image/png", "image/webp")) },
                                        shape =
                                            RoundedCornerShape(
                                                24.dp
                                            ),
                                        border =
                                            BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary
                                            ),
                                        modifier =
                                            Modifier.fillMaxWidth()
                                    ) {

                                        Text(
                                            text =
                                                if (uiState.photoUri == null) "Seleccionar imagen" else "Cambiar imagen",
                                            color =
                                                MaterialTheme.colorScheme.primary,
                                            fontSize =
                                                13.sp
                                        )
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                6.dp
                                            )
                                    )

                                    Text(
                                        text =
                                            "Selecciona una foto JPG, PNG o WebP del dispositivo.",
                                        fontSize =
                                            11.sp,
                                        color =
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight =
                                            14.sp
                                    )
                                }
                            }
                        }

                        FormSection(
                            title = null
                        ) {

                            FieldLabel(
                                text =
                                    "Nombre del plato *",
                                trailing =
                                    "Requerido"
                            )

                            OutlinedTextField(
                                value =
                                    uiState.nombre,
                                onValueChange =
                                    viewModel::onNombreChange,

                                placeholder = {

                                    Text(
                                        text =
                                            "Ej. Pollo al horno con menestra",
                                        fontSize =
                                            14.sp
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        imageVector =
                                            Icons.Default
                                                .DinnerDining,
                                        contentDescription =
                                            null,
                                        tint =
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },

                                singleLine = true,

                                isError =
                                    uiState.errorNombre !=
                                            null,

                                supportingText = {

                                    uiState.errorNombre
                                        ?.let { error ->

                                            Text(
                                                text =
                                                    error,
                                                color =
                                                    MaterialTheme.colorScheme.primary
                                            )
                                        }
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape =
                                    RoundedCornerShape(
                                        12.dp
                                    ),

                                colors =
                                    fieldColors
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(
                                        12.dp
                                    )
                            )

                            FieldLabel(
                                text =
                                    "Descripción y acompañamientos *",
                                trailing =
                                    "Requerido"
                            )

                            OutlinedTextField(
                                value =
                                    uiState.descripcion,

                                onValueChange =
                                    viewModel::onDescripcionChange,

                                placeholder = {

                                    Text(
                                        text =
                                            "Ingredientes, porciones y acompañamientos incluidos.",
                                        fontSize =
                                            14.sp
                                    )
                                },

                                minLines = 3,

                                isError =
                                    uiState.errorDescripcion !=
                                            null,

                                supportingText = {

                                    uiState.errorDescripcion
                                        ?.let { error ->

                                            Text(
                                                text =
                                                    error,
                                                color =
                                                    MaterialTheme.colorScheme.primary
                                            )
                                        }
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape =
                                    RoundedCornerShape(
                                        12.dp
                                    ),

                                colors =
                                    fieldColors
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(
                                        12.dp
                                    )
                            )

                            FieldLabel(
                                text =
                                    "Precio oficial (USD) *",
                                trailing =
                                    "Tarifa estudiante ULEAM"
                            )

                            OutlinedTextField(
                                value =
                                    uiState.precio,

                                onValueChange =
                                    viewModel::onPrecioChange,

                                leadingIcon = {

                                    Icon(
                                        imageVector =
                                            Icons.Default
                                                .AttachMoney,
                                        contentDescription =
                                            null,
                                        tint =
                                            MaterialTheme.colorScheme.primary
                                    )
                                },

                                trailingIcon = {

                                    Text(
                                        text = "USD",
                                        color =
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier =
                                            Modifier.padding(
                                                end = 12.dp
                                            )
                                    )
                                },

                                singleLine = true,

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Decimal
                                    ),

                                isError =
                                    uiState.errorPrecio !=
                                            null,

                                supportingText = {

                                    uiState.errorPrecio
                                        ?.let { error ->

                                            Text(
                                                text =
                                                    error,
                                                color =
                                                    MaterialTheme.colorScheme.primary
                                            )
                                        }
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape =
                                    RoundedCornerShape(
                                        12.dp
                                    ),

                                colors =
                                    fieldColors
                            )
                        }

                        FormSection(
                            title =
                                "DISPONIBILIDAD EN VITRINA"
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.Top
                            ) {

                                Checkbox(
                                    checked =
                                        !uiState.disponible,

                                    onCheckedChange = {
                                            agotado ->

                                        viewModel
                                            .onDisponibleChange(
                                                !agotado
                                            )
                                    },

                                    colors =
                                        CheckboxDefaults
                                            .colors(
                                                checkedColor =
                                                    MaterialTheme.colorScheme.primary
                                            )
                                )

                                Column(
                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    Row(
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default
                                                    .Warning,
                                            contentDescription =
                                                null,
                                            tint =
                                                MaterialTheme.colorScheme.primary,
                                            modifier =
                                                Modifier.size(
                                                    18.dp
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
                                                "Marcar como agotado",
                                            fontWeight =
                                                FontWeight.Medium,
                                            color =
                                                MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Text(
                                        text =
                                            "Los estudiantes verán el indicador «Agotado» mientras este plato no esté disponible.",
                                        fontSize =
                                            12.sp,
                                        color =
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        uiState.errorGeneral
                            ?.let { error ->

                                Card(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    shape =
                                        RoundedCornerShape(
                                            12.dp
                                        ),
                                    colors =
                                        CardDefaults.cardColors(
                                            containerColor =
                                                MaterialTheme.colorScheme.primary.copy(
                                                    alpha =
                                                        0.08f
                                                )
                                        )
                                ) {

                                    Text(
                                        text = error,
                                        color =
                                            MaterialTheme.colorScheme.primary,
                                        fontSize =
                                            13.sp,
                                        modifier =
                                            Modifier.padding(
                                                12.dp
                                            ),
                                        textAlign =
                                            TextAlign.Center
                                    )
                                }
                            }

                        Button(
                            onClick = {
                                viewModel.guardar()
                            },

                            enabled =
                                !uiState.guardando,

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(
                                        52.dp
                                    ),

                            shape =
                                RoundedCornerShape(
                                    14.dp
                                ),

                            colors =
                                ButtonDefaults
                                    .buttonColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.primary
                                    )
                        ) {

                            if (
                                uiState.guardando
                            ) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(
                                            22.dp
                                        ),
                                    color =
                                        MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth =
                                        2.dp
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            8.dp
                                        )
                                )

                                Text(
                                    text =
                                        "Guardando...",
                                    color =
                                        MaterialTheme.colorScheme.onPrimary,
                                    fontWeight =
                                        FontWeight.SemiBold
                                )

                            } else {

                                Icon(
                                    imageVector =
                                        Icons.Default.Check,
                                    contentDescription =
                                        null,
                                    tint =
                                        MaterialTheme.colorScheme.onPrimary
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            8.dp
                                        )
                                )

                                Text(
                                    text =
                                        if (
                                            uiState.editando
                                        ) {
                                            "Guardar cambios"
                                        } else {
                                            "Guardar plato"
                                        },
                                    color =
                                        MaterialTheme.colorScheme.onPrimary,
                                    fontWeight =
                                        FontWeight.SemiBold,
                                    fontSize =
                                        16.sp
                                )
                            }
                        }

                        TextButton(
                            onClick = onCancel,
                            enabled =
                                !uiState.guardando,
                            modifier =
                                Modifier.align(
                                    Alignment.CenterHorizontally
                                )
                        ) {

                            Text(
                                text =
                                    "Cancelar y volver a la lista",
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize =
                                    14.sp
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String?,
    content: @Composable () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),
        shape =
            RoundedCornerShape(
                16.dp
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

        Column(
            modifier =
                Modifier.padding(
                    16.dp
                )
        ) {

            if (title != null) {

                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight =
                        FontWeight.Bold,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing =
                        0.8.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )
            }

            content()
        }
    }
}

@Composable
private fun FieldLabel(
    text: String,
    trailing: String
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    bottom = 6.dp
                ),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = text,
            fontWeight =
                FontWeight.Medium,
            color =
                MaterialTheme.colorScheme.onSurface,
            fontSize =
                14.sp
        )

        Text(
            text = trailing,
            fontSize =
                11.sp,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}