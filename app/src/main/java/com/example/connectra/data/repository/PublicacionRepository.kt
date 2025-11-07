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

    // Crear nueva publicación
    suspend fun crearPublicacion(publicacion: Publicacion, imagenes: List<Imagen>) {
        publicacionDao.insertPublicacionConImagenes(publicacion, imagenes)
    }

    // Obtener publicaciones con sus detalles (solo imagenes ACTIVAS)
    suspend fun getPublicacionesConDetalles(): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesConDetalles().map { pub ->
            pub.copy(
                imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
            )
        }
    }

    // Buscar publicaciones
    suspend fun buscarPublicaciones(query: String): List<PublicacionConDetalles> {
        return publicacionDao.buscarPublicacionesConDetalles(query).map { pub ->
            pub.copy(
                imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
            )
        }
    }

    // Obtener una publicación por ID
    suspend fun getPublicacionPorId(publicacionId: Int): PublicacionConDetalles? {
        val publicacion = publicacionDao.getPublicacionConDetallesPorId(publicacionId)
        return publicacion?.copy(
            imagenes = publicacion.imagenes.filter { img -> img.estado == "ACTIVO" }
        )
    }

    // Obtener publicaciones del usuario logueado
    suspend fun getPublicacionesPorUsuario(usuarioId: Int): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesPorUsuario(usuarioId).map { pub ->
            pub.copy(
                imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
            )
        }
    }

    // Eliminar publicación
    @Transaction
    suspend fun eliminarPublicacionLogicamente(publicacionId: Int) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        // Marca la publicación como "ELIMINADO"
        publicacionDao.actualizarEstadoPublicacion(publicacionId, "ELIMINADO", timestamp)

        // Marca todas sus imágenes como "ELIMINADO"
        publicacionDao.actualizarEstadoImagenes(publicacionId, "ELIMINADO", timestamp)
    }

    // Obtener publicaciones favoritas
    suspend fun getPublicacionesFavoritas(
        usuarioId: Int,
        query: String,
        aliasQuery: String,
        orderBy: String,
        sortOrder: String
    ): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesFavoritas(usuarioId, query, aliasQuery, orderBy, sortOrder)
            .map { pub ->
                pub.copy(
                    imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
                )
            }
    }

    // Publicar borrador
    suspend fun publicarBorrador(publicacionId: Int) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        publicacionDao.actualizarEstadoPublicacion(publicacionId, "PUBLICADO", timestamp)
    }

    // Obtener borradores del usuario
    suspend fun getBorradoresPorUsuario(usuarioId: Int): List<PublicacionConDetalles> {
        return publicacionDao.getBorradoresPorUsuario(usuarioId).map { pub ->
            pub.copy(
                imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
            )
        }
    }

    // Actualizar publicación con imágenes
    @Transaction
    suspend fun actualizarPublicacion(publicacion: Publicacion, imagenesUI: List<Imagen>) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        publicacionDao.updatePublicacionEntidad(publicacion.copy(fecha_modificacion = timestamp))

        val idsEnDB = publicacionDao.getImagenIdsPorPublicacion(publicacion.id_publicacion)

        val imagenesParaActualizar = mutableListOf<Imagen>()
        val imagenesParaInsertar = mutableListOf<Imagen>()

        for (img in imagenesUI) {
            if (img.id_imagen != 0 && idsEnDB.contains(img.id_imagen)) {
                imagenesParaActualizar.add(
                    img.copy(
                        estado = "ACTIVO",
                        fecha_modificacion = timestamp
                    )
                )
            } else {
                imagenesParaInsertar.add(
                    img.copy(
                        id_publicacion = publicacion.id_publicacion,
                        estado = "ACTIVO",
                        fecha_creacion = timestamp,
                        fecha_modificacion = timestamp
                    )
                )
            }
        }

        val idsEnUI = imagenesParaActualizar.map { it.id_imagen }
        val idsParaEliminar = idsEnDB.filterNot { it in idsEnUI }

        if (imagenesParaInsertar.isNotEmpty()) {
            publicacionDao.insertImagenes(imagenesParaInsertar)
        }

        for (img in imagenesParaActualizar) {
            publicacionDao.actualizarImagenIndividual(
                idImagen = img.id_imagen,
                nuevaImagen = img.imagen,
                nuevaDescripcion = img.descripcion,
                nuevoEstado = "ACTIVO",
                fechaModificacion = timestamp
            )
        }


        if (idsParaEliminar.isNotEmpty()) {
            publicacionDao.actualizarEstadoImagenesPorIds("ELIMINADO", timestamp, idsParaEliminar)
        }
    }
}
