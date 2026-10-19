package com.nutriexpert.app.ui.views

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.data.model.*
import com.nutriexpert.app.domain.CalculadoraDirectaEngine
import com.nutriexpert.app.ui.theme.*
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.CalculadoraDirectaViewModel
import java.util.Locale

private val VerdeTarjetaFondo = Color(0xFFEAF4EC)
private val VerdeTarjetaBorde = Color(0xFFB7DEC0)
private val RojoEliminar = Color(0xFFC81E1E)
private val EncabezadoTabla = Color(0xFFEEF3F6)

@Composable
fun CalculadoraDirectaScreen(
    viewModel: CalculadoraDirectaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.mensajeToast) {
        state.mensajeToast?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.limpiarMensajeToast()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // =========================================================================
        // SECCIÓN 1: SELECCIÓN DE FERTILIZANTES Y DOSIS TOTAL (kg/há)
        // =========================================================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "1. Selección de Fertilizantes y Dosis Total (kg/há)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulNutri
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Agrega o cambia fertilizantes. Tipea directamente la cantidad deseada o haz clic en \"⚡ Ajustar Dosis a la Meta\".",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 15.sp
                        )
                    }
                }

                // TABLA HORIZONTALMENTE DESPLAZABLE PARA VER TODOS LOS MACROS Y MICROS
                val scrollTabla1 = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollTabla1)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                ) {
                    // ENCABEZADO
                    Row(
                        modifier = Modifier
                            .background(EncabezadoTabla)
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CeldaHeader("Material / Fertilizante", 220.dp, TextAlign.Center)
                        CeldaHeader("Dosis (kg/há)", 110.dp, TextAlign.Center)
                        CeldaHeader("N Total", 58.dp)
                        CeldaHeader("P₂O₅", 54.dp)
                        CeldaHeader("K₂O", 54.dp)
                        CeldaHeader("CaO", 54.dp)
                        CeldaHeader("MgO", 54.dp)
                        CeldaHeader("S", 50.dp)
                        CeldaHeader("B", 46.dp)
                        CeldaHeader("Fe", 46.dp)
                        CeldaHeader("Mn", 46.dp)
                        CeldaHeader("Zn", 46.dp)
                        CeldaHeader("Mo", 46.dp)
                        CeldaHeader("Acción", 56.dp, TextAlign.Center)
                    }

                    HorizontalDivider(color = Color(0xFFCBD5E1))

                    state.filas.forEachIndexed { idx, fila ->
                        FilaSeleccionFertilizante(
                            fila = fila,
                            onSeleccionarFertilizante = { fert ->
                                viewModel.onCambiarFertilizante(fila.rowId, fert)
                            },
                            onCambiarDosis = { nuevaDosis ->
                                viewModel.onCambiarDosis(fila.rowId, nuevaDosis)
                            },
                            onEliminar = {
                                viewModel.onEliminarFila(fila.rowId)
                            }
                        )
                        if (idx < state.filas.size - 1) {
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }

                // BOTONES DE ACCIÓN SECCIÓN 1
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = viewModel::onAgregarFertilizante,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerdeMenu,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar Fertilizante", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = viewModel::onAjustarDosisALaMeta,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerdeMenu,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = NaranjaCalcular, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ajustar Dosis a la Meta", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = viewModel::onCalcularProgramaCompleto,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaranjaCalcular,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Calcular Programa Completo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // =========================================================================
        // SECCIÓN 2: RESULTADOS DEL APORTE NUTRICIONAL COMPLETO (kg/há)
        // =========================================================================
        state.resultado?.let { res ->
            val ap = res.aporteTotal

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "2. Resultados del Aporte Nutricional Completo (kg/há)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulNutri
                    )

                    val tarjetasNutrientes = listOf(
                        "N Total" to "${format1(ap.nTotal)} kg",
                        "P₂O₅" to "${format1(ap.p2o5)} kg",
                        "K₂O" to "${format1(ap.k2o)} kg",
                        "CaO" to "${format1(ap.cao)} kg",
                        "MgO" to "${format1(ap.mgo)} kg",
                        "S" to "${format1(ap.s)} kg",
                        "B" to "${format2(ap.b)} kg",
                        "Fe" to "${format2(ap.fe)} kg",
                        "Mn" to "${format2(ap.mn)} kg",
                        "Zn" to "${format2(ap.zn)} kg",
                        "Mo" to "${format2(ap.mo)} kg"
                    )

                    // GRILLA DE TARJETAS VERDES (3 POR FILA EN MÓVIL)
                    tarjetasNutrientes.chunked(3).forEach { filaCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filaCards.forEach { (nombre, valor) ->
                                TarjetaAporteResumen(
                                    titulo = nombre,
                                    valor = valor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - filaCards.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // TABLA RESUMEN CON FORMAS DE NITRÓGENO (N-NO3, N-NH4, N-UREICO)
                    val scrollTabla2 = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollTabla2)
                            .border(1.dp, Color(0xFFD1E7DD), RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .background(EncabezadoTabla)
                                .padding(vertical = 8.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CeldaHeader("Elemento", 135.dp, TextAlign.Center)
                            CeldaHeader("N Total", 62.dp)
                            CeldaHeader("N-NO₃⁻", 62.dp)
                            CeldaHeader("N-NH₄⁺", 62.dp)
                            CeldaHeader("N-Ureico", 66.dp)
                            CeldaHeader("P₂O₅", 56.dp)
                            CeldaHeader("K₂O", 56.dp)
                            CeldaHeader("CaO", 56.dp)
                            CeldaHeader("MgO", 56.dp)
                            CeldaHeader("S", 52.dp)
                            CeldaHeader("B", 48.dp)
                            CeldaHeader("Fe", 48.dp)
                            CeldaHeader("Mn", 48.dp)
                            CeldaHeader("Zn", 48.dp)
                            CeldaHeader("Mo", 48.dp)
                        }

                        HorizontalDivider(color = Color(0xFFCBD5E1))

                        Row(
                            modifier = Modifier
                                .background(VerdeTarjetaFondo)
                                .padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aporte Total (kg/há)",
                                modifier = Modifier.width(135.dp),
                                fontWeight = FontWeight.ExtraBold,
                                color = VerdeMenu,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            CeldaValorResumen(format1(ap.nTotal), 62.dp)
                            CeldaValorResumen(format1(ap.nNO3), 62.dp)
                            CeldaValorResumen(format1(ap.nNH4), 62.dp)
                            CeldaValorResumen(format1(ap.nUreico), 66.dp)
                            CeldaValorResumen(format1(ap.p2o5), 56.dp)
                            CeldaValorResumen(format1(ap.k2o), 56.dp)
                            CeldaValorResumen(format1(ap.cao), 56.dp)
                            CeldaValorResumen(format1(ap.mgo), 56.dp)
                            CeldaValorResumen(format1(ap.s), 52.dp)
                            CeldaValorResumen(format2(ap.b), 48.dp)
                            CeldaValorResumen(format2(ap.fe), 48.dp)
                            CeldaValorResumen(format2(ap.mn), 48.dp)
                            CeldaValorResumen(format2(ap.zn), 48.dp)
                            CeldaValorResumen(format2(ap.mo), 48.dp)
                        }
                    }
                }
            }

            // =========================================================================
            // SECCIÓN 3: DISTRIBUCIÓN FENOLÓGICA COMERCIAL SUGERIDA Y AJUSTE MANUAL
            // =========================================================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "🗓️ 3. Distribución Fenológica Comercial Sugerida y Ajuste Manual por Fertilizante",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulNutri
                    )

                    Text(
                        text = "Al cambiar los kg/há de una etapa, la diferencia se redistribuye proporcionalmente en las demás y sincroniza la tabla fenológica nutricional.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 15.sp
                    )

                    // SELECTOR DE ESPECIE / CURVA
                    SelectorCurvaEspecie(
                        especieSeleccionada = state.especieSeleccionada,
                        opciones = CalculadoraDirectaEngine.curvasDisponibles,
                        onSeleccionar = viewModel::onCambiarEspecie
                    )

                    // TABLA FENOLÓGICA INTERACTIVA
                    val scrollTabla3 = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollTabla3)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                    ) {
                        // CABECERA DE ETAPAS FENOLÓGICAS
                        Row(
                            modifier = Modifier
                                .background(EncabezadoTabla)
                                .padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CeldaHeader("Fertilizante Comercial", 185.dp, TextAlign.Center)
                            CeldaHeader("Dosis Total (kg/há)", 115.dp, TextAlign.Center)

                            res.especie.etapas.forEach { etapa ->
                                Column(
                                    modifier = Modifier.width(145.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = etapa.nombre,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulNutri,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = etapa.subtituloRiegos,
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color(0xFFCBD5E1))

                        // FILAS DE FERTILIZANTES POR ETAPA
                        res.filasFenologicas.forEachIndexed { idx, filaFeno ->
                            FilaDistribucionFenologica(
                                fila = filaFeno,
                                onEditarEtapa = { etapaIdx, nuevoTexto ->
                                    viewModel.onEditarKgEtapa(filaFeno.rowId, etapaIdx, nuevoTexto)
                                }
                            )
                            if (idx < res.filasFenologicas.size - 1) {
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                            }
                        }

                        HorizontalDivider(color = Color(0xFFCBD5E1))

                        // FILA TOTAL MEZCLA (KG/HÁ)
                        Row(
                            modifier = Modifier
                                .background(VerdeTarjetaFondo)
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL MEZCLA (KG/HÁ)",
                                modifier = Modifier.width(185.dp),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = VerdeMenu,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${format0(res.dosisTotalMezclaKgHa)} kg",
                                modifier = Modifier.width(115.dp),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )
                            res.totalesPorEtapaKgHa.forEach { totalEtapa ->
                                Text(
                                    text = "${format1(totalEtapa)} kg",
                                    modifier = Modifier.width(145.dp),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // NOTA Y BOTÓN RESTABLECER CURVA TEÓRICA
                    Text(
                        text = "✏️ Modifica libremente cualquier estado; los % y kg/há de la tabla fenológica nutricional se actualizarán en tiempo real.",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )

                    OutlinedButton(
                        onClick = viewModel::onRestablecerCurvaTeorica,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF2DD4BF)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFCCFBF1),
                            contentColor = VerdeMenu
                        )
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Restablecer Curva Teórica Sugerida",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // BOTONES DE EXPORTACIÓN E IMPRESIÓN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.onAccionExportar("Excel / CSV") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VerdeMenu),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("📊 Excel / CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.onAccionExportar("PDF") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RojoEliminar),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("📄 Exportar PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.onAccionExportar("Reporte") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VerdeMenu),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text("🖨️ Imprimir", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CeldaHeader(
    texto: String,
    ancho: androidx.compose.ui.unit.Dp,
    alineacion: TextAlign = TextAlign.Center
) {
    Text(
        text = texto,
        modifier = Modifier.width(ancho),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = AzulNutri,
        textAlign = alineacion
    )
}


@Composable
private fun CeldaValorResumen(
    valor: String,
    ancho: androidx.compose.ui.unit.Dp
) {
    Text(
        text = valor,
        modifier = Modifier.width(ancho),
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.Black,
        textAlign = TextAlign.Center
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaSeleccionFertilizante(
    fila: FilaFertilizanteDirecto,
    onSeleccionarFertilizante: (Fertilizante) -> Unit,
    onCambiarDosis: (String) -> Unit,
    onEliminar: () -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .background(Color.White)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // SELECTOR FERTILIZANTE
        Box(
            modifier = Modifier
                .width(220.dp)
                .padding(end = 6.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value = fila.fertilizante.nombreComercialCorto,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )

                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    CatalogoFertilizantes.todosLosFertilizantes.forEach { opcion ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = opcion.nombreComercialCorto,
                                    fontSize = 12.sp,
                                    fontWeight = if (opcion.id == fila.fertilizante.id) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = {
                                onSeleccionarFertilizante(opcion)
                                expandido = false
                            }
                        )
                    }
                }
            }
        }

        // INPUT DOSIS (KG/HÁ)
        OutlinedTextField(
            value = fila.dosisKgHaText,
            onValueChange = onCambiarDosis,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            modifier = Modifier
                .width(110.dp)
                .padding(horizontal = 4.dp)
        )

        // APORTES CALCULADOS EN TIEMPO REAL
        CeldaAporteFila(format1(fila.aporteN), 58.dp)
        CeldaAporteFila(format1(fila.aporteP2O5), 54.dp)
        CeldaAporteFila(format1(fila.aporteK2O), 54.dp)
        CeldaAporteFila(format1(fila.aporteCaO), 54.dp)
        CeldaAporteFila(format1(fila.aporteMgO), 54.dp)
        CeldaAporteFila(format1(fila.aporteS), 50.dp)
        CeldaAporteFila(format2(fila.aporteB), 46.dp)
        CeldaAporteFila(format2(fila.aporteFe), 46.dp)
        CeldaAporteFila(format2(fila.aporteMn), 46.dp)
        CeldaAporteFila(format2(fila.aporteZn), 46.dp)
        CeldaAporteFila(format2(fila.aporteMo), 46.dp)

        // BOTÓN ELIMINAR
        Box(
            modifier = Modifier.width(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = onEliminar,
                shape = RoundedCornerShape(6.dp),
                color = RojoEliminar,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Eliminar fertilizante",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CeldaAporteFila(
    texto: String,
    ancho: androidx.compose.ui.unit.Dp
) {
    Text(
        text = texto,
        modifier = Modifier.width(ancho),
        fontSize = 12.sp,
        color = Color.DarkGray,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun TarjetaAporteResumen(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = VerdeTarjetaFondo,
        border = BorderStroke(1.dp, VerdeTarjetaBorde)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = VerdeMenu,
                textAlign = TextAlign.Center
            )
            Text(
                text = valor,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCurvaEspecie(
    especieSeleccionada: CurvaEspecie,
    opciones: List<CurvaEspecie>,
    onSeleccionar: (CurvaEspecie) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2DD4BF), RoundedCornerShape(8.dp))
            .background(Color(0xFFF0FDFA), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Especie / Curva:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeMenu
        )

        Spacer(modifier = Modifier.width(10.dp))

        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = especieSeleccionada.nombre,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                opciones.forEach { esp ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = esp.nombre,
                                fontSize = 13.sp,
                                fontWeight = if (esp.id == especieSeleccionada.id) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSeleccionar(esp)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaDistribucionFenologica(
    fila: FilaFenologicaFertilizante,
    onEditarEtapa: (Int, String) -> Unit
) {
    Row(
        modifier = Modifier
            .background(Color.White)
            .padding(vertical = 10.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = fila.nombreComercial,
            modifier = Modifier.width(185.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = "${format0(fila.dosisTotalKgHa)} kg/há",
            modifier = Modifier.width(115.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        fila.celdasPorEtapa.forEach { celda ->
            var textoLocal by remember(fila.rowId, celda.etapaIndex, celda.dosisKgHa) {
                mutableStateOf(format1(celda.dosisKgHa))
            }

            Column(
                modifier = Modifier
                    .width(145.dp)
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                OutlinedTextField(
                    value = textoLocal,
                    onValueChange = { nuevo ->
                        textoLocal = nuevo
                        onEditarEtapa(celda.etapaIndex, nuevo)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.width(105.dp)
                )

                Text(
                    text = "${format1(celda.dosisKgSemana)} kg/sem",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun format0(valor: Double): String =
    String.format(Locale.US, "%.0f", valor)

private fun format1(valor: Double): String =
    String.format(Locale.US, "%.1f", valor)

private fun format2(valor: Double): String =
    String.format(Locale.US, "%.2f", valor)