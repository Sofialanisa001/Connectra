package com.example.connectra.data.model

import android.R
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "comentarios",
    foreignKeys = [
        ForeignKey(
            entity = Publicacion::class,
            parentColumns = ["id_publicacion"],
            childColumns = ["id_publicacion"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Comentario::class,
            parentColumns = ["id_comentario"],
            childColumns = ["id_padre"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Comentario(
    @PrimaryKey(autoGenerate = true)
    val id_comentario: Int = 0,
    val id_comentario_remoto: Int?,
    val id_publicacion: Int,
    val id_usuario: Int,
    val id_usuario_remoto: Int,
    val id_padre: Int?, // Nulo si es un comentario raíz
    val id_padre_remoto: Int?, // Nulo si es un comentario raíz
    val comentario: String,
    val fecha_hora_creacion: String,
    val sincronizado: Boolean = false
)