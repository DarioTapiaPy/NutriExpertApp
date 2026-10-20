package com.nutriexpert.app.data.model

data class DosisCalculadaItem(
    val fertilizanteNombre: String,
    val dosisCalculadaKgHa: Double,
    val aportePrincipal: String,
    val aporteSecundario: String,
    val aporteTotalCubierto: String,
    val esFuentePrincipalN: Boolean = false
)

data class ResultadoCalculoInverso(
    val reqN: Double,
    val reqP2O5: Double,
    val reqK2O: Double,
    val reqCaO: Double,
    val reqMgO: Double,
    val aporteIndirectoN: Double,
    val hayExcesoN: Boolean,
    val superavitN: Double,
    val sugerenciasAgronomicas: List<String>,
    val listaDosis: List<DosisCalculadaItem>
)
