package com.nutriexpert.app.domain

import com.nutriexpert.app.data.model.*

object CalculadoraDirectaEngine {

    val curvasDisponibles: List<CurvaEspecie> = listOf(
        CurvaEspecie(
            id = "vid_mesa",
            nombre = "Vid de Mesa",
            etapas = listOf(
                EtapaFenologicaConfig(1, "1. Brotación/Crecimiento Veg.", 6, 3),
                EtapaFenologicaConfig(2, "2. Floración/Cuaja", 4, 4),
                EtapaFenologicaConfig(3, "3. Desarrollo de Fruta/Pre Cosecha", 8, 5),
                EtapaFenologicaConfig(4, "4. Post Cosecha", 4, 2)
            ),
            proporcionesPorNutriente = mapOf(
                Nutriente.FOSFORO to listOf(0.40, 0.30, 0.20, 0.10),
                Nutriente.CALCIO to listOf(0.30, 0.40, 0.20, 0.10),
                Nutriente.MAGNESIO to listOf(0.30, 0.30, 0.30, 0.10),
                Nutriente.POTASIO to listOf(0.10, 0.20, 0.60, 0.10),
                Nutriente.NITROGENO to listOf(0.35, 0.25, 0.30, 0.10)
            )
        ),
        CurvaEspecie(
            id = "cerezo_exportacion",
            nombre = "Cerezo Exportación",
            etapas = listOf(
                EtapaFenologicaConfig(1, "1. Brotación/Floración", 4, 2),
                EtapaFenologicaConfig(2, "2. Cuaja/División Celular", 4, 4),
                EtapaFenologicaConfig(3, "3. Pinta a Cosecha", 5, 5),
                EtapaFenologicaConfig(4, "4. Post Cosecha", 6, 3)
            ),
            proporcionesPorNutriente = mapOf(
                Nutriente.FOSFORO to listOf(0.35, 0.30, 0.15, 0.20),
                Nutriente.CALCIO to listOf(0.25, 0.45, 0.20, 0.10),
                Nutriente.MAGNESIO to listOf(0.25, 0.30, 0.30, 0.15),
                Nutriente.POTASIO to listOf(0.15, 0.25, 0.45, 0.15),
                Nutriente.NITROGENO to listOf(0.30, 0.25, 0.15, 0.30)
            )
        ),
        CurvaEspecie(
            id = "palto_hass",
            nombre = "Palto Hass",
            etapas = listOf(
                EtapaFenologicaConfig(1, "1. Brotación Primavera", 6, 3),
                EtapaFenologicaConfig(2, "2. Floración y Cuaja", 5, 4),
                EtapaFenologicaConfig(3, "3. Crecimiento Fruto Verano", 10, 5),
                EtapaFenologicaConfig(4, "4. Acumulación Aceite/Otoño", 6, 3)
            ),
            proporcionesPorNutriente = mapOf(
                Nutriente.FOSFORO to listOf(0.35, 0.35, 0.20, 0.10),
                Nutriente.CALCIO to listOf(0.25, 0.45, 0.20, 0.10),
                Nutriente.MAGNESIO to listOf(0.25, 0.25, 0.35, 0.15),
                Nutriente.POTASIO to listOf(0.15, 0.20, 0.45, 0.20),
                Nutriente.NITROGENO to listOf(0.30, 0.25, 0.30, 0.15)
            )
        )
    )

    fun obtenerProporcionesSugeridas(
        especie: CurvaEspecie,
        fertilizante: Fertilizante
    ): List<Double> {
        return especie.proporcionesPorNutriente[fertilizante.nutrienteObjetivo]
            ?: listOf(0.25, 0.25, 0.25, 0.25)
    }

    fun calcularPrograma(
        filas: List<FilaFertilizanteDirecto>,
        especie: CurvaEspecie,
        proporcionesPorFila: Map<String, List<Double>>
    ): ResultadoCalculadoraDirecta {

        val aporteTotal = AporteNutricionalCompleto(
            nTotal = filas.sumOf { it.aporteN },
            nNO3 = filas.sumOf { it.aporteN_NO3 },
            nNH4 = filas.sumOf { it.aporteN_NH4 },
            nUreico = filas.sumOf { it.aporteN_Ureico },
            p2o5 = filas.sumOf { it.aporteP2O5 },
            k2o = filas.sumOf { it.aporteK2O },
            cao = filas.sumOf { it.aporteCaO },
            mgo = filas.sumOf { it.aporteMgO },
            s = filas.sumOf { it.aporteS },
            b = filas.sumOf { it.aporteB },
            fe = filas.sumOf { it.aporteFe },
            mn = filas.sumOf { it.aporteMn },
            zn = filas.sumOf { it.aporteZn },
            mo = filas.sumOf { it.aporteMo }
        )

        val filasFenologicas = filas.map { fila ->
            val props = proporcionesPorFila[fila.rowId]
                ?: obtenerProporcionesSugeridas(especie, fila.fertilizante)

            val celdas = especie.etapas.mapIndexed { index, etapa ->
                val prop = props.getOrElse(index) { 0.25 }
                val kgHaEtapa = fila.dosisKgHa * prop
                val kgSemana = if (etapa.semanas > 0) kgHaEtapa / etapa.semanas.toDouble() else 0.0
                CeldaFenologica(
                    etapaIndex = index,
                    dosisKgHa = kgHaEtapa,
                    dosisKgSemana = kgSemana
                )
            }

            FilaFenologicaFertilizante(
                rowId = fila.rowId,
                nombreComercial = fila.fertilizante.nombreComercialCorto,
                dosisTotalKgHa = fila.dosisKgHa,
                celdasPorEtapa = celdas
            )
        }

        val dosisTotalMezcla = filas.sumOf { it.dosisKgHa }

        val totalesPorEtapa = especie.etapas.indices.map { etapaIdx ->
            filasFenologicas.sumOf { fila ->
                fila.celdasPorEtapa.getOrNull(etapaIdx)?.dosisKgHa ?: 0.0
            }
        }

        return ResultadoCalculadoraDirecta(
            aporteTotal = aporteTotal,
            especie = especie,
            filasFenologicas = filasFenologicas,
            dosisTotalMezclaKgHa = dosisTotalMezcla,
            totalesPorEtapaKgHa = totalesPorEtapa
        )
    }

    /**
     * Al cambiar manualmente los kg/há de una etapa, la diferencia se redistribuye
     * proporcionalmente en las demás etapas para mantener la Dosis Total constante.
     */
    fun redistribuirProporciones(
        proporcionesActuales: List<Double>,
        dosisTotalKgHa: Double,
        etapaEditadaIndex: Int,
        nuevoKgHaEtapa: Double
    ): List<Double> {
        if (!dosisTotalKgHa.isFinite() || dosisTotalKgHa <= 0.0 ||
            !nuevoKgHaEtapa.isFinite() || etapaEditadaIndex !in proporcionesActuales.indices ||
            proporcionesActuales.any { !it.isFinite() || it < 0.0 }) {
            return proporcionesActuales
        }

        if (proporcionesActuales.size == 1) return listOf(1.0)

        val kgClamped = nuevoKgHaEtapa.coerceIn(0.0, dosisTotalKgHa)
        val nuevaPropEditada = kgClamped / dosisTotalKgHa
        val remanenteProp = (1.0 - nuevaPropEditada).coerceAtLeast(0.0)

        val sumaOtrasActual = proporcionesActuales
            .filterIndexed { index, _ -> index != etapaEditadaIndex }
            .sum()

        val cantidadOtras = (proporcionesActuales.size - 1).coerceAtLeast(1)

        return proporcionesActuales.mapIndexed { index, propActual ->
            if (index == etapaEditadaIndex) {
                nuevaPropEditada
            } else if (sumaOtrasActual > 0.0001) {
                remanenteProp * (propActual / sumaOtrasActual)
            } else {
                remanenteProp / cantidadOtras.toDouble()
            }
        }
    }
}