
package com.nutriexpert.app.ui.views

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutriexpert.app.R
import com.nutriexpert.app.data.remote.CiudadService
import com.nutriexpert.app.data.remote.ClimaApiService
import com.nutriexpert.app.data.remote.DatosClima
import com.nutriexpert.app.data.remote.UbicacionService
import com.nutriexpert.app.ui.viewmodel.AppViewModelProvider
import com.nutriexpert.app.ui.viewmodel.InicioViewModel
import kotlinx.coroutines.CancellationException

// =============================================
// COLORES NUTRIEXPERT
// =============================================

private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF367A2F)
private val VerdeMenu = Color(0xFF103F42)
private val FondoNutri = Color(0xFFF8FAF7)
private val FondoBoton = Color(0xFFE9F0F4)

// =============================================
// INTERPRETACION DEL ESTADO METEOROLOGICO
// CODIGOS WMO DEVUELTOS POR OPEN-METEO
// =============================================

private fun obtenerIconoClima(
    codigo: Int,
    esDeDia: Boolean
): String {

    return when (codigo) {

        0 -> if (esDeDia) "☀️" else "🌙"

        1 -> if (esDeDia) "🌤️" else "🌙"

        2 -> if (esDeDia) "⛅" else "🌥️"

        3 -> "☁️"

        45, 48 -> "🌫️"

        51, 53, 55, 56, 57 -> "🌦️"

        61, 63, 65, 66, 67 -> "🌧️"

        71, 73, 75, 77, 85, 86 -> "❄️"

        80, 81, 82 -> "🌧️"

        95, 96, 99 -> "⛈️"

        else -> "🌤️"
    }
}

private fun obtenerDescripcionClima(
    codigo: Int
): String {

    return when (codigo) {
        0 -> "Cielo despejado"
        1 -> "Mayormente despejado"
        2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        51, 53, 55, 56, 57 -> "Llovizna"
        61, 63, 65, 66, 67 -> "Lluvia"
        71, 73, 75, 77, 85, 86 -> "Nieve"
        80, 81, 82 -> "Chubascos"
        95, 96, 99 -> "Tormenta eléctrica"
        else -> "Estado meteorológico"
    }
}

// =============================================
// MODULOS ORIGINALES
// =============================================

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

// =============================================
// PANTALLA PRINCIPAL
// =============================================

@Composable
fun InicioScreen(
    onSesionCerrada: () -> Unit,
    onAbrirCatalogo: () -> Unit,
    onAbrirCalculoInverso: () -> Unit = {},
    onAbrirCalculadoraDirecta: () -> Unit = {},
    onAbrirDistribucionFenologica: () -> Unit = {},
    onAbrirPredios: () -> Unit = {},
    viewModel: InicioViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {

    val email by viewModel.emailActual
        .collectAsStateWithLifecycle()
    val modoDemo by viewModel.modoDemostracion
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // =============================================
    // CONSENTIMIENTO PERSISTENTE
    // =============================================

    val preferencias = remember(context) {
        context.getSharedPreferences(
            "preferencias_clima",
            Context.MODE_PRIVATE
        )
    }

    var decisionClima by remember {
        mutableStateOf(
            preferencias.getString(
                "decision_clima",
                null
            )
        )
    }

    var mostrarDialogoClima by rememberSaveable {
        mutableStateOf(decisionClima == null)
    }

    fun permisoAproximado(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun permisoPreciso(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun tieneUbicacion(): Boolean {
        return permisoAproximado() || permisoPreciso()
    }

    var permisoDisponible by remember {
        mutableStateOf(tieneUbicacion())
    }

    var gpsAutorizado by remember {
        mutableStateOf(permisoPreciso())
    }

    fun actualizarPermisos() {
        permisoDisponible = tieneUbicacion()
        gpsAutorizado = permisoPreciso()
    }

    fun guardarDecision(aceptado: Boolean) {

        val decision = if (aceptado) {
            "aceptado"
        } else {
            "rechazado"
        }

        preferencias.edit()
            .putString("decision_clima", decision)
            .apply()

        decisionClima = decision
        actualizarPermisos()
    }

    val climaAutorizado =
        decisionClima == "aceptado" && permisoDisponible

    // COMPROBAR PERMISOS AL VOLVER A LA APP
    DisposableEffect(lifecycleOwner) {

        val observador = LifecycleEventObserver {
                _, evento ->

            if (evento == Lifecycle.Event.ON_RESUME) {
                actualizarPermisos()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observador)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(
                observador
            )
        }
    }

    // =============================================
    // ESTADOS DE LA CONSULTA METEOROLOGICA
    // =============================================

    var datosClima by remember {
        mutableStateOf<DatosClima?>(null)
    }

    var ciudadClima by remember {
        mutableStateOf<String?>(null)
    }

    var cargandoClima by remember {
        mutableStateOf(false)
    }

    var errorClima by remember {
        mutableStateOf<String?>(null)
    }

    var numeroConsulta by remember {
        mutableIntStateOf(0)
    }

    // =============================================
    // PERMISOS DE UBICACION
    // =============================================

    val solicitarPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->

        val aproximado =
            permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        val preciso =
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true

        if (aproximado || preciso || tieneUbicacion()) {

            guardarDecision(true)
            numeroConsulta++

        } else {

            actualizarPermisos()
        }
    }

    // =============================================
    // UBICACION Y CONSULTA OPEN-METEO
    // =============================================

    LaunchedEffect(
        climaAutorizado,
        gpsAutorizado,
        numeroConsulta
    ) {

        if (climaAutorizado) {

            cargandoClima = true
            datosClima = null
            ciudadClima = null
            errorClima = null

            try {

                val ubicacion = UbicacionService(context)
                    .obtenerUbicacion()

                if (ubicacion != null) {

                    // TEMPERATURA, HUMEDAD,
                    // CODIGO METEOROLOGICO Y DIA/NOCHE
                    datosClima = ClimaApiService()
                        .obtenerClima(
                            latitud = ubicacion.latitude,
                            longitud = ubicacion.longitude
                        )

                    // NOMBRE DE LA LOCALIDAD
                    ciudadClima = CiudadService(context)
                        .obtenerCiudad(
                            latitud = ubicacion.latitude,
                            longitud = ubicacion.longitude
                        )

                } else {

                    errorClima =
                        "No fue posible obtener tu ubicación. " +
                                "Comprueba que esté activada."
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: SecurityException) {

                errorClima =
                    "No hay permisos suficientes de ubicación."

            } catch (e: Exception) {

                errorClima =
                    "No fue posible consultar el clima. " +
                            "Comprueba tu conexión a Internet."

            } finally {

                cargandoClima = false
            }

        } else {

            datosClima = null
            ciudadClima = null
            errorClima = null
            cargandoClima = false
        }
    }

    // =============================================
    // DIALOGO DE CONSENTIMIENTO
    // =============================================

    if (mostrarDialogoClima) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogoClima = false
                guardarDecision(false)
            },

            icon = {
                Text(
                    text = "🌤️",
                    fontSize = 32.sp
                )
            },

            title = {
                Text(
                    text = "¿Activar información del clima?",
                    color = AzulNutri,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },

            text = {
                Text(
                    text = "NutriExpert puede utilizar tu " +
                            "ubicación para consultar la " +
                            "temperatura, humedad y condiciones " +
                            "meteorológicas de tu zona.\n\n" +
                            "Android te permitirá elegir " +
                            "ubicación aproximada o precisa.\n\n" +
                            "Esta función es opcional.",
                    textAlign = TextAlign.Center
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        mostrarDialogoClima = false

                        if (permisoPreciso()) {

                            guardarDecision(true)
                            numeroConsulta++

                        } else {

                            solicitarPermisos.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    }
                ) {

                    Text(
                        text = "Aceptar",
                        color = VerdeNutri,
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarDialogoClima = false
                        guardarDecision(false)
                    }
                ) {

                    Text(
                        text = "Ahora no",
                        color = AzulNutri
                    )
                }
            },

            containerColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // =============================================
    // PANTALLA PRINCIPAL NUTRIEXPERT
    // =============================================

    Scaffold(
        containerColor = FondoNutri
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(
                    rememberScrollState()
                )
        ) {

            // =====================================
            // ENCABEZADO ORIGINAL
            // =====================================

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
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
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

            if (modoDemo) {
                Text(
                    text = "MODO DEMOSTRACIÓN · Datos locales. Sin autenticación AWS.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEAF2EC))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    color = VerdeNutri,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }

            // =====================================
            // CONTENIDO PRINCIPAL
            // =====================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 45.dp
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(20.dp)
            ) {

                // TITULO DEL PROGRAMA
                Text(
                    text = "Programa Nutricional, Fertirriego & Programación de Riegos",
                    color = AzulNutri,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // =====================================
                // TARJETA DEL CLIMA
                // =====================================

                if (climaAutorizado) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            // =================================
                            // ICONO DINAMICO Y CIUDAD
                            // =================================

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                val climaActual = datosClima

                                val icono = if (climaActual != null) {
                                    obtenerIconoClima(
                                        climaActual.codigoClima,
                                        climaActual.esDeDia
                                    )
                                } else {
                                    "🌤️"
                                }

                                val descripcion =
                                    climaActual?.let {
                                        obtenerDescripcionClima(
                                            it.codigoClima
                                        )
                                    } ?: "Clima actual"

                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = icono,
                                        fontSize = 18.sp,
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                    )

                                    Text(
                                        text = "Clima actual",
                                        color = AzulNutri,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                if (!ciudadClima.isNullOrBlank()) {

                                    Spacer(
                                        modifier = Modifier.width(6.dp)
                                    )

                                    Text(
                                        text = "📍 $ciudadClima",
                                        color = VerdeNutri,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.End,
                                        maxLines = 1
                                    )
                                }

                                // DESCRIPCION DISPONIBLE
                                // PARA FUTURAS MEJORAS
                            }

                            HorizontalDivider(
                                color = Color(0xFFDDE5E5)
                            )

                            // =================================
                            // ESTADO DE CARGA
                            // =================================

                            if (cargandoClima) {

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically,
                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = VerdeNutri,
                                        strokeWidth = 3.dp
                                    )

                                    Text(
                                        text = "Consultando el clima...",
                                        color = AzulNutri,
                                        fontSize = 13.sp
                                    )
                                }

                            } else if (datosClima != null) {

                                // =================================
                                // TEMPERATURA Y HUMEDAD
                                // =================================

                                val clima = datosClima!!

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceEvenly,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    // TEMPERATURA
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment =
                                            Alignment.CenterHorizontally,
                                        verticalArrangement =
                                            Arrangement.spacedBy(6.dp)
                                    ) {

                                        Text(
                                            text = "🌡️ Temperatura",
                                            fontSize = 12.sp,
                                            color = Color.DarkGray,
                                            textAlign = TextAlign.Center
                                        )

                                        Text(
                                            text = "${clima.temperatura} °C",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AzulNutri,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    // HUMEDAD
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment =
                                            Alignment.CenterHorizontally,
                                        verticalArrangement =
                                            Arrangement.spacedBy(6.dp)
                                    ) {

                                        Text(
                                            text = "💧 Humedad",
                                            fontSize = 12.sp,
                                            color = Color.DarkGray,
                                            textAlign = TextAlign.Center
                                        )

                                        Text(
                                            text = "${clima.humedad} %",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VerdeNutri,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                            } else {

                                Text(
                                    text = errorClima
                                        ?: "Información meteorológica no disponible",
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }

                            // =================================
                            // FUENTE Y RECARGA
                            // EN UNA MISMA FILA
                            // =================================

                            if (!cargandoClima) {

                                HorizontalDivider(
                                    color = Color(0xFFDDE5E5)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "Datos meteorológicos: Open-Meteo",
                                        modifier = Modifier.weight(1f),
                                        color = Color.Gray,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp
                                    )

                                    Spacer(
                                        modifier = Modifier.width(8.dp)
                                    )

                                    OutlinedButton(
                                        onClick = {
                                            numeroConsulta++
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(
                                            horizontal = 12.dp,
                                            vertical = 4.dp
                                        )
                                    ) {

                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )

                                        Spacer(
                                            modifier = Modifier.width(5.dp)
                                        )

                                        Text(
                                            text = "Actualizar",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // =====================================
                // ACTIVAR CLIMA SI NO FUE ACEPTADO
                // =====================================

                if (decisionClima != "aceptado") {

                    TextButton(
                        onClick = {
                            mostrarDialogoClima = true
                        }
                    ) {

                        Text(
                            text = "🌤️ Activar información del clima",
                            color = VerdeNutri,
                            fontSize = 12.sp
                        )
                    }
                }

                // =====================================
                // PERMISO DE UBICACION REVOCADO
                // =====================================

                if (
                    decisionClima == "aceptado" &&
                    !permisoDisponible
                ) {

                    Text(
                        text = "El permiso de ubicación no está activo.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    TextButton(
                        onClick = {

                            solicitarPermisos.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    ) {

                        Text(
                            text = "Solicitar permiso de ubicación",
                            color = AzulNutri
                        )
                    }
                }

                // =====================================
                // CUATRO MODULOS ORIGINALES
                // =====================================

                Modulo.entries
                    .toList()
                    .chunked(2)
                    .forEach { fila ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(14.dp)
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

                // MÓDULO 5: PREDIOS (offline con Room, no requiere AWS)
                Button(
                    onClick = onAbrirPredios,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 78.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FondoBoton,
                        contentColor = AzulNutri
                    )
                ) {
                    Icon(Icons.Filled.Grass, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("5. Mis predios", fontWeight = FontWeight.Bold)
                        Text("Crear y administrar predios sin conexión", fontSize = 12.sp)
                    }
                }

                // =====================================
                // INFORMACION DEL USUARIO
                // =====================================

                Spacer(
                    modifier = Modifier.height(180.dp)
                )

                Text(
                    text = "Sesión iniciada como: ${email.orEmpty()}",
                    color = AzulNutri,
                    fontSize = 12.sp
                )

                // =====================================
                // CERRAR SESION
                // =====================================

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

// =============================================
// BOTONES ORIGINALES DEL MENU
// =============================================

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
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
