package com.nutriexpert.app.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriexpert.app.data.model.*
import com.nutriexpert.app.domain.CalculadoraDirectaEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val AzulM3 = Color(0xFF08546A)
private val VerdeM3 = Color(0xFF103F42)
private val FondoM3 = Color(0xFFF0F6F6)
private val NutrientesM3 = listOf(
    Nutriente.NITROGENO, Nutriente.FOSFORO,
    Nutriente.POTASIO, Nutriente.CALCIO
)

private data class CultivoM3(val curva: CurvaEspecie, val esDemo: Boolean = false)
private data class EtapaM3(
    val nombre: String,
    val semanas: String,
    val riegos: String,
    val porcentajes: List<String>
)
private data class MaterialM3(
    val producto: Fertilizante,
    val dosisTotalKgHa: Double,
    val tanque: Int
)
private data class PlanM3(
    val fecha: String,
    val cuartel: String,
    val cultivo: String,
    val etapa: String,
    val kilosTanque1: Double,
    val kilosTanque2: Double
)

private fun numeroM3(texto: String): Double =
    texto.trim().replace(",", ".").toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

private fun formatoM3(valor: Double) = String.format(Locale.US, "%.1f", valor)

private fun etapasDeM3(curva: CurvaEspecie): List<EtapaM3> =
    curva.etapas.mapIndexed { indice, etapa ->
        EtapaM3(
            nombre = etapa.nombre,
            semanas = etapa.semanas.toString(),
            riegos = etapa.riegosPorSemana.toString(),
            porcentajes = NutrientesM3.map { nutriente ->
                val prop = curva.proporcionesPorNutriente[nutriente]
                    ?.getOrNull(indice) ?: 0.25
                (prop * 100).toInt().toString()
            }
        )
    }

@Composable
fun DistribucionFenologicaScreen() {
    val curvas = remember {
        val originales = CalculadoraDirectaEngine.curvasDisponibles
        val vid = originales.first { it.id == "vid_mesa" }
        listOf(
            CultivoM3(vid),
            CultivoM3(originales.first { it.id == "palto_hass" }),
            CultivoM3(originales.first { it.id == "cerezo_exportacion" }),
            CultivoM3(vid.copy(nombre = "Cítricos"), esDemo = true),
            CultivoM3(vid.copy(nombre = "Vid Vinífera"), esDemo = true),
            CultivoM3(vid.copy(nombre = "Nogal"), esDemo = true),
            CultivoM3(vid.copy(nombre = "Kiwi"), esDemo = true),
            CultivoM3(vid.copy(nombre = "Avellano Europeo"), esDemo = true)
        )
    }

    val receta = remember {
        listOf(
            MaterialM3(CatalogoFertilizantes.buscarPorId("p_map"), 83.0, 1),
            MaterialM3(CatalogoFertilizantes.buscarPorId("mg_sulfato"), 375.0, 1),
            MaterialM3(CatalogoFertilizantes.buscarPorId("k_nitrato"), 667.0, 1),
            MaterialM3(CatalogoFertilizantes.buscarPorId("n_smartblue"), 70.0, 1),
            MaterialM3(CatalogoFertilizantes.buscarPorId("ca_nitrato"), 444.0, 2)
        )
    }

    var cultivo by remember { mutableStateOf(curvas.first()) }
    var etapas by remember { mutableStateOf(etapasDeM3(cultivo.curva)) }
    var totales by remember { mutableStateOf(listOf("200", "50", "300", "120")) }
    var etapaRiego by remember { mutableIntStateOf(0) }
    var cuartel by remember { mutableStateOf("Cuartel 1") }
    var hectareas by remember { mutableStateOf("5,0") }
    var caudal by remember { mutableStateOf("13,3") }
    var venturi by remember { mutableStateOf("100") }
    var ceBase by remember { mutableStateOf("0,80") }
    var phBase by remember { mutableStateOf("7,5") }
    var capacidades by remember { mutableStateOf(listOf("1000", "1000")) }
    var concentraciones by remember { mutableStateOf(listOf("15", "15")) }
    var verSacos by remember { mutableStateOf(false) }
    var historial by remember { mutableStateOf(emptyList<PlanM3>()) }

    val porcentajesValidos = NutrientesM3.indices.all { nutriente ->
        abs(etapas.sumOf { numeroM3(it.porcentajes[nutriente]) } - 100.0) < 0.01
    }
    val semanasTotales = etapas.sumOf { numeroM3(it.semanas).toInt() }
    val riegosTotales = etapas.sumOf {
        numeroM3(it.semanas).toInt() * numeroM3(it.riegos).toInt()
    }

    val etapaElegida = etapas[etapaRiego]
    val semanasElegidas = numeroM3(etapaElegida.semanas)
    val area = numeroM3(hectareas)
    val cantidadPorMaterial = receta.map { material ->
        val indice = NutrientesM3.indexOf(material.producto.nutrienteObjetivo)
        val fraccion = if (indice >= 0) {
            numeroM3(etapaElegida.porcentajes[indice]) / 100.0
        } else {
            CalculadoraDirectaEngine.obtenerProporcionesSugeridas(
                cultivo.curva, material.producto
            ).getOrElse(etapaRiego) { 0.25 }
        }
        material to (material.dosisTotalKgHa * fraccion * area)
    }
    val kgTanque1 = cantidadPorMaterial.filter { it.first.tanque == 1 }.sumOf { it.second }
    val kgTanque2 = cantidadPorMaterial.filter { it.first.tanque == 2 }.sumOf { it.second }
    val puedeGuardar = porcentajesValidos && etapas.all {
        numeroM3(it.semanas) > 0 && numeroM3(it.riegos) > 0 &&
                it.porcentajes.all { p -> numeroM3(p) <= 100.0 }
    } && area > 0 && numeroM3(caudal) > 0 && numeroM3(venturi) > 0 &&
            concentraciones.all { numeroM3(it) in 0.01..20.0 } &&
            capacidades.all { numeroM3(it) > 0 }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {


        SeccionM3("1. Distribución Fenológica Semanal por Especie") {
            Text("Curvas por etapas y aportes nutricionales en kg/ha.", fontSize = 12.sp)
            SelectorM3(
                "Curva sugerida para", cultivo.curva.nombre,
                curvas.map { it.curva.nombre }
            ) { indice ->
                cultivo = curvas[indice]
                etapas = etapasDeM3(cultivo.curva)
                etapaRiego = 0
            }
            if (cultivo.esDemo) {
                Text(
                    "Esta especie utiliza provisionalmente la curva de Vid de Mesa. " +
                            "Faltan sus datos agronómicos específicos.",
                    fontSize = 11.sp, color = Color(0xFF9A6700)
                )
            }
            Text("Aporte nutricional total (kg/ha)", fontWeight = FontWeight.Bold, color = AzulM3)
            NutrientesM3.indices.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { i ->
                        Box(Modifier.weight(1f)) {
                            CampoM3(NutrientesM3[i].simbolo, totales[i]) { texto ->
                                totales = totales.toMutableList().also { it[i] = texto }
                            }
                        }
                    }
                }
            }
            etapas.forEachIndexed { indice, etapa ->
                Card(colors = CardDefaults.cardColors(containerColor = FondoM3)) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(etapa.nombre, fontWeight = FontWeight.Bold, color = AzulM3)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f)) {
                                CampoM3("Semanas", etapa.semanas) { texto ->
                                    etapas = etapas.toMutableList().also {
                                        it[indice] = etapa.copy(semanas = texto)
                                    }
                                }
                            }
                            Box(Modifier.weight(1f)) {
                                CampoM3("Riegos/sem.", etapa.riegos) { texto ->
                                    etapas = etapas.toMutableList().also {
                                        it[indice] = etapa.copy(riegos = texto)
                                    }
                                }
                            }
                        }
                        NutrientesM3.forEachIndexed { n, nutriente ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(Modifier.weight(1f)) {
                                    CampoM3("${nutriente.simbolo} (%)", etapa.porcentajes[n]) { texto ->
                                        val nuevos = etapa.porcentajes.toMutableList()
                                        nuevos[n] = texto
                                        etapas = etapas.toMutableList().also {
                                            it[indice] = etapa.copy(porcentajes = nuevos)
                                        }
                                    }
                                }
                                Text(
                                    "${formatoM3(numeroM3(totales[n]) * numeroM3(etapa.porcentajes[n]) / 100.0)} kg/ha",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeM3
                                )
                            }
                        }
                    }
                }
            }
            Text(
                "TOTALES: $semanasTotales semanas · $riegosTotales riegos",
                fontWeight = FontWeight.Bold, color = VerdeM3
            )
            NutrientesM3.forEachIndexed { n, nutriente ->
                val suma = etapas.sumOf { numeroM3(it.porcentajes[n]) }
                Text("${nutriente.simbolo}: ${formatoM3(suma)}% (objetivo: 100%)", fontSize = 12.sp)
            }
            if (!porcentajesValidos) {
                Text(
                    "Revisa los porcentajes: cada nutriente debe sumar 100% para guardar.",
                    color = Color(0xFFB3261E), fontSize = 12.sp
                )
            }
        }

        SeccionM3("2. Sistema de Fertirriego Cuantitativo (2 estanques)") {
            CampoTextoM3("Cuartel", cuartel) { cuartel = it }
            CampoM3("Superficie (ha)", hectareas) { hectareas = it }
            SelectorM3(
                "Etapa fenológica", etapaElegida.nombre, etapas.map { it.nombre }
            ) { etapaRiego = it }

            Text("Parámetros del sistema de riego", fontWeight = FontWeight.Bold, color = AzulM3)
            CampoM3("Caudal del sector (m³/h)", caudal) { caudal = it }
            CampoM3("Tasa de inyección Venturi (L/h)", venturi) { venturi = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    CampoM3("CE base (dS/m)", ceBase) { ceBase = it }
                }
                Box(Modifier.weight(1f)) {
                    CampoM3("pH base", phBase) { phBase = it }
                }
            }
            val razon = if (numeroM3(venturi) > 0) {
                (numeroM3(caudal) * 1000.0) / numeroM3(venturi)
            } else 0.0
            Text(
                "Dilución geométrica aproximada: 1:${formatoM3(razon)} " +
                        "(caudal en L/h dividido por inyección en L/h)",
                fontSize = 12.sp, color = VerdeM3
            )


            listOf(kgTanque1, kgTanque2).forEachIndexed { indice, kgCuartel ->
                val tanque = indice + 1
                val porcentaje = numeroM3(concentraciones[indice])
                val capacidad = numeroM3(capacidades[indice])
                val litrosTotales = if (porcentaje > 0) kgCuartel / (porcentaje / 100.0) else 0.0
                val litrosSemanalesPorHa = if (semanasElegidas > 0 && area > 0) {
                    litrosTotales / semanasElegidas / area
                } else 0.0
                Card(colors = CardDefaults.cardColors(containerColor = FondoM3)) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text("TANQUE $tanque", fontWeight = FontWeight.ExtraBold, color = VerdeM3)
                        SelectorM3(
                            "Capacidad del estanque", "${capacidades[indice]} L",
                            listOf("500 L", "1000 L", "2000 L", "5000 L")
                        ) { opcion ->
                            val valores = listOf("500", "1000", "2000", "5000")
                            capacidades = capacidades.toMutableList().also { it[indice] = valores[opcion] }
                        }
                        CampoM3("Concentración de mezcla (% p/v, máximo 20)", concentraciones[indice]) { texto ->
                            concentraciones = concentraciones.toMutableList().also { it[indice] = texto }
                        }
                        Text("Fertilizantes de la etapa: ${formatoM3(kgCuartel)} kg/cuartel", fontWeight = FontWeight.Bold)
                        Text("Volumen estimado de solución: ${formatoM3(litrosTotales)} L/cuartel", fontSize = 12.sp)
                        Text("Inyección semanal: ${formatoM3(litrosSemanalesPorHa)} L/sem/ha", fontSize = 12.sp)
                        Text("Inyección diaria: ${formatoM3(litrosSemanalesPorHa / 7.0)} L/día/ha", fontSize = 12.sp)
                        Text(
                            "Estanques estimados: ${formatoM3(if (capacidad > 0) litrosTotales / capacidad else 0.0)} para el cuartel",
                            fontSize = 12.sp
                        )
                    }
                }
            }

        }

        SeccionM3("3. Desglose y planificación") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Mostrar en sacos de 25 kg", modifier = Modifier.weight(1f), fontSize = 13.sp)
                Switch(checked = verSacos, onCheckedChange = { verSacos = it })
            }
            (1..2).forEach { tanque ->
                Text("Tanque $tanque · ${etapaElegida.nombre}", fontWeight = FontWeight.Bold, color = AzulM3)
                cantidadPorMaterial.filter { it.first.tanque == tanque }.forEach { (material, kg) ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            material.producto.nombreComercialCorto,
                            modifier = Modifier.weight(1f), fontSize = 12.sp
                        )
                        Text(
                            if (verSacos) "${formatoM3(kg / 25.0)} sacos"
                            else "${formatoM3(kg)} kg",
                            fontWeight = FontWeight.Bold, color = VerdeM3, fontSize = 12.sp
                        )
                    }
                    HorizontalDivider(color = Color(0xFFE3EEEE))
                }
            }
            Button(
                onClick = {
                    val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL"))
                        .format(Date())
                    historial = listOf(
                        PlanM3(
                            fecha, cuartel, cultivo.curva.nombre,
                            etapaElegida.nombre, kgTanque1, kgTanque2
                        )
                    ) + historial
                },
                enabled = puedeGuardar && cuartel.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VerdeM3)
            ) {
                Text("Agregar al historial temporal")
            }
            Text(
                "Historial temporal de esta pantalla (aún no se guarda en la base de datos).",
                fontSize = 11.sp, color = Color.Gray
            )
            if (historial.isEmpty()) {
                Text("Todavía no hay planificaciones registradas.", fontSize = 12.sp)
            }
            historial.forEach { plan ->
                Card(colors = CardDefaults.cardColors(containerColor = FondoM3)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${plan.fecha} · ${plan.cuartel}", fontWeight = FontWeight.Bold, color = AzulM3)
                        Text("${plan.cultivo} · ${plan.etapa}", fontSize = 12.sp)
                        Text("Tanque 1: ${formatoM3(plan.kilosTanque1)} kg", fontSize = 12.sp)
                        Text("Tanque 2: ${formatoM3(plan.kilosTanque2)} kg", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionM3(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(titulo, fontWeight = FontWeight.ExtraBold, color = AzulM3, fontSize = 15.sp)
                contenido()
            }
        )
    }
}

@Composable
private fun CampoM3(etiqueta: String, valor: String, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun CampoTextoM3(etiqueta: String, valor: String, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun SelectorM3(
    etiqueta: String,
    elegido: String,
    opciones: List<String>,
    onElegir: (Int) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Column {
        Text(etiqueta, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AzulM3)
        Box {
            OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth()) {
                Text(elegido, modifier = Modifier.weight(1f), fontSize = 12.sp)
                Text("  ▾")
            }
            DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                opciones.forEachIndexed { indice, opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion, fontSize = 13.sp) },
                        onClick = {
                            expandido = false
                            onElegir(indice)
                        }
                    )
                }
            }
        }
    }
}
