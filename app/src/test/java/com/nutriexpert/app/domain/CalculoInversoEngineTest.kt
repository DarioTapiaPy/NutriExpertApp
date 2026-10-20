package com.nutriexpert.app.domain

import com.nutriexpert.app.data.model.CatalogoFertilizantes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculoInversoEngineTest {

    @Test
    fun testCalculoConExcesoDeNitrogeno_CoincideConImagen() {
        // Valores de entrada de la imagen del usuario
        val reqN = 200.0
        val reqP2O5 = 50.0
        val reqK2O = 300.0
        val reqCaO = 120.0
        val reqMgO = 60.0

        val fuenteN = CatalogoFertilizantes.fuentesN.first { it.id == "n_smartblue" }
        val fuenteP = CatalogoFertilizantes.fuentesP.first { it.id == "p_map" }
        val fuenteK = CatalogoFertilizantes.fuentesK.first { it.id == "k_nitrato" }
        val fuenteCa = CatalogoFertilizantes.fuentesCa.first { it.id == "ca_nitrato" }
        val fuenteMg = CatalogoFertilizantes.fuentesMg.first { it.id == "mg_nitrato" }

        val resultado = CalculoInversoEngine.calcular(
            reqN = reqN,
            reqP2O5 = reqP2O5,
            reqK2O = reqK2O,
            reqCaO = reqCaO,
            reqMgO = reqMgO,
            fuenteN = fuenteN,
            fuenteP = fuenteP,
            fuenteK = fuenteK,
            fuenteCa = fuenteCa,
            fuenteMg = fuenteMg
        )

        // Verificaciones
        assertTrue("Debe detectar exceso de nitrógeno", resultado.hayExcesoN)
        assertEquals(215.8, resultado.aporteIndirectoN, 0.1)
        assertEquals(15.8, resultado.superavitN, 0.1)

        // Dosis calculadas (deben coincidir con la tabla de la imagen)
        val mapItem = resultado.listaDosis.first { it.fertilizanteNombre.contains("monoamónico") }
        assertEquals(83.3, mapItem.dosisCalculadaKgHa, 0.1)

        val caItem = resultado.listaDosis.first { it.fertilizanteNombre.contains("calcio") }
        assertEquals(444.4, caItem.dosisCalculadaKgHa, 0.1)

        val mgItem = resultado.listaDosis.first { it.fertilizanteNombre.contains("magnesio") }
        assertEquals(400.0, mgItem.dosisCalculadaKgHa, 0.1)

        val kItem = resultado.listaDosis.first { it.fertilizanteNombre.contains("potasio") }
        assertEquals(666.7, kItem.dosisCalculadaKgHa, 0.1)

        // Sugerencias
        assertTrue(resultado.sugerenciasAgronomicas.isNotEmpty())
    }

    @Test
    fun testCalculoSinExceso_AportaFuenteN() {
        // Reemplazando Nitrato de K por Sulfato de K (sin N)
        val reqN = 200.0
        val reqP2O5 = 50.0
        val reqK2O = 300.0
        val reqCaO = 120.0
        val reqMgO = 60.0

        val fuenteN = CatalogoFertilizantes.fuentesN.first { it.id == "n_smartblue" }
        val fuenteP = CatalogoFertilizantes.fuentesP.first { it.id == "p_map" }
        val fuenteK = CatalogoFertilizantes.fuentesK.first { it.id == "k_sulfato" } // Sulfato K
        val fuenteCa = CatalogoFertilizantes.fuentesCa.first { it.id == "ca_nitrato" }
        val fuenteMg = CatalogoFertilizantes.fuentesMg.first { it.id == "mg_nitrato" }

        val resultado = CalculoInversoEngine.calcular(
            reqN = reqN,
            reqP2O5 = reqP2O5,
            reqK2O = reqK2O,
            reqCaO = reqCaO,
            reqMgO = reqMgO,
            fuenteN = fuenteN,
            fuenteP = fuenteP,
            fuenteK = fuenteK,
            fuenteCa = fuenteCa,
            fuenteMg = fuenteMg
        )

        // Indirect N = 10 (P) + 71.1 (Ca) + 48 (Mg) + 0 (K) = 129.1 kg N
        // Needed N = 200 - 129.1 = 70.9 kg N
        // Dosis SmartBlue (46%) = 70.9 / 0.46 = 154.1 kg/ha
        assertTrue("No debe haber exceso de N", !resultado.hayExcesoN)
        val smartBlueItem = resultado.listaDosis.first { it.esFuentePrincipalN }
        assertEquals(154.1, smartBlueItem.dosisCalculadaKgHa, 0.2)
    }
}
