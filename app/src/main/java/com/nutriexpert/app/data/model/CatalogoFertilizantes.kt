package com.nutriexpert.app.data.model

object CatalogoFertilizantes {

    // FUENTES DE NITROGENO (N)
    val fuentesN = listOf(
        Fertilizante("n_smartblue", "SmartBlue + N2 Stabil (46% N)", Nutriente.NITROGENO, porcentajeN = 46.0),
        Fertilizante("n_urea", "Urea (46% N)", Nutriente.NITROGENO, porcentajeN = 46.0),
        Fertilizante("n_nitrato_amonio", "Nitrato de Amonio (33.5% N)", Nutriente.NITROGENO, porcentajeN = 33.5),
        Fertilizante("n_sulfato_amonio", "Sulfato de Amonio (21% N - 24% S)", Nutriente.NITROGENO, porcentajeN = 21.0, porcentajeS = 24.0),
        Fertilizante("n_ninguno", "Sin Fuente de Nitrógeno", Nutriente.NITROGENO)
    )

    // FUENTES DE FOSFORO (P2O5)
    val fuentesP = listOf(
        Fertilizante("p_map", "Fosfato monoamónico (12% N - 60% P₂O₅)", Nutriente.FOSFORO, porcentajeN = 12.0, porcentajeP2O5 = 60.0),
        Fertilizante("p_acido_fosforico", "Ácido fosfórico (52% P₂O₅)", Nutriente.FOSFORO, porcentajeP2O5 = 52.0),
        Fertilizante("p_mkp", "Fosfato monopotásico (52% P₂O₅ - 34% K₂O)", Nutriente.FOSFORO, porcentajeP2O5 = 52.0, porcentajeK2O = 34.0),
        Fertilizante("p_dap", "Fosfato diamónico (18% N - 46% P₂O₅)", Nutriente.FOSFORO, porcentajeN = 18.0, porcentajeP2O5 = 46.0),
        Fertilizante("p_ninguno", "Sin Fuente de Fósforo", Nutriente.FOSFORO)
    )

    // FUENTES DE POTASIO (K2O)
    val fuentesK = listOf(
        Fertilizante("k_nitrato", "Nitrato de potasio (13% N - 45% K₂O)", Nutriente.POTASIO, porcentajeN = 13.0, porcentajeK2O = 45.0),
        Fertilizante("k_sulfato", "Sulfato de potasio (50% K₂O - 18% S)", Nutriente.POTASIO, porcentajeK2O = 50.0, porcentajeS = 18.0),
        Fertilizante("k_cloruro", "Cloruro de potasio (60% K₂O)", Nutriente.POTASIO, porcentajeK2O = 60.0),
        Fertilizante("k_mkp", "Fosfato monopotásico (34% K₂O - 52% P₂O₅)", Nutriente.POTASIO, porcentajeK2O = 34.0, porcentajeP2O5 = 52.0),
        Fertilizante("k_ninguno", "Sin Fuente de Potasio", Nutriente.POTASIO)
    )

    // FUENTES DE CALCIO (CaO)
    val fuentesCa = listOf(
        Fertilizante("ca_nitrato", "Nitrato de calcio (16% N - 27% CaO)", Nutriente.CALCIO, porcentajeN = 16.0, porcentajeCaO = 27.0),
        Fertilizante("ca_cloruro", "Cloruro de calcio (36% CaO)", Nutriente.CALCIO, porcentajeCaO = 36.0),
        Fertilizante("ca_sulfato", "Sulfato de calcio (32% CaO)", Nutriente.CALCIO, porcentajeCaO = 32.0),
        Fertilizante("ca_ninguno", "Sin Fuente de Calcio", Nutriente.CALCIO)
    )

    // FUENTES DE MAGNESIO (MgO)
    val fuentesMg = listOf(
        Fertilizante("mg_nitrato", "Nitrato de magnesio (12% N - 15% MgO)", Nutriente.MAGNESIO, porcentajeN = 12.0, porcentajeMgO = 15.0),
        Fertilizante("mg_sulfato", "Sulfato de Magnesio (Anhidro/Heptahidratado) (16% MgO)", Nutriente.MAGNESIO, porcentajeMgO = 16.0),
        Fertilizante("mg_oxido", "Óxido de magnesio (83% MgO)", Nutriente.MAGNESIO, porcentajeMgO = 83.0),
        Fertilizante("mg_ninguno", "Sin Fuente de Magnesio", Nutriente.MAGNESIO)
    )
}
