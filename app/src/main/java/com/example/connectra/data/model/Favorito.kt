package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favoritos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Publicacion::class,
            parentColumns = ["id_publicacion"],
            childColumns = ["id_publicacion"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_usuario", "id_publicacion"], unique = true)
    ]
)
data class Favorito(
    @PrimaryKey(autoGenerate = true)
    val id_favorito: Int = 0,

    val id_usuario: Int,
    val id_publicacion: Int,

    val estado: String, // "ACTIVO" o "INACTIVO"

    val sincronizado: Boolean = false,
    val estado_local: String = "CREADO" // "CREADO", "ACTUALIZADO"
)