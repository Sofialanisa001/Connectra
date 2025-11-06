package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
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
    ]
)
data class Favorito(
    @PrimaryKey(autoGenerate = true)
    val id_favorito: Int = 0,
    val id_usuario: Int,
    val id_publicacion: Int,
    val estado: String // "ACTIVO" o "INACTIVO"
)