package com.nutriexpert.app.ui.views

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.data.model.CatalogoFertilizantes
import com.nutriexpert.app.data.model.DosisCalculadaItem
import com.nutriexpert.app.data.model.Fertilizante
import com.nutriexpert.app.ui.theme.*
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.CalculoInversoViewModel
import java.util.Locale

@Composable
fun CalculoInversoScreen(
    viewModel: CalculoInversoViewModel = viewModel(factory = AppViewModelProvider.Factory)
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
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // PASO 1: REQUERIMIENTOS NUTRICIONALES NETOS A APORTAR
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
                Text(
                    text = "Paso 1: Requerimientos Nutricionales Netos a Aportar (kg/há)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulNutri
                )

                Text(
                    text = "Ingresa las unidades netas a aportar ordenadas agronómicamente (N - P - K - Ca - Mg):",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                // FILAS DE CAMPOS DE ENTRADA (3 EN LA PRIMERA FILA, 2 EN LA SEGUNDA PARA MEJOR LEGIBILIDAD EN MÓVIL)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampoNutriente(
                        etiqueta = "Nitrógeno Total (N)",
                        valor = state.reqNText,
                        onValueChange = viewModel::onReqNChange,
                        modifier = Modifier.weight(1f)
                    )
                    CampoNutriente(
                        etiqueta = "Fósforo (P₂O₅)",
                        valor = state.reqP2O5Text,
                        onValueChange = viewModel::onReqP2O5Change,
                        modifier = Modifier.weight(1f)
                    )
                    CampoNutriente(
                        etiqueta = "Potasio (K₂O)",
                        valor = state.reqK2OText,
                        onValueChange = viewModel::onReqK2OChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampoNutriente(
                        etiqueta = "Calcio (CaO)",
                        valor = state.reqCaOText,
                        onValueChange = viewModel::onReqCaOChange,
                        modifier = Modifier.weight(1f)
                    )
                    CampoNutriente(
                        etiqueta = "Magnesio (MgO)",
                        valor = state.reqMgOText,
                        onValueChange = viewModel::onReqMgOChange,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // PASO 2: SELECCIÓN DE FUENTES PREFERIDAS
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
                Text(
                    text = "Paso 2: Selección de Fuentes Preferidas",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulNutri
                )

                // DROPDOWNS PARA CADA FUENTE
                SelectorFertilizante(
                    etiqueta = "N",
                    opciones = CatalogoFertilizantes.fuentesN,
                    seleccionado = state.fuenteN,
                    onSeleccionar = viewModel::onFuenteNChange
                )

                SelectorFertilizante(
                    etiqueta = "P₂O₅",
                    opciones = CatalogoFertilizantes.fuentesP,
                    seleccionado = state.fuenteP,
                    onSeleccionar = viewModel::onFuentePChange
                )

                SelectorFertilizante(
                    etiqueta = "K₂O",
                    opciones = CatalogoFertilizantes.fuentesK,
                    seleccionado = state.fuenteK,
                    onSeleccionar = viewModel::onFuenteKChange
                )

                SelectorFertilizante(
                    etiqueta = "CaO",
                    opciones = CatalogoFertilizantes.fuentesCa,
                    seleccionado = state.fuenteCa,
                    onSeleccionar = viewModel::onFuenteCaChange
                )

                SelectorFertilizante(
                    etiqueta = "MgO",
                    opciones = CatalogoFertilizantes.fuentesMg,
                    seleccionado = state.fuenteMg,
                    onSeleccionar = viewModel::onFuenteMgChange
                )

                Spacer(modifier = Modifier.height(4.dp))

                // BOTÓN CALCULAR MEZCLA ÓPTIMA
                Button(
                    onClick = viewModel::calcular,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaranjaCalcular,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Calcular Mezcla Óptima de Fertilizantes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // SECCIÓN DE RESULTADOS
        state.resultado?.let { res ->

            // BANNER DE ALERTA SI HAY EXCESO DE NITRÓGENO
            if (res.hayExcesoN) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = RojoAlertaFondo),
                    border = BorderStroke(1.dp, RojoAlertaBorde)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🚨",
                                fontSize = 18.sp
                            )
                            Text(
                                text = "¡EXCESO DE NITRÓGENO DETECTADO!",
                                color = RojoAlertaTexto,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }

                        val indirectoStr = format1(res.aporteIndirectoN)
                        val reqStr = format1(res.reqN)
                        val superavitStr = format1(res.superavitN)

                        Text(
                            text = "Las fuentes nítricas/amoniacales seleccionadas aportan $indirectoStr kg N/há de forma indirecta, sobrepasando los $reqStr kg N/há requeridos por un superávit de $superavitStr kg N/há.",
                            color = RojoAlertaTexto,
                            fontSize = 13.sp,
                            lineHeight = 17.sp
                        )

                        // CUADRO DE SUGERENCIA AGRONÓMICA
                        if (res.sugerenciasAgronomicas.isNotEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = AmarilloSugerenciaFondo,
                                border = BorderStroke(1.dp, AmarilloSugerenciaBorde)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "💡 Sugerencia agronómica (Fuentes de Sulfato / Libres de N):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF92400E)
                                    )

                                    res.sugerenciasAgronomicas.forEach { sug ->
                                        Text(
                                            text = "• $sug",
                                            fontSize = 12.sp,
                                            color = Color(0xFF78350F),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TARJETA TABLA: DOSIS SUGERIDAS DE FERTILIZANTE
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
                        text = "Dosis Sugeridas de Fertilizante (kg/há)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulNutri
                    )

                    // TABLA DE DOSIS CALCULADAS
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                    ) {
                        // ENCABEZADO DE TABLA (VISIBLE EN PANTALLAS MÁS ANCHAS O COMO REFERENCIA)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9FAFB), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fertilizante", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1.3f))
                            Text("Dosis Calculada", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1.1f), textAlign = TextAlign.End)
                            Text("Aporte Principal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1.1f), textAlign = TextAlign.End)
                        }

                        HorizontalDivider(color = Color(0xFFE5E7EB))

                        res.listaDosis.forEachIndexed { index, item ->
                            FilaDosisItem(item = item)
                            if (index < res.listaDosis.size - 1) {
                                HorizontalDivider(color = Color(0xFFF3F4F6))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // BOTÓN CARGAR RECETA EN CALCULADORA DIRECTA
                    Button(
                        onClick = viewModel::cargarRecetaEnCalculadoraDirecta,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeMenu,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Cargar Receta en Calculadora Directa",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// COMPONENTE PARA CAMPO DE ENTRADA NUTRIENTE
@Composable
private fun CampoNutriente(
    etiqueta: String,
    valor: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = {
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        ),
        modifier = modifier
    )
}

// COMPONENTE PARA SELECTOR DROPDOWN DE FERTILIZANTE
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFertilizante(
    etiqueta: String,
    opciones: List<Fertilizante>,
    seleccionado: Fertilizante,
    onSeleccionar: (Fertilizante) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = AzulNutri,
            modifier = Modifier.padding(bottom = 2.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = seleccionado.nombre,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
            )

            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = opcion.nombre,
                                fontSize = 13.sp,
                                fontWeight = if (opcion == seleccionado) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSeleccionar(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

// COMPONENTE PARA FILA DE DOSIS
@Composable
private fun FilaDosisItem(item: DosisCalculadaItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (item.esFuentePrincipalN) Color(0xFFF0FDF4) else Color.White)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.fertilizanteNombre,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = AzulNutri,
                modifier = Modifier.weight(1.3f)
            )

            Text(
                text = "${format1(item.dosisCalculadaKgHa)} kg/há",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.End
            )

            Text(
                text = item.aportePrincipal,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = VerdeNutri,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.End
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Secundario: ${item.aporteSecundario}",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Text(
                text = item.aporteTotalCubierto,
                fontSize = 11.sp,
                color = Color.DarkGray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun format1(valor: Double): String {
    return String.format(Locale.US, "%.1f", valor)
}
