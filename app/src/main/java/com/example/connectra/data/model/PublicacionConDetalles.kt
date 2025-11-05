package com.example.connectra.data.model

import androidx.room.Embedded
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
)