
package com.nutriexpert.app.data.remote

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UsuarioApiService {

    suspend fun registrar(
        nombre: String,
        correo: String,
        password: String
    ): Boolean = withContext(Dispatchers.IO) {

        val conexion = URL(
            "${NutriApiConfig.BASE_URL}/api/v1/usuarios/registro"
        ).openConnection() as HttpURLConnection

        try {
            conexion.requestMethod = "POST"
            conexion.setRequestProperty(
                "Content-Type",
                "application/json; charset=UTF-8"
            )
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000
            conexion.doOutput = true

            val json = JSONObject().apply {
                put("nombre", nombre)
                put("correo", correo)
                put("password", password)
            }

            conexion.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            conexion.responseCode == HttpURLConnection.HTTP_CREATED
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun login(
        correo: String,
        password: String
    ): String? = withContext(Dispatchers.IO) {

        val conexion = URL(
            "${NutriApiConfig.BASE_URL}/api/v1/usuarios/login"
        ).openConnection() as HttpURLConnection

        try {
            conexion.requestMethod = "POST"
            conexion.setRequestProperty(
                "Content-Type",
                "application/json; charset=UTF-8"
            )
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000
            conexion.doOutput = true

            val json = JSONObject().apply {
                put("correo", correo)
                put("password", password)
            }

            conexion.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            if (conexion.responseCode == HttpURLConnection.HTTP_OK) {
                val respuesta = conexion.inputStream.bufferedReader().use {
                    it.readText()
                }
                JSONObject(respuesta).getString("token")
            } else {
                null
            }
        } finally {
            conexion.disconnect()
        }
    }
}
