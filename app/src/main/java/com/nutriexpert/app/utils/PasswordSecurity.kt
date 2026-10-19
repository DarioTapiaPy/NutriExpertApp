package com.nutriexpert.app.utils

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Demostración académica de almacenamiento local de credenciales.
 * PBKDF2 + salt aleatoria evita guardar contraseñas en texto plano.
 * No reemplaza una autenticación real mediante un servidor.
 */
object PasswordSecurity {
    private const val ITERACIONES = 120_000
    private const val LONGITUD_HASH_BITS = 256

    fun crear(password: String): Pair<String, String> {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = derivar(password, salt)
        return codificar(hash) to codificar(salt)
    }

    fun coincide(password: String, hashGuardado: String, saltGuardada: String): Boolean {
        val salt = Base64.decode(saltGuardada, Base64.NO_WRAP)
        val hashEsperado = Base64.decode(hashGuardado, Base64.NO_WRAP)
        return MessageDigest.isEqual(derivar(password, salt), hashEsperado)
    }

    private fun derivar(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERACIONES, LONGITUD_HASH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun codificar(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)
}
