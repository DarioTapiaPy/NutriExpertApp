package com.nutriexpert.app.data.repository

import android.content.Context
import com.nutriexpert.app.data.model.ProductoCatalogo

/** Lectura local del archivo proporcionado: 11 columnas separadas por punto y coma. */
class CatalogoRepository(private val context: Context) {
    fun obtenerProductos(): List<ProductoCatalogo> {
        return context.assets.open("nutriexpert_catalogo_fertilizantes.csv")
            .bufferedReader(Charsets.UTF_8).use { lector ->
                val encabezadoEsperado = listOf(
                    "Producto", "Solubilidad (g/L)", "pH (sol 1%)", "CE 1g/L (dS/m)",
                    "Grupo", "N%", "P2O5%", "K2O%", "S%", "CaO%", "MgO%"
                )
                val encabezado = lector.readLine()
                    ?.removePrefix("\uFEFF")
                    ?.split(';')
                    ?: throw IllegalArgumentException("El catálogo CSV está vacío")

                require(encabezado == encabezadoEsperado) {
                    "Las columnas del catálogo no coinciden con el CSV proporcionado"
                }

                lector.lineSequence().filter { it.isNotBlank() }.mapIndexed { indice, linea ->
                    val campos = linea.split(';')
                    require(campos.size == encabezadoEsperado.size) {
                        "La fila ${indice + 2} del catálogo debe tener 11 columnas"
                    }
                    ProductoCatalogo(
                        producto = campos[0],
                        solubilidad = campos[1],
                        phSolucion = campos[2],
                        conductividad = campos[3],
                        grupo = campos[4],
                        nitrogeno = campos[5],
                        fosforo = campos[6],
                        potasio = campos[7],
                        azufre = campos[8],
                        calcio = campos[9],
                        magnesio = campos[10]
                    )
                }.toList()
            }
    }
}
