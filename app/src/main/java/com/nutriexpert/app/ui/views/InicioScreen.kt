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
import androidx.compose.runtime.*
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
import com.nutriexpert.app.ui.viewmodel.InicioEvento
import com.nutriexpert.app.ui.viewmodel.InicioViewModel

// COLORES CORPORATIVOS NUTRIEXPERT
private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF63AA43)
private val VerdeMenu = Color(0xFF103F42)
private val FondoNutri = Color(0xFFF3F7F7)
private val FondoBoton = Color(0xFFE9F0F4)

// CUATRO MODULOS DEL PROGRAMA NUTRICIONAL
private enum class Modulo(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
) {
    CALCULO_INVERSO(
        "1. Cálculo Inverso (Demanda → Dosis)",
        "Permite convertir una demanda nutricional en dosis de fertilizantes. Aquí incorporaremos las fórmulas de cálculo.",
        Icons.Filled.Calculate
    ),

    CALCULADORA_DIRECTA(
        "2. Calculadora Directa & Estanques",
        "Calcula el aporte nutricional completo (kg/há) por fertilizante y ajusta la distribución fenológica comercial.",
        Icons.Filled.WaterDrop
    ),

    DISTRIBUCION_FENOLOGICA(
        "3. Distribución Fenológica & Operación Riego",
        "Aquí incorporaremos la distribución de nutrientes por etapa fenológica y la programación de riegos.",
        Icons.Filled.Eco
    ),

    CATALOGO_MATERIALES(
        "4. Catálogo Materiales (Físico-Químico)",
        "Aquí mostraremos las propiedades físico-químicas de los materiales e insumos agrícolas.",
        Icons.Filled.Assessment
    )
}

@Composable
fun InicioScreen(
    onSesionCerrada: () -> Unit,
    onAbrirCatalogo: () -> Unit,
    viewModel: InicioViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {

    // CORREO DEL USUARIO AUTENTICADO
    val email by viewModel.emailActual.collectAsStateWithLifecycle()

    // EL ESTADO DEL MENU SE CONSERVA EN EL VIEWMODEL AL VOLVER DEL CATALOGO
    val seleccion by viewModel.moduloSeleccionado.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                InicioEvento.AbrirCatalogo -> onAbrirCatalogo()
            }
        }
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

                // TITULO DEL PROGRAMA
                Text(
                    text = "Programa Nutricional, Fertirriego & Programación de Riegos",
                    color = AzulNutri,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // MENU DE DOS COLUMNAS Y DOS FILAS
                Modulo.entries.toList()
                    .chunked(2)
                    .forEach { fila ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            fila.forEach { modulo ->

                                val indice = Modulo.entries.indexOf(modulo)

                                BotonModulo(
                                    modulo = modulo,
                                    seleccionado = seleccion == indice,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.seleccionarModulo(indice)
                                    }
                                )
                            }
                        }
                    }

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                // CONTENIDO DEL MODULO SELECCIONADO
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

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = moduloActual.titulo,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulNutri
                            )
                        }

                        // DESCRIPCION DEL MODULO
                        Text(
                            text = moduloActual.descripcion,
                            color = Color.DarkGray,
                            fontSize = 14.sp
                        )

                        // CONTENIDO DEL MÓDULO SELECCIONADO
                        when (moduloActual) {
                            Modulo.CALCULO_INVERSO -> {
                                CalculoInversoScreen()
                            }
                            Modulo.CALCULADORA_DIRECTA -> {
                                CalculadoraDirectaScreen()
                            }
                            else -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = FondoNutri
                                ) {
                                    Text(
                                        text = "Pantalla inicial: las herramientas y cálculos de este módulo se programarán en una siguiente etapa.",
                                        modifier = Modifier.padding(14.dp),
                                        color = AzulNutri,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // INFORMACION DEL USUARIO
                Text(
                    text = "Sesión iniciada como: ${email.orEmpty()}",
                    color = AzulNutri,
                    fontSize = 12.sp
                )

                // CERRAR SESION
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

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text("Cerrar sesión")
                }
            }
        }
    }
}

// COMPONENTE REUTILIZABLE PARA LOS BOTONES
@Composable
private fun BotonModulo(
    modulo: Modulo,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp),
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

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = modulo.titulo,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}