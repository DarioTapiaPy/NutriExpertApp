
package com.nutriexpert.app.ui.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.R
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.InicioViewModel

// COLORES CORPORATIVOS NUTRIEXPERT
private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF63AA43)
private val VerdeMenu = Color(0xFF103F42)
private val FondoNutri = Color(0xFFF3F7F7)
private val FondoBoton = Color(0xFFE9F0F4)

// MODULOS DEL MENU PRINCIPAL
private enum class Modulo(
    val titulo: String,
    val icono: ImageVector
) {
    CALCULO_INVERSO(
        "1. Cálculo Inverso (Demanda → Dosis)",
        Icons.Filled.Calculate
    ),
    CALCULADORA_DIRECTA(
        "2. Calculadora Directa & Estanques",
        Icons.Filled.WaterDrop
    ),
    DISTRIBUCION_FENOLOGICA(
        "3. Distribución Fenológica & Operación Riego",
        Icons.Filled.Eco
    ),
    CATALOGO_MATERIALES(
        "4. Catálogo Materiales (Físico-Químico)",
        Icons.Filled.Assessment
    )
}

@Composable
fun InicioScreen(
    onSesionCerrada: () -> Unit,
    onAbrirCatalogo: () -> Unit,
    onAbrirCalculoInverso: () -> Unit = {},
    onAbrirCalculadoraDirecta: () -> Unit = {},
    onAbrirDistribucionFenologica: () -> Unit = {},
    viewModel: InicioViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {

    // CORREO DEL USUARIO AUTENTICADO
    val email by viewModel.emailActual.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = FondoNutri
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // ENCABEZADO CON LOGO NUTRIEXPERT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.nutriexpert_logo
                    ),
                    contentDescription = "Logo NutriExpert",
                    modifier = Modifier
                        .width(118.dp)
                        .height(66.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "SISTEMA AGRONÓMICO DE ANALÍTICA APLICADA",
                        color = AzulNutri,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    )

                    Text(
                        text = "Nutrición Vegetal y Fertirriego de Precisión",
                        color = VerdeNutri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            HorizontalDivider(
                color = Color(0xFFDDE5E5)
            )

            // CONTENIDO PRINCIPAL DEL MENU

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 45.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // TITULO DEL PROGRAMA
                Text(
                    text = "Programa Nutricional, Fertirriego & Programación de Riegos",
                    color = AzulNutri,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // CUATRO BOTONES EN DOS COLUMNAS
                // NINGUNO SE SELECCIONA POR DEFECTO
                Modulo.entries
                    .toList()
                    .chunked(2)
                    .forEach { fila ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                            fila.forEach { modulo ->

                                BotonModulo(
                                    modulo = modulo,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        when (modulo) {

                                            Modulo.CALCULO_INVERSO -> {
                                                onAbrirCalculoInverso()
                                            }

                                            Modulo.CALCULADORA_DIRECTA -> {
                                                onAbrirCalculadoraDirecta()
                                            }

                                            Modulo.DISTRIBUCION_FENOLOGICA -> {
                                                onAbrirDistribucionFenologica()
                                            }

                                            Modulo.CATALOGO_MATERIALES -> {
                                                onAbrirCatalogo()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                // SEPARACION ENTRE MODULOS Y SESION
                Spacer(
                    modifier = Modifier.height(180.dp)
                )

                // INFORMACION DEL USUARIO
                Text(
                    text = "Sesión iniciada como: ${email.orEmpty()}",
                    color = AzulNutri,
                    fontSize = 12.sp
                )

                // BOTON CERRAR SESION
                OutlinedButton(
                    onClick = {
                        viewModel.cerrarSesion()
                        onSesionCerrada()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VerdeMenu
                    )
                ) {

                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "Cerrar sesión",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// COMPONENTE REUTILIZABLE PARA LOS BOTONES DEL MENU
@Composable
private fun BotonModulo(
    modulo: Modulo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 140.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FondoBoton,
            contentColor = AzulNutri
        ),
        contentPadding = PaddingValues(10.dp)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = modulo.icono,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = modulo.titulo,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}
