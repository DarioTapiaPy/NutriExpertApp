package com.nutriexpert.app.data.model

object CatalogoFertilizantes {

    // FUENTES DE NITROGENO (N)
    val fuentesN = listOf(
        Fertilizante(
            id = "n_smartblue",
            nombre = "SmartBlue + N2 Stabil (46% N)",
            nutrienteObjetivo = Nutriente.NITROGENO,
            porcentajeN = 46.0,
            porcentajeN_Ureico = 46.0
        ),
        Fertilizante(
            id = "n_urea",
            nombre = "Urea (46% N)",
            nutrienteObjetivo = Nutriente.NITROGENO,
            porcentajeN = 46.0,
            porcentajeN_Ureico = 46.0
        ),
        Fertilizante(
            id = "n_nitrato_amonio",
            nombre = "Nitrato de Amonio (33.5% N)",
            nutrienteObjetivo = Nutriente.NITROGENO,
            porcentajeN = 33.5,
            porcentajeN_NO3 = 16.75,
            porcentajeN_NH4 = 16.75
        ),
        Fertilizante(
            id = "n_sulfato_amonio",
            nombre = "Sulfato de Amonio (21% N - 24% S)",
            nutrienteObjetivo = Nutriente.NITROGENO,
            porcentajeN = 21.0,
            porcentajeN_NH4 = 21.0,
            porcentajeS = 24.0
        ),
        Fertilizante("n_ninguno", "Sin Fuente de Nitrógeno", Nutriente.NITROGENO)
    )

    // FUENTES DE FOSFORO (P2O5)
    val fuentesP = listOf(
        Fertilizante(
            id = "p_map",
            nombre = "Fosfato monoamónico (12% N - 60% P₂O₅)",
            nutrienteObjetivo = Nutriente.FOSFORO,
            porcentajeN = 12.0,
            porcentajeN_NH4 = 12.0,
            porcentajeP2O5 = 60.0
        ),
        Fertilizante(
            id = "p_acido_fosforico",
            nombre = "Ácido fosfórico (52% P₂O₅)",
            nutrienteObjetivo = Nutriente.FOSFORO,
            porcentajeP2O5 = 52.0
        ),
        Fertilizante(
            id = "p_mkp",
            nombre = "Fosfato monopotásico (52% P₂O₅ - 34% K₂O)",
            nutrienteObjetivo = Nutriente.FOSFORO,
            porcentajeP2O5 = 52.0,
            porcentajeK2O = 34.0
        ),
        Fertilizante(
            id = "p_dap",
            nombre = "Fosfato diamónico (18% N - 46% P₂O₅)",
            nutrienteObjetivo = Nutriente.FOSFORO,
            porcentajeN = 18.0,
            porcentajeN_NH4 = 18.0,
            porcentajeP2O5 = 46.0
        ),
        Fertilizante("p_ninguno", "Sin Fuente de Fósforo", Nutriente.FOSFORO)
    )

    // FUENTES DE POTASIO (K2O)
    val fuentesK = listOf(
        Fertilizante(
            id = "k_nitrato",
            nombre = "Nitrato de potasio (13% N - 45% K₂O)",
            nutrienteObjetivo = Nutriente.POTASIO,
            porcentajeN = 13.0,
            porcentajeN_NO3 = 13.0,
            porcentajeK2O = 45.0
        ),
        Fertilizante(
            id = "k_sulfato",
            nombre = "Sulfato de potasio (50% K₂O - 18% S)",
            nutrienteObjetivo = Nutriente.POTASIO,
            porcentajeK2O = 50.0,
            porcentajeS = 18.0
        ),
        Fertilizante(
            id = "k_cloruro",
            nombre = "Cloruro de potasio (60% K₂O)",
            nutrienteObjetivo = Nutriente.POTASIO,
            porcentajeK2O = 60.0
        ),
        Fertilizante(
            id = "k_mkp",
            nombre = "Fosfato monopotásico (34% K₂O - 52% P₂O₅)",
            nutrienteObjetivo = Nutriente.POTASIO,
            porcentajeK2O = 34.0,
            porcentajeP2O5 = 52.0
        ),
        Fertilizante("k_ninguno", "Sin Fuente de Potasio", Nutriente.POTASIO)
    )

    // FUENTES DE CALCIO (CaO)
    val fuentesCa = listOf(
        Fertilizante(
            id = "ca_nitrato",
            nombre = "Nitrato de calcio (16% N - 27% CaO)",
            nutrienteObjetivo = Nutriente.CALCIO,
            porcentajeN = 16.0,
            porcentajeN_NO3 = 14.0,
            porcentajeN_NH4 = 1.0,
            porcentajeCaO = 27.0
        ),
        Fertilizante(
            id = "ca_cloruro",
            nombre = "Cloruro de calcio (36% CaO)",
            nutrienteObjetivo = Nutriente.CALCIO,
            porcentajeCaO = 36.0
        ),
        Fertilizante(
            id = "ca_sulfato",
            nombre = "Sulfato de calcio (32% CaO)",
            nutrienteObjetivo = Nutriente.CALCIO,
            porcentajeCaO = 32.0
        ),
        Fertilizante("ca_ninguno", "Sin Fuente de Calcio", Nutriente.CALCIO)
    )

    // FUENTES DE MAGNESIO (MgO)
    val fuentesMg = listOf(
        Fertilizante(
            id = "mg_nitrato",
            nombre = "Nitrato de magnesio (12% N - 15% MgO)",
            nutrienteObjetivo = Nutriente.MAGNESIO,
            porcentajeN = 12.0,
            porcentajeN_NO3 = 12.0,
            porcentajeMgO = 15.0
        ),
        Fertilizante(
            id = "mg_sulfato",
            nombre = "Sulfato de Magnesio (Anhidro/Heptahidratado) (16% MgO)",
            nutrienteObjetivo = Nutriente.MAGNESIO,
            porcentajeMgO = 16.0,
            porcentajeS = 13.0
        ),
        Fertilizante(
            id = "mg_oxido",
            nombre = "Óxido de magnesio (83% MgO)",
            nutrienteObjetivo = Nutriente.MAGNESIO,
            porcentajeMgO = 83.0
        ),
        Fertilizante("mg_ninguno", "Sin Fuente de Magnesio", Nutriente.MAGNESIO)
    )

    // LISTA CONSOLIDADA PARA LA CALCULADORA DIRECTA
    val todosLosFertilizantes: List<Fertilizante> =
        (fuentesP + fuentesCa + fuentesMg + fuentesK + fuentesN)
            .filterNot { it.id.endsWith("_ninguno") }
            .distinctBy { it.nombreComercialCorto }

    fun buscarPorId(id: String): Fertilizante =
        todosLosFertilizantes.firstOrNull { it.id == id } ?: todosLosFertilizantes.first()
}