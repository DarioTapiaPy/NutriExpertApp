package com.nutriexpert.app.domain

import com.nutriexpert.app.data.model.DosisCalculadaItem
import com.nutriexpert.app.data.model.Fertilizante
import com.nutriexpert.app.data.model.ResultadoCalculoInverso
import java.util.Locale

object CalculoInversoEngine {

    fun calcular(
        reqN: Double,
        reqP2O5: Double,
        reqK2O: Double,
        reqCaO: Double,
        reqMgO: Double,
        fuenteN: Fertilizante,
        fuenteP: Fertilizante,
        fuenteK: Fertilizante,
        fuenteCa: Fertilizante,
        fuenteMg: Fertilizante
    ): ResultadoCalculoInverso {

        val listaDosis = mutableListOf<DosisCalculadaItem>()

        // 1. Dosis P2O5
        var dosisP = 0.0
        var aporteNDesdeP = 0.0
        if (reqP2O5 > 0 && fuenteP.porcentajeP2O5 > 0) {
            dosisP = reqP2O5 / (fuenteP.porcentajeP2O5 / 100.0)
            aporteNDesdeP = dosisP * (fuenteP.porcentajeN / 100.0)
            val secN = if (aporteNDesdeP > 0) "+ ${format1(aporteNDesdeP)} kg N" else "Ninguno"
            listaDosis.add(
                DosisCalculadaItem(
                    fertilizanteNombre = limpiarNombre(fuenteP.nombre),
                    dosisCalculadaKgHa = dosisP,
                    aportePrincipal = "${format1(reqP2O5)} kg P₂O₅",
                    aporteSecundario = secN,
                    aporteTotalCubierto = "0.0 (Suelo) + ${format1(reqP2O5)} (Fert) = ${format1(reqP2O5)} kg P₂O₅"
                )
            )
        }

        // 2. Dosis CaO
        var dosisCa = 0.0
        var aporteNDesdeCa = 0.0
        if (reqCaO > 0 && fuenteCa.porcentajeCaO > 0) {
            dosisCa = reqCaO / (fuenteCa.porcentajeCaO / 100.0)
            aporteNDesdeCa = dosisCa * (fuenteCa.porcentajeN / 100.0)
            val secN = if (aporteNDesdeCa > 0) "+ ${format1(aporteNDesdeCa)} kg N" else "Ninguno"
            listaDosis.add(
                DosisCalculadaItem(
                    fertilizanteNombre = limpiarNombre(fuenteCa.nombre),
                    dosisCalculadaKgHa = dosisCa,
                    aportePrincipal = "${format1(reqCaO)} kg CaO",
                    aporteSecundario = secN,
                    aporteTotalCubierto = "0.0 (Suelo) + ${format1(reqCaO)} (Fert) = ${format1(reqCaO)} kg CaO"
                )
            )
        }

        // 3. Dosis MgO
        var dosisMg = 0.0
        var aporteNDesdeMg = 0.0
        if (reqMgO > 0 && fuenteMg.porcentajeMgO > 0) {
            dosisMg = reqMgO / (fuenteMg.porcentajeMgO / 100.0)
            aporteNDesdeMg = dosisMg * (fuenteMg.porcentajeN / 100.0)
            val secN = if (aporteNDesdeMg > 0) "+ ${format1(aporteNDesdeMg)} kg N" else "Ninguno"
            listaDosis.add(
                DosisCalculadaItem(
                    fertilizanteNombre = limpiarNombre(fuenteMg.nombre),
                    dosisCalculadaKgHa = dosisMg,
                    aportePrincipal = "${format1(reqMgO)} kg MgO",
                    aporteSecundario = secN,
                    aporteTotalCubierto = "0.0 (Suelo) + ${format1(reqMgO)} (Fert) = ${format1(reqMgO)} kg MgO"
                )
            )
        }

        // 4. Dosis K2O
        var dosisK = 0.0
        var aporteNDesdeK = 0.0
        if (reqK2O > 0 && fuenteK.porcentajeK2O > 0) {
            dosisK = reqK2O / (fuenteK.porcentajeK2O / 100.0)
            aporteNDesdeK = dosisK * (fuenteK.porcentajeN / 100.0)
            val secN = if (aporteNDesdeK > 0) "+ ${format1(aporteNDesdeK)} kg N" else "Ninguno"
            listaDosis.add(
                DosisCalculadaItem(
                    fertilizanteNombre = limpiarNombre(fuenteK.nombre),
                    dosisCalculadaKgHa = dosisK,
                    aportePrincipal = "${format1(reqK2O)} kg K₂O",
                    aporteSecundario = secN,
                    aporteTotalCubierto = "0.0 (Suelo) + ${format1(reqK2O)} (Fert) = ${format1(reqK2O)} kg K₂O"
                )
            )
        }

        // Total aporte indirecto de N desde P, Ca, Mg, K
        val totalAporteIndirectoN = aporteNDesdeP + aporteNDesdeCa + aporteNDesdeMg + aporteNDesdeK

        val hayExcesoN = totalAporteIndirectoN > reqN
        val superavitN = if (hayExcesoN) totalAporteIndirectoN - reqN else 0.0

        val sugerencias = mutableListOf<String>()

        if (hayExcesoN) {
            if (fuenteK.porcentajeN > 0) {
                sugerencias.add("Reemplazar Nitrato de potasio por Sulfato de potasio para K₂O.")
            }
            if (fuenteMg.porcentajeN > 0) {
                sugerencias.add("Reemplazar Nitrato de magnesio por Sulfato de Magnesio (Anhidro/Heptahidratado) para MgO.")
            }
            if (fuenteP.porcentajeN > 0) {
                sugerencias.add("Reemplazar Fosfato monoamónico por Ácido fosfórico o Fosfato monopotásico.")
            }
            if (fuenteCa.porcentajeN > 0) {
                sugerencias.add("Reemplazar Nitrato de calcio por Cloruro de calcio o Sulfato de calcio para CaO.")
            }
        } else {
            val nFaltante = reqN - totalAporteIndirectoN
            if (nFaltante > 0 && fuenteN.porcentajeN > 0) {
                val dosisN = nFaltante / (fuenteN.porcentajeN / 100.0)
                listaDosis.add(
                    0,
                    DosisCalculadaItem(
                        fertilizanteNombre = limpiarNombre(fuenteN.nombre),
                        dosisCalculadaKgHa = dosisN,
                        aportePrincipal = "${format1(nFaltante)} kg N",
                        aporteSecundario = if (totalAporteIndirectoN > 0) "+ ${format1(totalAporteIndirectoN)} kg N (Indirecto)" else "Ninguno",
                        aporteTotalCubierto = "0.0 (Suelo) + ${format1(reqN)} (Fert) = ${format1(reqN)} kg N",
                        esFuentePrincipalN = true
                    )
                )
            }
        }

        return ResultadoCalculoInverso(
            reqN = reqN,
            reqP2O5 = reqP2O5,
            reqK2O = reqK2O,
            reqCaO = reqCaO,
            reqMgO = reqMgO,
            aporteIndirectoN = totalAporteIndirectoN,
            hayExcesoN = hayExcesoN,
            superavitN = superavitN,
            sugerenciasAgronomicas = sugerencias,
            listaDosis = listaDosis
        )
    }

    private fun limpiarNombre(nombreCompleto: String): String {
        return nombreCompleto.replace(Regex("\\s*\\(.*\\)"), "").trim()
    }

    private fun format1(valor: Double): String {
        return String.format(Locale.US, "%.1f", valor)
    }
}
