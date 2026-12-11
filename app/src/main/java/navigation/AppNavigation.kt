package com.example.mesago.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mesago.data.model.UserRole
import com.example.mesago.data.repository.UserRepository
import kotlinx.coroutines.flow.first
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mesago.screens.DetallePlatoScreen
import com.example.mesago.screens.DishFormScreen
import com.example.mesago.screens.HomeScreen
import com.example.mesago.screens.LoginScreen
import com.example.mesago.screens.ManagerMenuScreen
import com.example.mesago.screens.MenuTastyScreen
import com.example.mesago.screens.RegisterScreen
import com.example.mesago.screens.SettingsScreen
import com.example.mesago.screens.AboutScreen
import com.example.mesago.screens.TermsScreen
import com.example.mesago.screens.NoticesScreen
import com.example.mesago.screens.SplashScreen

@Composable
fun AppNavigation(userRepository: UserRepository) {

    val navController =
        rememberNavController()

    val entry by navController.currentBackStackEntryAsState()
    var checkedInitialDestination by remember { mutableStateOf(false) }
    LaunchedEffect(entry) {
        val route = entry?.destination?.route ?: return@LaunchedEffect
        if (!checkedInitialDestination) {
            checkedInitialDestination = true
            if (route !in setOf("splash", "login", "register") &&
                userRepository.getCurrentUser().first() == null
            ) {
                navController.navigate("login") {
                    popUpTo(navController.graph.id)
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // -------------------------------------------------
        // SPLASH
        // -------------------------------------------------

        composable("notices") { NoticesScreen(onBack = { navController.popBackStack() }) }
        composable("terms") { TermsScreen { navController.popBackStack() } }
        composable("about") { AboutScreen { navController.popBackStack() } }

        composable("splash") {

            SplashScreen(
                onFinish = {
                    val destination = when (userRepository.getCurrentUser().first()?.rol) {
                        UserRole.STUDENT -> "home"
                        UserRole.MANAGER -> "manager_menu"
                        null -> "login"
                    }

                    navController.navigate(destination) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        // -------------------------------------------------
        // LOGIN
        // -------------------------------------------------

        composable("login") {

            LoginScreen(

                onRegisterClick = {

                    navController.navigate(
                        "register"
                    )
                },

                onStudentLoginSuccess = {

                    navController.navigate(
                        "home"
                    ) {

                        popUpTo(
                            "login"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onManagerLoginSuccess = {

                    navController.navigate(
                        "manager_menu"
                    ) {

                        popUpTo(
                            "login"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // -------------------------------------------------
        // REGISTRO
        // -------------------------------------------------

        composable("register") {

            RegisterScreen(

                onRegisterSuccess = {

                    navController.navigate(
                        "home"
                    ) {

                        popUpTo(
                            "login"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onLoginClick = {

                    navController.popBackStack()
                }
            )
        }

        // -------------------------------------------------
        // HOME ESTUDIANTE
        // -------------------------------------------------

        composable("home") {

            HomeScreen(
                onNotificationsClick = { navController.navigate("notices") },

                onTasty = { tastyId ->

                    navController.navigate(
                        "menu/$tastyId"
                    )
                },

                onProfileClick = {

                    navController.navigate(
                        "settings"
                    )
                },

                onSettingsClick = {

                    navController.navigate(
                        "settings"
                    )
                }
            )
        }

        // -------------------------------------------------
        // MENÚ DE UN TASTY
        // -------------------------------------------------

        composable(
            route = "menu/{tastyId}",
            arguments =
                listOf(
                    navArgument(
                        "tastyId"
                    ) {
                        type =
                            NavType.IntType
                    }
                )
        ) { entry ->

            val tastyId =
                entry.arguments
                    ?.getInt(
                        "tastyId"
                    )
                    ?: 0

            MenuTastyScreen(

                tastyId =
                    tastyId,

                onPlato = { platoId ->

                    navController.navigate(
                        "detalle/$platoId/$tastyId"
                    )
                },

                onVolver = {

                    navController
                        .popBackStack()
                }
            )
        }

        // -------------------------------------------------
        // DETALLE DE PLATO
        // -------------------------------------------------

        composable(
            route =
                "detalle/{platoId}/{tastyId}",

            arguments =
                listOf(

                    navArgument(
                        "platoId"
                    ) {
                        type =
                            NavType.IntType
                    },

                    navArgument(
                        "tastyId"
                    ) {
                        type =
                            NavType.IntType
                    }
                )
        ) { entry ->

            val platoId =
                entry.arguments
                    ?.getInt(
                        "platoId"
                    )
                    ?: 0

            val tastyId =
                entry.arguments
                    ?.getInt(
                        "tastyId"
                    )
                    ?: 0

            DetallePlatoScreen(

                platoId =
                    platoId,

                tastyId =
                    tastyId,

                onVolver = {

                    navController
                        .popBackStack()
                }
            )
        }

        // -------------------------------------------------
        // MENÚ DEL ENCARGADO
        // -------------------------------------------------

        composable(
            "manager_menu"
        ) {

            ManagerMenuScreen(
                onNotificationsClick = { navController.navigate("notices") },

                onAddDish = {

                    navController.navigate(
                        "dish_form"
                    )
                },

                onEditDish = { dishId ->

                    navController.navigate(
                        "dish_form/$dishId"
                    )
                },

                onSettings = {

                    navController.navigate(
                        "manager_settings"
                    )
                },

                onStatisticsTab = {
                    // Todavía no existe una pantalla
                    // independiente de estadísticas.
                },

                onProfileTab = {

                    navController.navigate(
                        "manager_settings"
                    )
                }
            )
        }

        // -------------------------------------------------
        // AGREGAR PLATO
        // -------------------------------------------------

        composable(
            "dish_form"
        ) {

            DishFormScreen(

                dishId = null,

                onBack = {

                    navController
                        .popBackStack()
                },

                onCancel = {

                    navController
                        .popBackStack()
                }
            )
        }

        // -------------------------------------------------
        // EDITAR PLATO
        // -------------------------------------------------

        composable(
            route =
                "dish_form/{dishId}",

            arguments =
                listOf(
                    navArgument(
                        "dishId"
                    ) {
                        type =
                            NavType.StringType
                    }
                )
        ) { entry ->

            val dishId =
                entry.arguments
                    ?.getString(
                        "dishId"
                    )

            DishFormScreen(

                dishId =
                    dishId,

                onBack = {

                    navController
                        .popBackStack()
                },

                onCancel = {

                    navController
                        .popBackStack()
                }
            )
        }

        // -------------------------------------------------
        // CONFIGURACIÓN ESTUDIANTE
        // -------------------------------------------------

        composable(
            "settings"
        ) {

            SettingsScreen(
                onNotificationsClick = { navController.navigate("notices") },
                onTermsClick = { navController.navigate("terms") },
                onAboutClick = { navController.navigate("about") },

                isManager = false,

                onBack = {

                    navController
                        .popBackStack()
                },

                onLogout = {

                    navController.navigate(
                        "login"
                    ) {

                        popUpTo(
                            "home"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onHomeTab = {

                    navController.navigate(
                        "home"
                    ) {

                        popUpTo(
                            "settings"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onTastyTab = {

                    navController.navigate(
                        "home"
                    ) {

                        popUpTo(
                            "settings"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onProfileTab = {
                    // Ya estamos en perfil/configuración.
                }
            )
        }

        // -------------------------------------------------
        // CONFIGURACIÓN ENCARGADO
        // -------------------------------------------------

        composable(
            "manager_settings"
        ) {

            SettingsScreen(
                onNotificationsClick = { navController.navigate("notices") },
                onTermsClick = { navController.navigate("terms") },
                onAboutClick = { navController.navigate("about") },

                isManager = true,

                onBack = {

                    navController
                        .popBackStack()
                },

                onLogout = {

                    navController.navigate(
                        "login"
                    ) {

                        popUpTo(
                            "manager_menu"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onHomeTab = {

                    navController.navigate(
                        "manager_menu"
                    ) {

                        popUpTo(
                            "manager_settings"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onTastyTab = {

                    navController.navigate(
                        "manager_menu"
                    ) {

                        popUpTo(
                            "manager_settings"
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onProfileTab = {
                    // Ya estamos en perfil/configuración.
                }
            )
        }
    }
}