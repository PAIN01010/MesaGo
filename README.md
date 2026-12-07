# 🍽️ MesaGo

### Consulta y gestión de menús universitarios

**MesaGo** es una aplicación móvil nativa para Android, desarrollada con Kotlin y Jetpack Compose como proyecto académico de la carrera de Software de la **Universidad Laica Eloy Alfaro de Manabí (ULEAM)**.

Su propósito es facilitar la consulta de menús, precios y disponibilidad de platos de los puntos **Tasty Food** del campus universitario, mediante una experiencia móvil sencilla, organizada y accesible.

El proyecto incorpora una arquitectura **MVVM**, persistencia de datos con **Room**, repositorios, flujos reactivos e inyección de dependencias.

---

## 🎯 Problema identificado

Los distintos puntos Tasty Food pueden ofrecer menús, precios y productos diferentes.

Para conocer las opciones disponibles, los estudiantes pueden necesitar desplazarse físicamente hasta cada establecimiento.

MesaGo surge como una propuesta tecnológica para centralizar esta información y facilitar la consulta de las alternativas alimenticias desde un dispositivo Android.

## 💡 Solución propuesta

La aplicación proporciona una interfaz para explorar los puntos Tasty Food, visualizar sus menús y consultar los detalles de sus platos.

También incorpora funcionalidades de administración para gestionar el catálogo y actualizar la disponibilidad de los productos.

**Nota sobre los datos:** la versión académica utiliza un catálogo y datos almacenados localmente mediante Room. La información no representa necesariamente la disponibilidad en tiempo real de los establecimientos de ULEAM.

## 📱 Funcionalidades principales

### 👨‍🎓 Rol Student

- Inicio de sesión y registro de usuario.
- Consulta de los puntos Tasty Food.
- Visualización de menús y platos.
- Consulta de precios, descripciones y disponibilidad.
- Visualización de fotografías de platos.
- Navegación a los detalles de cada producto.
- Filtros y ordenación por precio.
- Opción de compartir información de platos.

### 👨‍💼 Rol Manager

- Acceso mediante rol de administrador.
- Consulta de los platos asociados al punto Tasty.
- Registro de nuevos platos.
- Edición de productos existentes.
- Eliminación de platos.
- Modificación de precios y descripciones.
- Actualización de disponibilidad.
- Gestión de fotografías de los platos.

### ⚙️ Configuración y preferencias

- Modo oscuro.
- Preferencia para mantener la sesión iniciada.
- Preferencias de notificaciones.
- Cierre de sesión.
- Almacenamiento persistente de preferencias mediante DataStore.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Aplicación en el proyecto |
|---|---|
| Kotlin | Lenguaje principal |
| Android Studio | Entorno de desarrollo |
| Jetpack Compose | Construcción de interfaces |
| Material Design 3 | Componentes y diseño visual |
| Navigation Compose | Navegación entre pantallas |
| MVVM | Separación de lógica y presentación |
| Room / SQLite | Persistencia local de datos |
| Repository Pattern | Abstracción de acceso a datos |
| Hilt | Inyección de dependencias |
| Kotlin Coroutines | Operaciones asíncronas |
| Flow / StateFlow | Observación reactiva de datos |
| DataStore Preferences | Persistencia de configuraciones |

## 🏗️ Arquitectura del proyecto

MesaGo utiliza una arquitectura basada en **Model–View–ViewModel (MVVM)**, organizada en capas para separar responsabilidades y facilitar el mantenimiento.

```text
MesaGo
│
├── data/
│   ├── local/          # Room, entidades y DAO
│   ├── model/          # Modelos del dominio
│   └── repository/     # Repositorios y acceso a datos
│
├── di/                 # Módulos de Hilt
│
├── ui/
│   ├── state/          # Estados de interfaz
│   ├── viewmodel/      # Lógica de presentación
│   └── theme/          # Tema y estilos visuales
│
├── screens/            # Pantallas Compose
│
└── navigation/         # Navegación de la aplicación
```

### Principios implementados

**Single Source of Truth (SSOT):** los repositorios centralizan el acceso a los datos y evitan que las pantallas dependan directamente de Room.

**Main-Safety:** las operaciones de base de datos se gestionan mediante corrutinas y `Dispatchers.IO` para evitar bloquear la interfaz.

**Reactividad:** `Flow` y `StateFlow` permiten observar cambios en los datos y actualizar las pantallas.

**Separación de responsabilidades:** los ViewModels gestionan los estados de interfaz y los repositorios encapsulan la persistencia.

## 🗄️ Persistencia de datos

MesaGo utiliza **Room sobre SQLite** para mantener información de los puntos Tasty, platos y cuentas de usuario.

La capa de datos permite gestionar operaciones como:

- Crear platos.
- Consultar menús y productos.
- Modificar información de platos.
- Eliminar productos.
- Actualizar su disponibilidad.

Las preferencias de configuración se administran mediante **DataStore Preferences**.

El enfoque actual es local; no se presenta como una integración en tiempo real con los sistemas oficiales de Tasty Food.

## 🔐 Seguridad

La aplicación incorpora separación de permisos funcionales según el rol del usuario.

También utiliza mecanismos locales de gestión de cuentas y evita que las pantallas accedan directamente a las operaciones de almacenamiento.

Se trata de un **prototipo académico**, no de un sistema de producción desplegado oficialmente por ULEAM.

## 🚀 Instalación y ejecución

### Requisitos

- Android Studio compatible con el proyecto.
- SDK de Android instalado.
- JDK compatible con Gradle.
- Emulador Android o dispositivo físico.
- Android 8.0 (API 26) o superior.

### Clonar el repositorio

```bash
git clone https://github.com/PAIN01010/MesaGo.git
```

### Ejecutar

1. Abre Android Studio.
2. Selecciona **Open** y abre la carpeta `MesaGo`.
3. Espera a que finalice la sincronización de Gradle.
4. Selecciona un emulador o dispositivo Android.
5. Ejecuta la configuración `app`.

### Compilar desde la terminal de Windows

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK de depuración se generará en la carpeta correspondiente de `app/build/outputs/apk/debug/` si la compilación finaliza correctamente.

## 🧪 Pruebas y validación

El proyecto incluye código de pruebas Android, entre ellas comprobaciones relacionadas con la persistencia mediante Room.

Para ejecutar las pruebas disponibles:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Para pruebas instrumentadas, con un emulador o dispositivo conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

La presencia de las pruebas no implica que todas hayan sido ejecutadas correctamente en cada versión. Sus resultados deben verificarse durante la revisión final.

## 📌 Estado del proyecto

**Fase: integración y validación final académica.**

Se han incorporado las funcionalidades principales de consulta, administración, persistencia y configuración.

La revisión final comprende comprobaciones de funcionamiento, validación de operaciones CRUD, pruebas y preparación de evidencias para la entrega universitaria.

## 👥 Equipo de desarrollo

- **Félix Antoni Muñoz Miranda**
- **Anchundia Lucas Eduardo Jesús**
- **Macías Lucas Jordy Leodan**

## 🎓 Contexto académico

**Asignatura:** Desarrollo de Aplicaciones Móviles Nativas  
**Carrera:** Software  
**Universidad:** Universidad Laica Eloy Alfaro de Manabí (ULEAM)  
**Plataforma:** Android

Proyecto elaborado con fines académicos y de aprendizaje, aplicando prácticas de desarrollo de aplicaciones nativas, arquitectura por capas y persistencia de datos.

---

**MesaGo — Una propuesta móvil para explorar los menús universitarios desde un solo lugar.**

