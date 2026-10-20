
package com.nutriexpert.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.material3.Text
import com.nutriexpert.app.ui.views.*
import com.nutriexpert.app.ui.views.DistribucionFenologicaScreen

@Composable
fun AppNavigation(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // INICIO DE SESIÓN
        composable("login") {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate("inicio") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onIrARegistro = {
                    navController.navigate("registro")
                }
            )
        }

        // REGISTRO
        composable("registro") {
            RegistroScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // MENÚ PRINCIPAL
        composable("inicio") {
            InicioScreen(
                onAbrirCalculoInverso = {
                    navController.navigate("calculo_inverso")
                },
                onAbrirCalculadoraDirecta = {
                    navController.navigate("calculadora_directa")
                },
                onAbrirDistribucionFenologica = {
                    navController.navigate("distribucion_fenologica")
                },
                onAbrirCatalogo = {
                    navController.navigate("catalogo_materiales")
                },
                onSesionCerrada = {
                    navController.navigate("login") {
                        popUpTo("inicio") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // MÓDULO 1
        composable("calculo_inverso") {
            ModuloDetalleScreen(
                titulo = "1. Cálculo Inverso (Demanda → Dosis)",
                descripcion = "Convierte una demanda nutricional en dosis de fertilizantes.",
                onVolver = {
                    navController.popBackStack()
                }
            ) {
                CalculoInversoScreen()
            }
        }

        // MÓDULO 2
        composable("calculadora_directa") {
            ModuloDetalleScreen(
                titulo = "2. Calculadora Directa & Estanques",
                descripcion = "Calcula los aportes nutricionales y las dosis de fertilizantes.",
                onVolver = {
                    navController.popBackStack()
                }
            ) {
                CalculadoraDirectaScreen()
            }
        }

        // MÓDULO 3
        composable("distribucion_fenologica") {
            ModuloDetalleScreen(
                titulo = "3. Distribución Fenológica & Operación Riego",
                descripcion = "Distribución de nutrientes por etapas fenológicas y programación de riegos.",
                onVolver = {
                    navController.popBackStack()
                }
            ) {

                DistribucionFenologicaScreen()


            }
        }

        // MÓDULO 4 - YA IMPLEMENTADO
        composable("catalogo_materiales") {
            CatalogoScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
