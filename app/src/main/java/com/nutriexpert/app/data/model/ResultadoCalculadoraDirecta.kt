package com.nutriexpert.app.data.model

data class FilaFertilizanteDirecto(
    val rowId: String,
    val fertilizante: Fertilizante,
    val dosisKgHaText: String
) {
    val dosisKgHa: Double
        get() = dosisKgHaText.trim().replace(",", ".").toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

    val aporteN: Double get() = dosisKgHa * (fertilizante.porcentajeN / 100.0)
    val aporteN_NO3: Double get() = dosisKgHa * (fertilizante.porcentajeN_NO3 / 100.0)
    val aporteN_NH4: Double get() = dosisKgHa * (fertilizante.porcentajeN_NH4 / 100.0)
    val aporteN_Ureico: Double get() = dosisKgHa * (fertilizante.porcentajeN_Ureico / 100.0)
    val aporteP2O5: Double get() = dosisKgHa * (fertilizante.porcentajeP2O5 / 100.0)
    val aporteK2O: Double get() = dosisKgHa * (fertilizante.porcentajeK2O / 100.0)
    val aporteCaO: Double get() = dosisKgHa * (fertilizante.porcentajeCaO / 100.0)
    val aporteMgO: Double get() = dosisKgHa * (fertilizante.porcentajeMgO / 100.0)
    val aporteS: Double get() = dosisKgHa * (fertilizante.porcentajeS / 100.0)
    val aporteB: Double get() = dosisKgHa * (fertilizante.porcentajeB / 100.0)
    val aporteFe: Double get() = dosisKgHa * (fertilizante.porcentajeFe / 100.0)
    val aporteMn: Double get() = dosisKgHa * (fertilizante.porcentajeMn / 100.0)
    val aporteZn: Double get() = dosisKgHa * (fertilizante.porcentajeZn / 100.0)
    val aporteMo: Double get() = dosisKgHa * (fertilizante.porcentajeMo / 100.0)
}

data class AporteNutricionalCompleto(
    val nTotal: Double = 0.0,
    val nNO3: Double = 0.0,
    val nNH4: Double = 0.0,
    val nUreico: Double = 0.0,
    val p2o5: Double = 0.0,
    val k2o: Double = 0.0,
    val cao: Double = 0.0,
    val mgo: Double = 0.0,
    val s: Double = 0.0,
    val b: Double = 0.0,
    val fe: Double = 0.0,
    val mn: Double = 0.0,
    val zn: Double = 0.0,
    val mo: Double = 0.0
)

data class EtapaFenologicaConfig(
    val id: Int,
    val nombre: String,
    val semanas: Int,
    val riegosPorSemana: Int
) {
    val subtituloRiegos: String
        get() = "$semanas semanas · $riegosPorSemana riegos/semana"
}

data class CurvaEspecie(
    val id: String,
    val nombre: String,
    val etapas: List<EtapaFenologicaConfig>,
    val proporcionesPorNutriente: Map<Nutriente, List<Double>>
)

data class CeldaFenologica(
    val etapaIndex: Int,
    val dosisKgHa: Double,
    val dosisKgSemana: Double
)

data class FilaFenologicaFertilizante(
    val rowId: String,
    val nombreComercial: String,
    val dosisTotalKgHa: Double,
    val celdasPorEtapa: List<CeldaFenologica>
)

data class ResultadoCalculadoraDirecta(
    val aporteTotal: AporteNutricionalCompleto,
    val especie: CurvaEspecie,
    val filasFenologicas: List<FilaFenologicaFertilizante>,
    val dosisTotalMezclaKgHa: Double,
    val totalesPorEtapaKgHa: List<Double>
)
