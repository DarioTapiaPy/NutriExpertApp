package com.nutriexpert.app.data.model

enum class Nutriente(
    val simbolo: String,
    val etiqueta: String
) {
    NITROGENO("N", "Nitrógeno Total (N)"),
    FOSFORO("P₂O₅", "Fósforo (P₂O₅)"),
    POTASIO("K₂O", "Potasio (K₂O)"),
    CALCIO("CaO", "Calcio (CaO)"),
    MAGNESIO("MgO", "Magnesio (MgO)")
}

data class Fertilizante(
    val id: String,
    val nombre: String,
    val nutrienteObjetivo: Nutriente,
    val porcentajeN: Double = 0.0,
    val porcentajeN_NO3: Double = 0.0,
    val porcentajeN_NH4: Double = 0.0,
    val porcentajeN_Ureico: Double = 0.0,
    val porcentajeP2O5: Double = 0.0,
    val porcentajeK2O: Double = 0.0,
    val porcentajeCaO: Double = 0.0,
    val porcentajeMgO: Double = 0.0,
    val porcentajeS: Double = 0.0,
    val porcentajeB: Double = 0.0,
    val porcentajeFe: Double = 0.0,
    val porcentajeMn: Double = 0.0,
    val porcentajeZn: Double = 0.0,
    val porcentajeMo: Double = 0.0
) {
    val nombreComercialCorto: String
        get() = nombre
            .replace(" (Anhidro/Heptahidratado)", " Heptahidratado")
            .replace(Regex("\\s*\\(.*\\)"), "")
            .trim()
}