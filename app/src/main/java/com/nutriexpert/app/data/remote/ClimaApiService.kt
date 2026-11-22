
package com.nutriexpert.app.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// DATOS DEVUELTOS POR OPEN-METEO
data class DatosClima(
    val temperatura: Double,
    val humedad: Int,
    val codigoClima: Int,
    val esDeDia: Boolean
)

class ClimaApiService {

    suspend fun obtenerClima(
        latitud: Double,
        longitud: Double
    ): DatosClima = withContext(Dispatchers.IO) {

        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$latitud" +
                    "&longitude=$longitud" +
                    "&current=temperature_2m," +
                    "relative_humidity_2m,weather_code,is_day" +
                    "&timezone=auto"
        )

        val conexion =
            url.openConnection() as HttpURLConnection

        try {
            conexion.requestMethod = "GET"
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000

            if (conexion.responseCode !=
                HttpURLConnection.HTTP_OK
            ) {
                throw Exception(
                    "Error HTTP: ${conexion.responseCode}"
                )
            }

            val respuesta = conexion.inputStream
                .bufferedReader()
                .use { it.readText() }

            val actual = JSONObject(respuesta)
                .getJSONObject("current")

            DatosClima(
                temperatura = actual.getDouble(
                    "temperature_2m"
                ),
                humedad = actual.getInt(
                    "relative_humidity_2m"
                ),
                codigoClima = actual.getInt(
                    "weather_code"
                ),
                esDeDia = actual.getInt(
                    "is_day"
                ) == 1
            )

        } finally {
            conexion.disconnect()
        }
    }
}
