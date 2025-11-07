package com.example.connectra.data.repository

import com.example.connectra.data.local.PublicacionDao
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.PublicacionConDetalles
import androidx.room.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    // Obtiene publicaciones del usuario logueado
    suspend fun getPublicacionesPorUsuario(usuarioId: Int): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesPorUsuario(usuarioId)
    }

    // Eliminar publicacion
    @Transaction
    suspend fun eliminarPublicacionLogicamente(publicacionId: Int) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        // Marca la publicación como "ELIMINADO"
        publicacionDao.actualizarEstadoPublicacion(publicacionId, "ELIMINADO", timestamp)

        // Marca todas sus imágenes como "ELIMINADO"
        publicacionDao.actualizarEstadoImagenes(publicacionId, "ELIMINADO", timestamp)
    }

    // Publicaciones favs
    suspend fun getPublicacionesFavoritas(
        usuarioId: Int,
        query: String,
        aliasQuery: String,
        orderBy: String,
        sortOrder: String
    ): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesFavoritas(usuarioId, query, aliasQuery, orderBy, sortOrder)
    }

    // Publicar borrador
    suspend fun publicarBorrador(publicacionId: Int) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        publicacionDao.actualizarEstadoPublicacion(publicacionId, "PUBLICADO", timestamp)
    }

    // Obtener borradores
    suspend fun getBorradoresPorUsuario(usuarioId: Int): List<PublicacionConDetalles> {
        return publicacionDao.getBorradoresPorUsuario(usuarioId)
    }
}