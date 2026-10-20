package com.nutriexpert.app.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.R
import com.nutriexpert.app.data.model.ProductoCatalogo
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.CatalogoViewModel

// Exactamente los colores utilizados en InicioScreen.kt.
private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF63AA43)
private val VerdeMenu = Color(0xFF103F42)
private val FondoNutri = Color(0xFFF3F7F7)
private val FondoBoton = Color(0xFFE9F0F4)

@Composable
fun CatalogoScreen(
    onVolver: () -> Unit,
    viewModel: CatalogoViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = FondoNutri,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Volver al menú principal",
                            tint = AzulNutri
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.nutriexpert_logo),
                        contentDescription = "Logo NutriExpert",
                        modifier = Modifier.width(100.dp).height(62.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "CATÁLOGO DE MATERIALES",
                            color = AzulNutri,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Propiedades físico-químicas",
                            color = VerdeNutri,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                HorizontalDivider(color = Color(0xFFDDE5E5))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Catálogo Materiales (Físico-Químico)",
                color = AzulNutri,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Consulta los fertilizantes y sus características.",
                color = VerdeMenu,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::actualizarBusqueda,
                label = { Text("Buscar producto o grupo") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(10.dp))

            when {
                estado.cargando -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = VerdeMenu)
                    }
                }
                estado.error != null -> {
                    Text(text = estado.error.orEmpty(), color = Color(0xFFB3261E))
                    OutlinedButton(onClick = viewModel::cargarProductos) {
                        Text("Reintentar")
                    }
                }
                else -> {
                    Text(
                        text = "${estado.productosVisibles.size} de ${estado.productos.size} productos",
                        color = AzulNutri,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    if (estado.productosVisibles.isEmpty()) {
                        Text(
                            text = "No se encontraron materiales para esa búsqueda.",
                            color = VerdeMenu
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = estado.productosVisibles,
                                key = { it.producto }
                            ) { producto ->
                                TarjetaMaterial(producto)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaMaterial(producto: ProductoCatalogo) {
    var expandido by rememberSaveable(producto.producto) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandido = !expandido },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = producto.producto,
                    modifier = Modifier.weight(1f),
                    color = AzulNutri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FondoBoton
                ) {
                    Text(
                        text = "Grupo ${producto.grupo}",
                        color = VerdeMenu,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "Solubilidad: ${producto.solubilidad} g/L",
                color = VerdeMenu,
                fontSize = 13.sp
            )
            Text(
                text = "pH (sol. 1%): ${producto.phSolucion}  ·  CE (1 g/L): ${producto.conductividad} dS/m",
                color = VerdeMenu,
                fontSize = 12.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (expandido) "Ocultar nutrientes" else "Ver composición nutricional",
                    color = AzulNutri,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (expandido) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = VerdeMenu
                )
            }
            AnimatedVisibility(visible = expandido) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = Color(0xFFDDE5E5))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DatoNutriente("N", producto.nitrogeno, Modifier.weight(1f))
                        DatoNutriente("P₂O₅", producto.fosforo, Modifier.weight(1f))
                        DatoNutriente("K₂O", producto.potasio, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DatoNutriente("S", producto.azufre, Modifier.weight(1f))
                        DatoNutriente("CaO", producto.calcio, Modifier.weight(1f))
                        DatoNutriente("MgO", producto.magnesio, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DatoNutriente(nombre: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = nombre, color = VerdeMenu, fontSize = 11.sp)
        Text(text = "$valor %", color = AzulNutri, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
