package com.example.connectra.data.repository

import com.example.connectra.data.local.PublicacionDao
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion

class PublicacionRepository(private val publicacionDao: PublicacionDao) {

    // Inserta la publicacion con sus imagenes
    suspend fun crearPublicacion(publicacion: Publicacion, imagenes: List<Imagen>) {
        publicacionDao.insertPublicacionConImagenes(publicacion, imagenes)
    }
}