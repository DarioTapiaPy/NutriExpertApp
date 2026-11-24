package com.nutriexpert.app.domain

/** Validaciones sin dependencias de Android, comprobables con JUnit. */
object ValidacionPredio {
    val cultivos = listOf("Palto", "Cítricos", "Tomate", "Vid", "Otro")
    val etapas = listOf("Vegetativo", "Floración", "Cuaja", "Engorde", "Maduración", "Otro")

    data class Errores(
        val nombre: String? = null,
        val sector: String? = null,
        val cultivo: String? = null,
        val etapa: String? = null,
        val superficie: String? = null
    ) {
        val esValido: Boolean
            get() = nombre == null && sector == null && cultivo == null &&
                etapa == null && superficie == null
    }

    fun superficieHa(texto: String): Double? {
        val normalizado = texto.trim().replace(',', '.')
        if (!Regex("\\d{1,6}([.]\\d{1,2})?").matches(normalizado)) return null
        return normalizado.toDoubleOrNull()?.takeIf { it > 0.0 && it <= 100_000.0 }
    }

    fun validar(
        nombre: String, sector: String, cultivo: String,
        etapa: String, superficie: String
    ): Errores = Errores(
        nombre = when {
            nombre.trim().length < 2 -> "Ingresa un nombre de al menos 2 caracteres"
            nombre.trim().length > 80 -> "Máximo 80 caracteres"
            else -> null
        },
        sector = if (sector.trim().length > 80) "Máximo 80 caracteres" else null,
        cultivo = if (cultivo !in cultivos) "Selecciona un cultivo" else null,
        etapa = if (etapa !in etapas) "Selecciona una etapa" else null,
        superficie = if (superficieHa(superficie) == null)
            "Indica hectáreas válidas (0,01 a 100.000)" else null
    )
}
