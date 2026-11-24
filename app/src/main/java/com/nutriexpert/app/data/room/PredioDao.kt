package com.nutriexpert.app.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PredioDao {
    @Query("SELECT * FROM predios WHERE usuarioCorreo = :correo ORDER BY creadoEnMillis DESC, id DESC")
    fun observarPorUsuario(correo: String): Flow<List<PredioEntity>>

    @Insert
    suspend fun insertar(predio: PredioEntity): Long

    // El correo en la condición impide editar datos de otra cuenta local.
    @Query("""
        UPDATE predios SET nombre = :nombre, sector = :sector, cultivo = :cultivo,
            etapaFenologica = :etapa, superficieHa = :superficieHa
        WHERE id = :id AND usuarioCorreo = :correo
    """)
    suspend fun actualizar(
        id: Long, correo: String, nombre: String, sector: String,
        cultivo: String, etapa: String, superficieHa: Double
    ): Int

    @Query("DELETE FROM predios WHERE id = :id AND usuarioCorreo = :correo")
    suspend fun eliminar(id: Long, correo: String): Int
}
