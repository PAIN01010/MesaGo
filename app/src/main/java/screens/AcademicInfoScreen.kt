package com.example.mesago.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mesago.R

@Composable
fun TermsScreen(onBack: () -> Unit) {
    InformationPage("Términos y condiciones", onBack) {
        InfoSection("Demostración académica", "MesaGo es un prototipo estudiantil para explorar la consulta y gestión de menús universitarios. Este texto fue preparado para la demostración académica y no constituye un documento oficial de ULEAM.")
        InfoSection("Uso permitido", "Consulta menús, precios y disponibilidad de referencia. Usa la aplicación para actividades académicas y respeta las cuentas y los datos de otras personas.")
        InfoSection("Estudiantes y encargados", "Los estudiantes deben usar sus propias cuentas y comprobar precios y disponibilidad en el local. Los encargados deben gestionar únicamente el catálogo del punto asignado e ingresar información e imágenes que puedan compartir.")
        InfoSection("Datos de la cuenta", "La aplicación guarda localmente el nombre, el correo, el rol y las preferencias. Room almacena una representación derivada de la contraseña. Usa datos de prueba durante la demostración.")
        InfoSection("Limitaciones", "El catálogo y sus cambios pertenecen a este dispositivo. La app no ofrece pedidos, pagos ni confirmación de disponibilidad en los locales.")
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    InformationPage("Acerca de MesaGo", onBack) {
        Image(painterResource(R.drawable.mesago_logo), "Logo de MesaGo", Modifier.size(100.dp))
        InfoSection("MesaGo · versión " + version, "Proyecto académico Android para consultar menús y gestionar disponibilidad de los puntos Tasty Food mediante un catálogo local.")
        InfoSection("Equipo de desarrollo", "Félix Antoni Muñoz Miranda\nAnchundia Lucas Eduardo Jesús\nMacías Lucas Jordy Leodan\nParticipación: desarrollo del proyecto académico.")
        InfoSection("Tecnologías", "Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, Room, Hilt y DataStore Preferences.")
        InfoSection("ULEAM", "Universidad Laica Eloy Alfaro de Manabí\nCarrera de Software\nDesarrollo de Aplicaciones Móviles Nativas")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InformationPage(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(title, Modifier.semantics { heading() }) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                }
            }
        )
    }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) { content() }
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
