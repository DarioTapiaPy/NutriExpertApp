package com.nutriexpert.app.data.model

/** Una fila del CSV entregado por NutriExpert. Valores conservados tal como aparecen. */
data class ProductoCatalogo(
    val producto: String,
    val solubilidad: String,
    val phSolucion: String,
    val conductividad: String,
    val grupo: String,
    val nitrogeno: String,
    val fosforo: String,
    val potasio: String,
    val azufre: String,
    val calcio: String,
    val magnesio: String
)
