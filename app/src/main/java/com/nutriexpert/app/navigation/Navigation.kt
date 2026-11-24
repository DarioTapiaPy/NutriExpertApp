
package com.nutriexpert.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nutriexpert.app.ui.views.*

@Composable
fun AppNavigation(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // PANTALLA DE BIENVENIDA ANIMADA
        composable("splash") {
            SplashAnimadaScreen(
                onTerminar = {
                    navController.navigate("login") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // INICIO DE SESIÓN
        composable("login") {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate("inicio") {
                        popUpTo("login") {
                            inclusive = true
                        }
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
                onAbrirPredios = {
                    navController.navigate("predios")
                },
                onSesionCerrada = {
                    navController.navigate("login") {
                        popUpTo("inicio") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // MÓDULO 5: GESTIÓN DE PREDIOS
        composable("predios") {
            PrediosScreen(onVolver = { navController.popBackStack() })
        }

        // MÓDULO 1: CÁLCULO INVERSO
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

        // MÓDULO 2: CALCULADORA DIRECTA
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

        // MÓDULO 3: DISTRIBUCIÓN FENOLÓGICA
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

        // MÓDULO 4: CATÁLOGO
        composable("catalogo_materiales") {
            CatalogoScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
