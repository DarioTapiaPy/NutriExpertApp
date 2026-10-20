package com.nutriexpert.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nutriexpert.app.ui.views.CatalogoScreen
import com.nutriexpert.app.ui.views.InicioScreen
import com.nutriexpert.app.ui.views.LoginScreen
import com.nutriexpert.app.ui.views.RegistroScreen

/** El NavController vive únicamente en esta clase, no dentro de las vistas. */
@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate("inicio") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onIrARegistro = { navController.navigate("registro") }
            )
        }
        composable("registro") {
            RegistroScreen(onVolver = { navController.popBackStack() })
        }
        composable("inicio") {
            InicioScreen(
                onAbrirCatalogo = {
                    navController.navigate("catalogo_materiales") {
                        launchSingleTop = true
                    }
                },
                onSesionCerrada = {
                    navController.navigate("login") {
                        popUpTo("inicio") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("catalogo_materiales") {
            CatalogoScreen(onVolver = { navController.popBackStack() })
        }
    }
}
