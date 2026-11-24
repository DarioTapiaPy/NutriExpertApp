package com.nutriexpert.app.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.R
import com.nutriexpert.app.data.room.PredioEntity
import com.nutriexpert.app.domain.ValidacionPredio
import com.nutriexpert.app.ui.theme.AzulNutri
import com.nutriexpert.app.ui.theme.FondoBoton
import com.nutriexpert.app.ui.theme.FondoNutri
import com.nutriexpert.app.ui.theme.VerdeNutri
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.FormularioPredioState
import com.nutriexpert.app.ui.viewmodel.PrediosViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Listado y formulario integrados. Funciona sin internet y no depende de AWS. */
@Composable
fun PrediosScreen(
    onVolver: () -> Unit,
    viewModel: PrediosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val predios by viewModel.predios.collectAsStateWithLifecycle()
    val formulario by viewModel.form.collectAsStateWithLifecycle()
    val correo by viewModel.emailActual.collectAsStateWithLifecycle()
    val scroll = rememberLazyListState()
    val snackbarHost = remember { SnackbarHostState() }
    var aEliminar by remember { mutableStateOf<PredioEntity?>(null) }

    LaunchedEffect(formulario.mensaje) {
        formulario.mensaje?.let { mensaje ->
            viewModel.mensajeMostrado()
            snackbarHost.showSnackbar(mensaje)
        }
    }
    LaunchedEffect(formulario.visible, formulario.idEditando) {
        if (formulario.visible) scroll.animateScrollToItem(0)
    }

    aEliminar?.let { predio ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("¿Eliminar predio?") },
            text = { Text("Se eliminará «${predio.nombre}» de este teléfono. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(predio)
                    aEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { aEliminar = null }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        containerColor = FondoNutri,
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.White).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Filled.ArrowBack, "Volver al inicio", tint = AzulNutri)
                    }
                    Image(
                        painter = painterResource(R.drawable.nutriexpert_logo),
                        contentDescription = "NutriExpert",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.width(106.dp).height(56.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Mis predios", color = AzulNutri, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider(color = Color(0xFFDDE5E5))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            state = scroll,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Organiza los cultivos que visitas o administras.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Guardado en el teléfono · Disponible sin conexión",
                        color = VerdeNutri, style = MaterialTheme.typography.labelMedium)
                    if (!formulario.visible) {
                        Button(
                            onClick = viewModel::nuevo,
                            enabled = !correo.isNullOrBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VerdeNutri)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Crear predio")
                        }
                    }
                    AnimatedVisibility(visible = formulario.visible) {
                        FormularioPredio(
                            estado = formulario,
                            onNombre = viewModel::cambiarNombre,
                            onSector = viewModel::cambiarSector,
                            onCultivo = viewModel::cambiarCultivo,
                            onEtapa = viewModel::cambiarEtapa,
                            onSuperficie = viewModel::cambiarSuperficie,
                            onGuardar = viewModel::guardar,
                            onCancelar = viewModel::cancelar
                        )
                    }
                }
            }
            item {
                Text("Predios registrados (${predios.size})", color = AzulNutri,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (predios.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Grass, null, tint = VerdeNutri, modifier = Modifier.size(36.dp))
                            Text("Aún no hay predios", fontWeight = FontWeight.SemiBold)
                            Text("Crea tu primer predio para registrar el cultivo, sector y superficie.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(predios, key = { it.id }) { predio ->
                    TarjetaPredio(
                        predio = predio,
                        onEditar = { viewModel.editar(predio) },
                        onEliminar = { aEliminar = predio }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaPredio(
    predio: PredioEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val fecha = remember(predio.creadoEnMillis) {
        SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale("es", "CL"))
            .format(Date(predio.creadoEnMillis))
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Grass, null, tint = VerdeNutri)
                Spacer(Modifier.width(8.dp))
                Text(predio.nombre, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = AzulNutri,
                    modifier = Modifier.weight(1f))
            }
            Text("${predio.cultivo} · ${predio.etapaFenologica}")
            Text("Superficie: ${predio.superficieHa} ha" +
                if (predio.sector.isNotEmpty()) " · Sector: ${predio.sector}" else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Registrado: $fecha", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEditar, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Editar")
                }
                TextButton(onClick = onEliminar) {
                    Icon(Icons.Filled.DeleteOutline, null,
                        modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(4.dp))
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun FormularioPredio(
    estado: FormularioPredioState,
    onNombre: (String) -> Unit,
    onSector: (String) -> Unit,
    onCultivo: (String) -> Unit,
    onEtapa: (String) -> Unit,
    onSuperficie: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (estado.idEditando == null) "Nuevo predio" else "Editar predio",
                color = AzulNutri, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = estado.nombre, onValueChange = onNombre,
                label = { Text("Nombre del predio *") }, singleLine = true,
                supportingText = { ErrorFormulario(estado, "nombre", estado.errores.nombre) },
                isError = estado.mostrarError("nombre") && estado.errores.nombre != null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = estado.sector, onValueChange = onSector,
                label = { Text("Sector de riego (opcional)") }, singleLine = true,
                supportingText = { ErrorFormulario(estado, "sector", estado.errores.sector) },
                isError = estado.mostrarError("sector") && estado.errores.sector != null,
                modifier = Modifier.fillMaxWidth()
            )
            SelectorPredio(
                etiqueta = "Tipo de cultivo *", valor = estado.cultivo,
                opciones = ValidacionPredio.cultivos,
                error = if (estado.mostrarError("cultivo")) estado.errores.cultivo else null,
                onSeleccionar = onCultivo
            )
            SelectorPredio(
                etiqueta = "Etapa fenológica *", valor = estado.etapa,
                opciones = ValidacionPredio.etapas,
                error = if (estado.mostrarError("etapa")) estado.errores.etapa else null,
                onSeleccionar = onEtapa
            )
            OutlinedTextField(
                value = estado.superficie, onValueChange = onSuperficie,
                label = { Text("Superficie (hectáreas) *") },
                placeholder = { Text("Ej.: 2,5") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = { ErrorFormulario(estado, "superficie", estado.errores.superficie) },
                isError = estado.mostrarError("superficie") && estado.errores.superficie != null,
                modifier = Modifier.fillMaxWidth()
            )
            Text("* Campos obligatorios", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onGuardar, enabled = estado.puedeGuardar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VerdeNutri)) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp,
                        color = Color.White)
                } else {
                    Text(if (estado.idEditando == null) "Guardar predio" else "Guardar cambios")
                }
            }
            OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth(),
                enabled = !estado.guardando) { Text("Cancelar") }
        }
    }
}

@Composable
private fun ErrorFormulario(estado: FormularioPredioState, campo: String, mensaje: String?) {
    if (estado.mostrarError(campo) && mensaje != null)
        Text(mensaje, color = MaterialTheme.colorScheme.error)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorPredio(
    etiqueta: String, valor: String, opciones: List<String>,
    error: String?, onSeleccionar: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            label = { Text(etiqueta) }, readOnly = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            isError = error != null,
            supportingText = { error?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = { onSeleccionar(opcion); expanded = false }
                )
            }
        }
    }
}
