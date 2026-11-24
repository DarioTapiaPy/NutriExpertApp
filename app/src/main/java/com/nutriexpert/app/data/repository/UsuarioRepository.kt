
package com.nutriexpert.app.data.repository

import com.nutriexpert.app.data.remote.UsuarioApiService
import com.nutriexpert.app.data.room.UsuarioDao
import com.nutriexpert.app.utils.PasswordSecurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UsuarioRepository(
    private val dao: UsuarioDao,
    private val api: UsuarioApiService
) {

    // Registrar usuarios en AWS
    suspend fun registrar(
        nombre: String,
        email: String,
        password: String
    ): Boolean {
        return api.registrar(
            nombre.trim(),
            email.trim().lowercase(),
            password
        )
    }


    suspend fun autenticar(
        email: String,
        password: String
    ): String? {
        return api.login(
            email.trim().lowercase(),
            password
        )
    }


}
