package com.nutriexpert.app.data.repository

import com.nutriexpert.app.data.room.PredioDao
import com.nutriexpert.app.data.room.PredioEntity
import kotlinx.coroutines.flow.Flow

/** Fuente única de datos de predios en esta etapa: Room/SQLite, sin red. */
class PredioRepository(private val dao: PredioDao) {
    fun observar(correo: String): Flow<List<PredioEntity>> =
        dao.observarPorUsuario(correo)

    suspend fun crear(predio: PredioEntity) = dao.insertar(predio)

    suspend fun editar(predio: PredioEntity): Boolean =
        dao.actualizar(
            predio.id, predio.usuarioCorreo, predio.nombre, predio.sector,
            predio.cultivo, predio.etapaFenologica, predio.superficieHa
        ) > 0

    suspend fun eliminar(id: Long, correo: String): Boolean =
        dao.eliminar(id, correo) > 0
}
