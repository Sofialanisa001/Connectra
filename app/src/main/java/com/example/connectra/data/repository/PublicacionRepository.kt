package com.example.connectra.data.repository

import android.content.Context
import com.example.connectra.data.local.PublicacionDao
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.PublicacionConDetalles
import androidx.room.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.connectra.data.remoto.PublicacionDto
import com.example.connectra.data.remoto.RetrofitClient
import android.util.Log
import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.remoto.CrearImagenDto
import com.example.connectra.data.remoto.CrearPublicacionDto
import com.example.connectra.data.model.Usuario
import android.util.Base64
import com.example.connectra.data.remoto.ActualizarPublicacionDto
import com.example.connectra.data.remoto.IdPublicacionDto

class PublicacionRepository(private val publicacionDao: PublicacionDao, private val context: Context, private val usuarioDao: UsuarioDao) {

    // Crear nueva publicación
    suspend fun crearPublicacion(publicacion: Publicacion, imagenes: List<Imagen>): Long {
        return publicacionDao.insertPublicacionConImagenes(publicacion, imagenes)
    }

    suspend fun reemplazarPublicacionLocalConRemota(
        idLocal: Int,
        idRemoto: Int,
        titulo: String,
        descripcion: String?,
        estado: String,
        fecha: String
    ) {
        publicacionDao.reemplazarIdLocalConRemoto(idLocal, idRemoto)
        publicacionDao.marcarComoSincronizado(idRemoto)
    }
    suspend fun crearPublicacionEnServidor(publicacion: Publicacion): Int? {
        return try {
            val idRemotoUsuario = publicacion.id_usuario_remoto
            if (idRemotoUsuario == null) {
                Log.e("API_PUB", "id_usuario_remoto es null, no se puede subir publicación")
                return null
            }

            val dto = CrearPublicacionDto(
                id_usuario = idRemotoUsuario,
                titulo = publicacion.titulo,
                descripcion = publicacion.descripcion ?: "",
                estado = publicacion.estado,
                fecha_creacion = publicacion.fecha_creacion
            )

            val response = RetrofitClient.api.crearPublicacion(dto)

            Log.d("API_PUB", "Respuesta crear_publicacion: code=${response.code()}, body=${response.body()}")

            if (response.isSuccessful && response.body()?.exito == true) {
                response.body()?.id_publicacion
            } else {
                null
            }

        } catch (e: Exception) {
            Log.e("API_PUB", "Error al subir publicación: ${e.message}")
            null
        }
    }

    suspend fun actualizarPublicacionEnServidor(pub: Publicacion): Boolean {
        return try {
            val dto = ActualizarPublicacionDto(
                id_publicacion = pub.id_publicacion,
                id_usuario = pub.id_usuario_remoto ?: pub.id_usuario,
                titulo = pub.titulo,
                descripcion = pub.descripcion ?: "",
                estado = pub.estado,
                fecha_modificacion = pub.fecha_modificacion ?: ""
            )

            val response = RetrofitClient.api.actualizarPublicacion(dto)

            if (!response.isSuccessful || response.body()?.exito != true) {
                return false
            }

            RetrofitClient.api.eliminarImagenesPublicacion(IdPublicacionDto(pub.id_publicacion))

            val imagenesLocales = publicacionDao.getImagenIdsPorPublicacion(pub.id_publicacion)
                .mapNotNull { publicacionDao.getImagenById(it) }

            for (img in imagenesLocales) {
                crearImagenEnServidor(pub.id_publicacion, img)
            }

            true // Éxito
        } catch (e: Exception) {
            Log.e("API_PUB", "Error al actualizar en servidor: ${e.message}")
            false
        }
    }

    suspend fun insertarPublicacionConImagenesSinGenerarId(pub: Publicacion, imgs: List<Imagen>) {
        publicacionDao.insertarSinAutoID(pub)

        imgs.forEach { img ->
            publicacionDao.insertImagenes(
                listOf(img.copy(id_publicacion = pub.id_publicacion))
            )
        }
    }


    suspend fun crearImagenEnServidor(
        idPublicacionRemota: Int,
        img: Imagen
    ): Int? {
        return try {
            val base64 = android.util.Base64.encodeToString(img.imagen, android.util.Base64.DEFAULT)

            val dto = CrearImagenDto(
                id_publicacion = idPublicacionRemota,
                imagen_base64 = base64,
                descripcion = img.descripcion,
                estado = 1,
                fecha_creacion = img.fecha_creacion
            )

            val response = RetrofitClient.api.crearImagen(dto)

            if (response.isSuccessful && response.body()?.exito == true) {
                response.body()?.id_imagen
            } else {
                null
            }

        } catch (e: Exception) {
            null
        }
    }


    // Obtener publicaciones con sus detalles
    suspend fun getPublicacionesConDetalles(): List<PublicacionConDetalles> {
        return publicacionDao.getPublicacionesConDetalles().map { pub ->
            pub.copy(
                imagenes = pub.imagenes.filter { img -> img.estado == "ACTIVO" }
            )
        }
    }

    suspend fun incrementarLike(id: Int) = publicacionDao.incrementarLike(id)
    suspend fun decrementarLike(id: Int) = publicacionDao.decrementarLike(id)
    suspend fun incrementarDislike(id: Int) = publicacionDao.incrementarDislike(id)
    suspend fun decrementarDislike(id: Int) = publicacionDao.decrementarDislike(id)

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

        // Marca la publicación como ELIMINADO
        publicacionDao.actualizarEstadoPublicacion(publicacionId, "ELIMINADO", timestamp)

        // Marca todas sus imágenes como ELIMINADO
        publicacionDao.actualizarEstadoImagenes(publicacionId, "ELIMINADO", timestamp)
    }

    suspend fun syncFeedConServidor(id_logueado: Int) {
        try {
            val response = RetrofitClient.api.obtenerFeed(id_logueado)

            if (!response.isSuccessful || response.body()?.exito != true) {
                Log.e("FEED_SYNC", "Error al obtener feed del servidor")
                return
            }

            val publicacionesServidor = response.body()!!.datos

            // crear y actualizar usuarios
            for (pubDto in publicacionesServidor) {

                val avatarBytes = if (!pubDto.avatar_usuario.isNullOrEmpty()) {
                    Base64.decode(pubDto.avatar_usuario, Base64.DEFAULT)
                } else ByteArray(0)

                val existente = usuarioDao.findByIdRemoto(pubDto.id_usuario)

                if (existente == null) {
                    // Crear usuario remoto localmente
                    val nuevo = Usuario(
                        id_usuario = 0,
                        id_remoto = pubDto.id_usuario,
                        correo = "remote_${pubDto.id_usuario}@placeholder",  // Asegura UNIQUE
                        contrasena = "",
                        nombre = "(remoto)",
                        apellido_paterno = "",
                        apellido_materno = "",
                        alias = pubDto.alias,
                        telefono = null,
                        direccion = null,
                        avatar = avatarBytes,

                        sincronizado = true
                    )
                    usuarioDao.insertUsuario(nuevo)

                } else {
                    // Actualizar datos
                    usuarioDao.updateUsuario(
                        existente.copy(
                            alias = pubDto.alias,
                            avatar = avatarBytes,
                            sincronizado = true
                        )
                    )
                }
            }

            // lista de ids
            val idsRemotosServidor = publicacionesServidor.map { it.id_publicacion }.toSet()
            val idsLocalesRemotos = publicacionDao.getAllRemoteIds().toSet()

            // eliminar local ublicaciones que ya no existen en el servidor (que estan como eliminadas)
            val idsParaEliminar = idsLocalesRemotos.filter { it !in idsRemotosServidor }


            for (idRemoto in idsParaEliminar) {
                publicacionDao.eliminarImagenesDePublicacion(idRemoto)
                publicacionDao.eliminarPublicacion(idRemoto)
            }

            // insertar y actualizar publicaciones
            for (pubDto in publicacionesServidor) {

                val usuarioLocal = usuarioDao.findByIdRemoto(pubDto.id_usuario)
                    ?: continue

                val pubEntity = Publicacion(
                    id_publicacion = pubDto.id_publicacion,
                    id_usuario = usuarioLocal.id_usuario,
                    id_usuario_remoto = pubDto.id_usuario,
                    titulo = pubDto.titulo,
                    descripcion = pubDto.descripcion,
                    estado = "PUBLICADO",
                    fecha_creacion = pubDto.fecha,
                    fecha_modificacion = pubDto.fecha,
                    likes = pubDto.likes,
                    dislikes = pubDto.dislikes,
                    sincronizado = true
                )

                val imagenesEntity = pubDto.imagenes.map { imgDto ->
                    Imagen(
                        id_imagen = 0,
                        id_publicacion = pubDto.id_publicacion,
                        imagen = Base64.decode(imgDto.imagen_base64, Base64.DEFAULT),
                        descripcion = imgDto.descripcion,
                        estado = "ACTIVO",
                        fecha_creacion = pubDto.fecha,
                        fecha_modificacion = pubDto.fecha
                    )
                }

                // borrar imagenes de publicación
                publicacionDao.eliminarImagenesDePublicacion(pubDto.id_publicacion)

                // insertar publicación y sus imagenes
                publicacionDao.insertPublicacionConImagenes(pubEntity, imagenesEntity)
            }

            Log.d("FEED_SYNC", "Feed sincronizado correctamente")

        } catch (e: Exception) {
            Log.e("FEED_SYNC", "Error al sincronizar feed: ${e.message}")
        }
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
    suspend fun marcarPublicacionComoSincronizada(idLocal: Int) {
        publicacionDao.marcarComoSincronizado(idLocal)
    }

    suspend fun syncPendientes() {
        val pendientes = publicacionDao.obtenerPendientesDeSubir()

        if (pendientes.isEmpty()) {
            return
        }

        for (pub in pendientes) {
            if (pub.estado != "PUBLICADO") {
                continue
            }

            Log.d("SYNC", "Procesando publicación local ID: ${pub.id_publicacion}")

            val actualizado = actualizarPublicacionEnServidor(pub)

            if (actualizado) {
                publicacionDao.marcarComoSincronizado(pub.id_publicacion)
                Log.d("SYNC", "Publicación ${pub.id_publicacion} ACTUALIZADA en servidor.")

            } else {
                val idRemoto = crearPublicacionEnServidor(pub)

                if (idRemoto != null) {

                    val imagenes = publicacionDao.getImagenIdsPorPublicacion(pub.id_publicacion)
                        .mapNotNull { publicacionDao.getImagenById(it) }

                    for (img in imagenes) {
                        crearImagenEnServidor(idRemoto, img)
                    }

                    publicacionDao.reemplazarIdLocalConRemotoYActualizarImagenes(
                        idLocal = pub.id_publicacion,
                        nuevoIdRemoto = idRemoto
                    )

                    publicacionDao.marcarComoSincronizado(idRemoto)
                    Log.d("SYNC", "Publicación ${pub.id_publicacion} CREADA en servidor (ID $idRemoto).")
                }
            }
        }
    }

    suspend fun getUsuarioPorId(idLocal: Int): Usuario? {
        return usuarioDao.findUsuarioById(idLocal)
    }

}
