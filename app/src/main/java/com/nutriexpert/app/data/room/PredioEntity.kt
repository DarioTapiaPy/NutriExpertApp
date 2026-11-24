package com.nutriexpert.app.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Registro de predio guardado offline y separado por correo de la sesión. */
@Entity(tableName = "predios", indices = [Index(value = ["usuarioCorreo"])])
data class PredioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioCorreo: String,
    val nombre: String,
    val sector: String,
    val cultivo: String,
    val etapaFenologica: String,
    val superficieHa: Double,
    val creadoEnMillis: Long
)
