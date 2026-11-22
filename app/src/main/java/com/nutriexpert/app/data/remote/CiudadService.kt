
package com.nutriexpert.app.data.remote

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class CiudadService(
    private val context: Context
) {

    suspend fun obtenerCiudad(
        latitud: Double,
        longitud: Double
    ): String? {

        if (!Geocoder.isPresent()) {
            return null
        }

        return try {
            val geocoder = Geocoder(
                context,
                Locale("es", "CL")
            )

            val direcciones = withTimeoutOrNull(5000L) {

                if (Build.VERSION.SDK_INT >= 33) {

                    suspendCancellableCoroutine<List<Address>> {
                            continuation ->

                        geocoder.getFromLocation(
                            latitud,
                            longitud,
                            1,
                            object : Geocoder.GeocodeListener {

                                override fun onGeocode(
                                    addresses: List<Address>
                                ) {
                                    if (continuation.isActive) {
                                        continuation.resume(addresses)
                                    }
                                }

                                override fun onError(
                                    errorMessage: String?
                                ) {
                                    if (continuation.isActive) {
                                        continuation.resume(emptyList())
                                    }
                                }
                            }
                        )
                    }

                } else {

                    @Suppress("DEPRECATION")
                    withContext(Dispatchers.IO) {
                        geocoder.getFromLocation(
                            latitud,
                            longitud,
                            1
                        ) ?: emptyList()
                    }
                }
            }

            val direccion = direcciones?.firstOrNull()

            direccion?.locality
                ?: direccion?.subAdminArea
                ?: direccion?.adminArea

        } catch (e: Exception) {
            null
        }
    }
}
