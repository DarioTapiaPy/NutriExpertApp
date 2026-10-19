package com.nutriexpert.app.domain

import com.nutriexpert.app.data.model.CatalogoFertilizantes
import com.nutriexpert.app.data.model.FilaFertilizanteDirecto
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraDirectaEngineTest {

    @Test
    fun testAporteNutricionalYDistribucionVidDeMesa_CoincideConCapturas() {
        val filas = listOf(
            FilaFertilizanteDirecto("1", CatalogoFertilizantes.buscarPorId("p_map"), "83"),
            FilaFertilizanteDirecto("2", CatalogoFertilizantes.buscarPorId("ca_nitrato"), "444"),
            FilaFertilizanteDirecto("3", CatalogoFertilizantes.buscarPorId("mg_sulfato"), "375"),
            FilaFertilizanteDirecto("4", CatalogoFertilizantes.buscarPorId("k_nitrato"), "667"),
            FilaFertilizanteDirecto("5", CatalogoFertilizantes.buscarPorId("n_smartblue"), "70")
        )

        val especie = CalculadoraDirectaEngine.curvasDisponibles.first { it.id == "vid_mesa" }
        val props = filas.associate {
            it.rowId to CalculadoraDirectaEngine.obtenerProporcionesSugeridas(especie, it.fertilizante)
        }

        val resultado = CalculadoraDirectaEngine.calcularPrograma(filas, especie, props)

        // Verificación Sección 2: Aporte Nutricional Completo (kg/há)
        assertEquals(199.9, resultado.aporteTotal.nTotal, 0.15)
        assertEquals(148.9, resultado.aporteTotal.nNO3, 0.15)
        assertEquals(14.4, resultado.aporteTotal.nNH4, 0.15)
        assertEquals(32.2, resultado.aporteTotal.nUreico, 0.15)
        assertEquals(49.8, resultado.aporteTotal.p2o5, 0.15)
        assertEquals(300.2, resultado.aporteTotal.k2o, 0.15)
        assertEquals(119.9, resultado.aporteTotal.cao, 0.15)
        assertEquals(60.0, resultado.aporteTotal.mgo, 0.15)
        assertEquals(48.8, resultado.aporteTotal.s, 0.15)

        // Verificación Sección 3: Totales por etapa fenológica (1639 kg total)
        assertEquals(1639.0, resultado.dosisTotalMezclaKgHa, 0.1)
        assertEquals(370.1, resultado.totalesPorEtapaKgHa[0], 0.15)
        assertEquals(465.9, resultado.totalesPorEtapaKgHa[1], 0.15)
        assertEquals(639.1, resultado.totalesPorEtapaKgHa[2], 0.15)
        assertEquals(163.9, resultado.totalesPorEtapaKgHa[3], 0.15)
    }

    @Test
    fun testRedistribucionProporcionalEtapa() {
        val propsIniciales = listOf(0.40, 0.30, 0.20, 0.10)
        val nuevasProps = CalculadoraDirectaEngine.redistribuirProporciones(
            proporcionesActuales = propsIniciales,
            dosisTotalKgHa = 100.0,
            etapaEditadaIndex = 0,
            nuevoKgHaEtapa = 50.0
        )

        assertEquals(1.0, nuevasProps.sum(), 0.001)
        assertEquals(0.50, nuevasProps[0], 0.001)
    }

    @Test
    fun dosisInvalidasNoContaminanTotales() {
        val fertilizante = CatalogoFertilizantes.buscarPorId("p_map")
        listOf("-1", "NaN", "Infinity", "1e999", "abc").forEach {
            assertEquals(0.0, FilaFertilizanteDirecto("1", fertilizante, it).dosisKgHa, 0.0)
        }
        assertEquals(12.5, FilaFertilizanteDirecto("1", fertilizante, "12,5").dosisKgHa, 0.0)
    }

    @Test
    fun indiceInvalidoNoRedistribuyeNiPierdeDosis() {
        val props = listOf(0.4, 0.3, 0.2, 0.1)
        assertEquals(props, CalculadoraDirectaEngine.redistribuirProporciones(props, 100.0, 4, 50.0))
        assertEquals(props, CalculadoraDirectaEngine.redistribuirProporciones(props, 100.0, 0, Double.NaN))
        assertEquals(listOf(1.0), CalculadoraDirectaEngine.redistribuirProporciones(listOf(1.0), 100.0, 0, 25.0))
    }
}