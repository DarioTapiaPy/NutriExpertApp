package com.nutriexpert.app.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Nunca se almacena la contraseña original. */
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val salt: String
)
