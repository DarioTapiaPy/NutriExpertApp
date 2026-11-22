
package com.nutriexpert.app.data.remote

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class UbicacionService(
    private val context: Context
) {

    private val locationManager =
        context.getSystemService(
            Context.LOCATION_SERVICE
        ) as LocationManager

    // VERIFICAR PERMISO APROXIMADO
    private fun tienePermisoAproximado(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // VERIFICAR PERMISO PRECISO
    private fun tienePermisoPreciso(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // VERIFICAR SI UN PROVEEDOR ESTA ACTIVADO
    private fun proveedorDisponible(
        proveedor: String
    ): Boolean {
        return try {
            locationManager.isProviderEnabled(proveedor)
        } catch (e: Exception) {
            false
        }
    }

    // OBTENER UNA UBICACION ACTUAL
    private suspend fun obtenerUbicacionActual(
        proveedor: String
    ): Location? {

        return try {

            withTimeoutOrNull(12000L) {

                suspendCancellableCoroutine { continuation ->

                    val cancelacion = CancellationSignal()

                    continuation.invokeOnCancellation {
                        cancelacion.cancel()
                    }

                    LocationManagerCompat.getCurrentLocation(
                        locationManager,
                        proveedor,
                        cancelacion,
                        ContextCompat.getMainExecutor(context)
                    ) { ubicacion ->

                        if (continuation.isActive) {
                            continuation.resume(ubicacion)
                        }
                    }
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            null
        }
    }

    // RECUPERAR UNA UBICACION RECIENTE
    private fun obtenerUltimaUbicacion(
        proveedor: String
    ): Location? {

        return try {

            val ubicacion =
                locationManager.getLastKnownLocation(proveedor)
                    ?: return null

            // ACEPTAR SOLO UBICACIONES DE HASTA 10 MINUTOS
            val antiguedad =
                SystemClock.elapsedRealtimeNanos() -
                        ubicacion.elapsedRealtimeNanos

            val maximo =
                10L * 60L * 1_000_000_000L

            if (antiguedad >= 0L && antiguedad <= maximo) {
                ubicacion
            } else {
                null
            }

        } catch (e: SecurityException) {
            null

        } catch (e: Exception) {
            null
        }
    }

    // ============================================
    // METODO PRINCIPAL DE UBICACION
    // ============================================

    suspend fun obtenerUbicacion(): Location? {

        val permisoPreciso = tienePermisoPreciso()
        val permisoAproximado =
            tienePermisoAproximado() || permisoPreciso

        // SIN PERMISO NO SE CONSULTA LA UBICACION
        if (!permisoAproximado) {
            return null
        }

        val redDisponible = proveedorDisponible(
            LocationManager.NETWORK_PROVIDER
        )

        val gpsDisponible =
            permisoPreciso && proveedorDisponible(
                LocationManager.GPS_PROVIDER
            )

        // 1. INTENTAR UBICACION DE RED
        if (redDisponible) {

            val ubicacionRed = obtenerUbicacionActual(
                LocationManager.NETWORK_PROVIDER
            )

            if (ubicacionRed != null) {
                return ubicacionRed
            }
        }

        // 2. INTENTAR GPS SI HAY PERMISO PRECISO
        if (gpsDisponible) {

            val ubicacionGps = obtenerUbicacionActual(
                LocationManager.GPS_PROVIDER
            )

            if (ubicacionGps != null) {
                return ubicacionGps
            }
        }

        // 3. BUSCAR UNA UBICACION RECIENTE EN RED
        if (redDisponible) {

            val ultimaRed = obtenerUltimaUbicacion(
                LocationManager.NETWORK_PROVIDER
            )

            if (ultimaRed != null) {
                return ultimaRed
            }
        }

        // 4. BUSCAR UNA UBICACION GPS RECIENTE
        if (gpsDisponible) {

            val ultimoGps = obtenerUltimaUbicacion(
                LocationManager.GPS_PROVIDER
            )

            if (ultimoGps != null) {
                return ultimoGps
            }
        }

        // NO SE CONSIGUIO UBICACION
        return null
    }
}
