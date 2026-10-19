package com.nutriexpert.app.data.repository

import com.nutriexpert.app.data.room.UsuarioDao
import com.nutriexpert.app.data.room.UsuarioEntity
import com.nutriexpert.app.utils.PasswordSecurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Los ViewModels no conocen Room ni cómo se protegen las credenciales. */
class UsuarioRepository(private val dao: UsuarioDao) {
    suspend fun registrar(email: String, password: String): Boolean =
        withContext(Dispatchers.Default) {
            val (hash, salt) = PasswordSecurity.crear(password)
            dao.insertar(UsuarioEntity(email.lowercase(), hash, salt)) != -1L
        }

    suspend fun autenticar(email: String, password: String): Boolean =
        withContext(Dispatchers.Default) {
            val usuario = dao.buscarPorEmail(email.lowercase()) ?: return@withContext false
            PasswordSecurity.coincide(password, usuario.passwordHash, usuario.salt)
        }
}
