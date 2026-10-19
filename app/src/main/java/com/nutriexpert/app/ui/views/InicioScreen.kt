
package com.nutriexpert.app.ui.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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

// COLORES NUTRIEXPERT
private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF63AA43)
private val VerdeMenu = Color(0xFF103F42)
private val FondoNutri = Color(0xFFF3F7F7)
private val FondoBoton = Color(0xFFE9F0F4)

// MODULOS DISPONIBLES
private enum class Modulo(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
) {
    DASHBOARD(
        "Inicio / Dashboard",
        "Bienvenido al sistema NutriExpert.",
        Icons.Filled.Home
    ),
    SUELO(
        "Suelo & Balance",
        "Análisis del suelo y balance de nutrientes.",
        Icons.Filled.Terrain
    ),
    FOLIAR(
        "Diagnóstico Foliar",
        "Evaluación del estado nutricional de las plantas.",
        Icons.Filled.Eco
    ),
    FERTIRRIEGO(
        "Fertirriego & Programación",
        "Gestión de fertilizantes y programación de riegos.",
        Icons.Filled.WaterDrop
    ),
    REPORTE(
        "Reporte Consolidado",
        "Consulta de resultados e informes agrícolas.",
        Icons.Filled.Assessment
    )
}

@Composable
fun InicioScreen(
    onSesionCerrada: () -> Unit,
    viewModel: InicioViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {
    val email by viewModel.emailActual.collectAsStateWithLifecycle()

    // Guarda el modulo seleccionado
    var seleccion by rememberSaveable {
        mutableIntStateOf(0)
    }

    val moduloActual = Modulo.entries[seleccion]

    Scaffold(
        containerColor = FondoNutri
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // ENCABEZADO Y LOGO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.nutriexpert_logo
                    ),
                    contentDescription = "Logo NutriExpert",
                    modifier = Modifier
                        .width(118.dp)
                        .height(66.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(12.dp))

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

            // CONTENIDO PRINCIPAL
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 14.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "MÓDULOS DEL SISTEMA",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulNutri
                )

                // MENU EN DOS COLUMNAS
                Modulo.entries.toList().chunked(2).forEach { fila ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        if (fila.size == 1) {

                            // Ultimo boton de ancho completo
                            val modulo = fila.first()
                            val indice = Modulo.entries.indexOf(modulo)

                            BotonModulo(
                                modulo = modulo,
                                seleccionado = seleccion == indice,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    seleccion = indice
                                }
                            )

                        } else {

                            // Dos botones por fila
                            fila.forEach { modulo ->

                                val indice = Modulo.entries.indexOf(modulo)

                                BotonModulo(
                                    modulo = modulo,
                                    seleccionado = seleccion == indice,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        seleccion = indice
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // CONTENIDO DEL MODULO ACTIVO
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector = moduloActual.icono,
                                contentDescription = null,
                                tint = VerdeMenu
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = moduloActual.titulo,
                                fontSize = 18.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulNutri
                            )
                        }

                        if (moduloActual == Modulo.DASHBOARD) {

                            Text(
                                text = "¡Bienvenido a NutriExpert!",
                                fontWeight = FontWeight.Bold,
                                color = VerdeMenu
                            )

                            Text(
                                text = "Sesión iniciada como: ${email.orEmpty()}",
                                fontSize = 13.sp
                            )

                            Text(
                                text = "Selecciona uno de los módulos para acceder a las herramientas del sistema.",
                                color = Color.DarkGray
                            )

                        } else {

                            Text(
                                text = moduloActual.descripcion,
                                color = Color.DarkGray
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = FondoNutri
                            ) {

                                Text(
                                    text = "Este módulo está preparado para incorporar sus funcionalidades.",
                                    modifier = Modifier.padding(14.dp),
                                    color = AzulNutri,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // BOTON CERRAR SESION
                OutlinedButton(
                    onClick = {
                        viewModel.cerrarSesion()
                        onSesionCerrada()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VerdeMenu
                    )
                ) {

                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Cerrar sesión")
                }
            }
        }
    }
}

// BOTON REUTILIZABLE PARA TODOS LOS MODULOS
@Composable
private fun BotonModulo(
    modulo: Modulo,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 98.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (seleccionado) {
                VerdeMenu
            } else {
                FondoBoton
            },
            contentColor = if (seleccionado) {
                Color.White
            } else {
                AzulNutri
            }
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
                modifier = Modifier.size(25.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = modulo.titulo,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3
            )
        }
    }
}
