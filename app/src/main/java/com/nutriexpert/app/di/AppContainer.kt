package com.nutriexpert.app.di

import android.content.Context
import com.nutriexpert.app.data.repository.CatalogoRepository
import com.nutriexpert.app.data.repository.PredioRepository
import com.nutriexpert.app.data.repository.SesionRepository
import com.nutriexpert.app.data.repository.UsuarioRepository
import com.nutriexpert.app.data.room.AppDatabase

/** Inyección manual, igual que el proyecto de ejemplo. */
class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)

    val usuarioRepository = UsuarioRepository(
        database.usuarioDao(),
        com.nutriexpert.app.data.remote.UsuarioApiService()
    )
    val sesionRepository = SesionRepository()
    val catalogoRepository = CatalogoRepository(context.applicationContext)
    val predioRepository = PredioRepository(database.predioDao())
}
