@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mesago.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mesago.data.model.UserRole
import com.example.mesago.ui.viewmodel.SettingsEvent
import com.example.mesago.ui.viewmodel.SettingsViewModel


@Composable
fun SettingsScreen(
    isManager: Boolean = false,
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onChangeRole: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onHomeTab: () -> Unit = {},
    onTastyTab: () -> Unit = {},
    onProfileTab: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {

    val uiState by
    viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {

        viewModel.events.collect { event ->

            when (event) {

                SettingsEvent.LogoutSuccess -> {
                    onLogout()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,

        topBar = {

            TopAppBar(

                navigationIcon = {

                    IconButton(
                        onClick = { }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Menu,
                            contentDescription =
                                "Menú",
                            tint =
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                },

                title = {

                    Column {

                        Text(
                            text = "MesaGo",
                            fontWeight =
                                FontWeight.Bold,
                            fontSize = 18.sp,
                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text =
                                if (
                                    uiState.usuario?.rol ==
                                    UserRole.MANAGER
                                ) {
                                    "ULEAM · Encargado"
                                } else {
                                    "ULEAM · Estudiante"
                                },
                            fontSize =
                                12.sp,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = { }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Notifications,
                            contentDescription =
                                "Notificaciones",
                            tint =
                                MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier =
                            Modifier
                                .padding(
                                    end = 12.dp
                                )
                                .size(
                                    36.dp
                                )
                                .clip(
                                    CircleShape
                                )
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha =
                                            0.12f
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
                            tint =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                },

                colors =
                    TopAppBarDefaults
                        .topAppBarColors(
                            containerColor =
                                MaterialTheme.colorScheme.surface
                        )
            )
        },

        bottomBar = {

            NavigationBar(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ) {

                if (isManager) {

                    NavigationBarItem(
                        selected = false,
                        onClick = onHomeTab,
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
                                fontSize =
                                    11.sp
                            )
                        },
                        colors =
                            navColors()
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = onTastyTab,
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
                                text =
                                    "Estadísticas",
                                fontSize =
                                    11.sp
                            )
                        },
                        colors =
                            navColors()
                    )

                } else {

                    NavigationBarItem(
                        selected = false,
                        onClick = onHomeTab,
                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Home,
                                contentDescription =
                                    "Inicio"
                            )
                        },
                        label = {

                            Text(
                                text = "Inicio",
                                fontSize =
                                    11.sp
                            )
                        },
                        colors =
                            navColors()
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = onTastyTab,
                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Restaurant,
                                contentDescription =
                                    "Tasty"
                            )
                        },
                        label = {

                            Text(
                                text = "Tasty",
                                fontSize =
                                    11.sp
                            )
                        },
                        colors =
                            navColors()
                    )
                }

                NavigationBarItem(
                    selected = true,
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
                            fontSize =
                                11.sp
                        )
                    },
                    colors =
                        navColors()
                )
            }
        }
    ) { padding ->

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surface
                    )
                    .padding(
                        padding
                    ),
            contentAlignment =
                Alignment.TopCenter
        ) {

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
                        )
            ) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored
                                    .Filled.ArrowBack,
                            contentDescription =
                                "Volver",
                            tint =
                                MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier =
                            Modifier.weight(
                                1f
                            )
                    ) {

                        Text(
                            text =
                                "Configuración",
                            fontSize =
                                22.sp,
                            fontWeight =
                                FontWeight.Bold,
                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text =
                                "Preferencias y sesión",
                            fontSize =
                                13.sp,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text =
                            "✔ ULEAM",
                        fontSize =
                            11.sp,
                        fontWeight =
                            FontWeight.SemiBold,
                        color =
                            MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .clip(
                                    RoundedCornerShape(
                                        50
                                    )
                                )
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer
                                )
                                .padding(
                                    horizontal =
                                        10.dp,
                                    vertical =
                                        4.dp
                                )
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )

                ProfileCard(
                    nombre =
                        uiState.usuario
                            ?.nombre
                            ?: "Usuario MesaGo",

                    correo =
                        uiState.usuario
                            ?.correo
                            ?: "Sin correo disponible",

                    isManager =
                        uiState.usuario
                            ?.rol ==
                                UserRole.MANAGER
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            20.dp
                        )
                )

                SectionHeader(
                    title =
                        "PREFERENCIAS DE APLICACIÓN",
                    trailing =
                        "Estado local"
                )

                SettingsCard {

                    TogglePreferenceRow(
                        icon =
                            Icons.Default.DarkMode,
                        title =
                            "Modo oscuro",
                        subtitle =
                            "Ajustar apariencia visual de la interfaz",
                        checked =
                            uiState.preferences.modoOscuro,
                        onCheckedChange =
                            viewModel::onModoOscuroChange
                    )

                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha =
                                    0.15f
                            )
                    )

                    TogglePreferenceRow(
                        icon =
                            Icons.Default.Lock,
                        title =
                            "Mantener sesión iniciada",
                        subtitle =
                            "Recordar la cuenta demo al volver a abrir la app",
                        checked =
                            uiState.preferences.mantenerSesion,
                        onCheckedChange =
                            viewModel::onMantenerSesionChange
                    )

                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha =
                                    0.15f
                            )
                    )

                    TogglePreferenceRow(
                        icon =
                            Icons.Default.Notifications,
                        title =
                            "Notificaciones de menús",
                        subtitle =
                            "Avisos relacionados con los menús de Tasty Food",
                        checked =
                            uiState.preferences.notificaciones,
                        onCheckedChange =
                            viewModel::onNotificacionesChange
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            20.dp
                        )
                )

                SectionHeader(
                    title =
                        "INFORMACIÓN Y AYUDA"
                )

                SettingsCard {

                    LinkPreferenceRow(
                        icon =
                            Icons.Default.Description,
                        title =
                            "Términos y condiciones",
                        subtitle =
                            "Políticas de uso y privacidad universitaria",
                        onClick =
                            onTermsClick
                    )

                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha =
                                    0.15f
                            )
                    )

                    LinkPreferenceRow(
                        icon =
                            Icons.Default.Info,
                        title =
                            "Acerca de MesaGo",
                        subtitle =
                            "Tasty Food · Campus Matriz ULEAM",
                        badge =
                            "v1.0.0",
                        onClick =
                            onAboutClick
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp
                        )
                )

                uiState.error
                    ?.let { error ->

                        Card(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        bottom =
                                            12.dp
                                    ),
                            shape =
                                RoundedCornerShape(
                                    12.dp
                                ),
                            colors =
                                CardDefaults
                                    .cardColors(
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
                                textAlign =
                                    TextAlign.Center,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            12.dp
                                        )
                            )
                        }
                    }

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled =
                                    !uiState.cerrandoSesion,
                                onClick = {
                                    viewModel
                                        .cerrarSesion()
                                }
                            ),
                    shape =
                        RoundedCornerShape(
                            16.dp
                        ),
                    colors =
                        CardDefaults
                            .cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surface
                            ),
                    elevation =
                        CardDefaults
                            .cardElevation(
                                defaultElevation =
                                    1.dp
                            )
                ) {

                    Row(
                        modifier =
                            Modifier.padding(
                                16.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier =
                                Modifier
                                    .size(
                                        44.dp
                                    )
                                    .clip(
                                        CircleShape
                                    )
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(
                                            alpha =
                                                0.12f
                                        )
                                    ),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            if (
                                uiState.cerrandoSesion
                            ) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(
                                            22.dp
                                        ),
                                    color =
                                        MaterialTheme.colorScheme.primary,
                                    strokeWidth =
                                        2.dp
                                )

                            } else {

                                Icon(
                                    imageVector =
                                        Icons.Outlined.Logout,
                                    contentDescription =
                                        null,
                                    tint =
                                        MaterialTheme.colorScheme.primary
                                )
                            }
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

                            Text(
                                text =
                                    if (
                                        uiState.cerrandoSesion
                                    ) {
                                        "Cerrando sesión..."
                                    } else {
                                        "Cerrar sesión"
                                    },
                                fontWeight =
                                    FontWeight.SemiBold,
                                color =
                                    MaterialTheme.colorScheme.primary,
                                fontSize =
                                    16.sp
                            )

                            Text(
                                text =
                                    "Finalizar sesión en este dispositivo",
                                fontSize =
                                    12.sp,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (
                            !uiState.cerrandoSesion
                        ) {

                            Icon(
                                imageVector =
                                    Icons.AutoMirrored
                                        .Filled
                                        .KeyboardArrowRight,
                                contentDescription =
                                    null,
                                tint =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            24.dp
                        )
                )
            }
        }
    }
}

@Composable
private fun ProfileCard(
    nombre: String,
    correo: String,
    isManager: Boolean
) {

    val iniciales =
        nombre
            .trim()
            .split(" ")
            .filter {
                it.isNotBlank()
            }
            .take(2)
            .joinToString("") {
                it.first()
                    .uppercase()
            }
            .ifBlank {
                "MG"
            }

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
                ),
        elevation =
            CardDefaults
                .cardElevation(
                    defaultElevation =
                        1.dp
                )
    ) {

        Row(
            modifier =
                Modifier.padding(
                    16.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                contentAlignment =
                    Alignment.BottomEnd
            ) {

                Box(
                    modifier =
                        Modifier
                            .size(
                                56.dp
                            )
                            .clip(
                                CircleShape
                            )
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha =
                                        0.2f
                                )
                            ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            iniciales,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            MaterialTheme.colorScheme.onSurface,
                        fontSize =
                            18.sp
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .size(
                                18.dp
                            )
                            .clip(
                                CircleShape
                            )
                            .background(
                                MaterialTheme.colorScheme.primary
                            ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "✓",
                        color =
                            MaterialTheme.colorScheme.onPrimary,
                        fontSize =
                            10.sp
                    )
                }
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

                Text(
                    text = nombre,
                    fontWeight =
                        FontWeight.Bold,
                    fontSize =
                        16.sp,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = correo,
                    fontSize =
                        12.sp,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines =
                        1,
                    overflow =
                        TextOverflow.Ellipsis
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )

                Text(
                    text =
                        if (
                            isManager
                        ) {
                            "Rol: Encargado ULEAM"
                        } else {
                            "Rol: Estudiante ULEAM"
                        },
                    fontSize =
                        11.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        MaterialTheme.colorScheme.onPrimary,
                    modifier =
                        Modifier
                            .clip(
                                RoundedCornerShape(
                                    50
                                )
                            )
                            .background(
                                MaterialTheme.colorScheme.primary
                            )
                            .padding(
                                horizontal =
                                    10.dp,
                                vertical =
                                    4.dp
                            )
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    trailing: String? = null
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    bottom = 8.dp
                ),
        horizontalArrangement =
            Arrangement.SpaceBetween,
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = title,
            fontSize =
                12.sp,
            fontWeight =
                FontWeight.Bold,
            color =
                MaterialTheme.colorScheme.primary
        )

        if (
            trailing != null
        ) {

            Text(
                text =
                    trailing,
                fontSize =
                    11.sp,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsCard(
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
            CardDefaults
                .cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
        elevation =
            CardDefaults
                .cardElevation(
                    defaultElevation =
                        1.dp
                )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    vertical =
                        4.dp
                )
        ) {

            content()
        }
    }
}

@Composable
private fun TogglePreferenceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal =
                        16.dp,
                    vertical =
                        12.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector =
                icon,
            contentDescription =
                null,
            tint =
                MaterialTheme.colorScheme.primary,
            modifier =
                Modifier.size(
                    22.dp
                )
        )

        Spacer(
            modifier =
                Modifier.width(
                    12.dp
                )
        )

        Column(
            modifier =
                Modifier.weight(
                    1f
                )
        ) {

            Text(
                text = title,
                fontWeight =
                    FontWeight.Medium,
                color =
                    MaterialTheme.colorScheme.onSurface,
                fontSize =
                    15.sp
            )

            Text(
                text =
                    subtitle,
                fontSize =
                    12.sp,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked =
                checked,
            onCheckedChange =
                onCheckedChange,
            colors =
                SwitchDefaults.colors(
                    checkedTrackColor =
                        MaterialTheme.colorScheme.primary,
                    checkedThumbColor =
                        MaterialTheme.colorScheme.surface
                )
        )
    }
}

@Composable
private fun LinkPreferenceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick =
                        onClick
                )
                .padding(
                    horizontal =
                        16.dp,
                    vertical =
                        14.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector =
                icon,
            contentDescription =
                null,
            tint =
                MaterialTheme.colorScheme.primary,
            modifier =
                Modifier.size(
                    22.dp
                )
        )

        Spacer(
            modifier =
                Modifier.width(
                    12.dp
                )
        )

        Column(
            modifier =
                Modifier.weight(
                    1f
                )
        ) {

            Text(
                text = title,
                fontWeight =
                    FontWeight.Medium,
                color =
                    MaterialTheme.colorScheme.onSurface,
                fontSize =
                    15.sp
            )

            Text(
                text =
                    subtitle,
                fontSize =
                    12.sp,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (
            badge != null
        ) {

            Text(
                text = badge,
                fontSize =
                    11.sp,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .padding(
                            end =
                                4.dp
                        )
                        .clip(
                            RoundedCornerShape(
                                6.dp
                            )
                        )
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha =
                                    0.12f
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

        Icon(
            imageVector =
                Icons.AutoMirrored
                    .Filled
                    .KeyboardArrowRight,
            contentDescription =
                null,
            tint =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun navColors() =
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