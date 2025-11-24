package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "publicaciones",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id_usuario"],
            childColumns = ["id_usuario"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Publicacion(
    @PrimaryKey(autoGenerate = true)
    val id_publicacion: Int = 0,
    val id_usuario: Int,
    val id_usuario_remoto: Int?, // para poder diferenciar entre roons
    val titulo: String,
    val descripcion: String?,
    val estado: String, // "PUBLICADO", "BORRADOR", "ELIMINADO"
    val fecha_creacion: String,
    val fecha_modificacion: String?,
    val comentarios: Int = 0,
    val sincronizado: Boolean = false, // Bandera para indicar si se sincronizó con el servidor
    val likes: Int?,
    val dislikes: Int?,
)


