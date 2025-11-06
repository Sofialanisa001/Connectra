package com.example.connectra.data.model

import androidx.room.Embedded
import androidx.room.Ignore
import androidx.room.Relation

data class PublicacionConDetalles(
    @Embedded
    val publicacion: Publicacion,

    @Relation(
        parentColumn = "id_usuario", // Columna en Publicacion
        entityColumn = "id_usuario"  // Columna en Usuario
    )
    val usuario: Usuario,

    // Lista de imagenes
    @Relation(
        parentColumn = "id_publicacion", // Columna en Publicacion
        entityColumn = "id_publicacion"  // Columna en Imagen
    )
    val imagenes: List<Imagen>
) {
    @Ignore
    var likeCount: Int = 0
    @Ignore
    var dislikeCount: Int = 0
    @Ignore
    var comentarioCount: Int = 0
    @Ignore
    var userVote: Voto? = null
    @Ignore
    var isFavorito: Boolean = false
}