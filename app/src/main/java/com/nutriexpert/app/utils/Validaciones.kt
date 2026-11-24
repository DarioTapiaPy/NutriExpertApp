
package com.nutriexpert.app.utils

import android.util.Patterns

const val MIN_PASSWORD = 8

fun esEmailValido(email: String): Boolean {
    val correo = email.trim()
    return correo.isNotEmpty() &&
            Patterns.EMAIL_ADDRESS.matcher(correo).matches()
}

fun esPasswordValida(password: String): Boolean {
    return password.length >= MIN_PASSWORD
}
