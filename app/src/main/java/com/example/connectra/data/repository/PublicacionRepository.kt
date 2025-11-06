package com.example.connectra.data.repository

import com.example.connectra.data.local.PublicacionDao
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.PublicacionConDetalles

class PublicacionRepository(private val publicacionDao: PublicacionDao) {

    // Inserta la publicacion con sus imagenes
    suspend fun crearPublicacion(publicacion: Publicacion, imagenes: List<Imagen>) {
        publicacionDao.insertPublicacionConImagenes(publicacion, imagenes)
    }

    // Obtiene todas las publicaciones con sus detalles
    suspend fun getPublicacionesConDetalles(): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesConDetalles()
    }

    // Busca posts
    suspend fun buscarPublicaciones(query: String): List<PublicacionConDetalles> {
        return publicacionDao.buscarPublicacionesConDetalles(query)
    }

    // Obtiene una publicación por su ID
    suspend fun getPublicacionPorId(publicacionId: Int): PublicacionConDetalles? {
        return publicacionDao.getPublicacionConDetallesPorId(publicacionId)
    }
}