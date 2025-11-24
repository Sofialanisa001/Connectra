package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "votos",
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
        ),
        ForeignKey(
            entity = Comentario::class,
            parentColumns = ["id_comentario"],
            childColumns = ["id_comentario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_usuario", "id_publicacion"], unique = true)
    ]
)
data class Voto(
    @PrimaryKey(autoGenerate = true)
    val id_voto: Int = 0,

    val id_usuario: Int,
    val id_publicacion: Int? = null,
    val id_comentario: Int? = null,

    val target: String,         // "PUBLICACION" o "COMENTARIO"
    val tipo: String,           // "LIKE" o "DISLIKE"
    val estado: String,         // "ACTIVO" o "INACTIVO"

    val sincronizado: Boolean = false, // ya subido al server?
    val estado_local: String = "CREADO" // "CREADO", "ACTUALIZADO", "ELIMINADO"
)
