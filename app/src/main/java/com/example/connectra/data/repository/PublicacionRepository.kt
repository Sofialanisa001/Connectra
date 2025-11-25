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
import com.example.connectra.data.remoto.PublicacionRemotaDto
import android.util.Base64
import com.example.connectra.data.remoto.ActualizarPublicacionDto
import com.example.connectra.data.remoto.IdPublicacionDto

class PublicacionRepository(private val publicacionDao: PublicacionDao, private val context: Context, private val usuarioDao: UsuarioDao) {

    // Crear nueva publicación
    suspend fun crearPublicacion(publicacion: Publicacion, imagenes: List<Imagen>): Long {
        return publicacionDao.insertPublicacionConImagenes(publicacion, imagenes)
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
            // 1. Actualizar Texto
            val dto = ActualizarPublicacionDto(
                id_publicacion = pub.id_publicacion,
                id_usuario = pub.id_usuario_remoto ?: pub.id_usuario,
                titulo = pub.titulo,
                descripcion = pub.descripcion ?: "",
                estado = pub.estado,
                fecha_modificacion = pub.fecha_modificacion ?: ""
            )

            val response = RetrofitClient.api.actualizarPublicacion(dto)

            // Si falla (ej. no existe en server), retornamos false para intentar CREARLA
            if (!response.isSuccessful || response.body()?.exito != true) {
                return false
            }

            // 2. Actualizar Imágenes (Borrar viejas en server -> Subir actuales del celular)
            RetrofitClient.api.eliminarImagenesPublicacion(IdPublicacionDto(pub.id_publicacion))

            val imagenesLocales = publicacionDao.getImagenIdsPorPublicacion(pub.id_publicacion)
                .mapNotNull { publicacionDao.getImagenById(it) }

            for (img in imagenesLocales) {
                crearImagenEnServidor(pub.id_publicacion, img)
            }

            true // Todo éxito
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

        publicacionDao.actualizarEstadoPublicacion(publicacionId, "ELIMINADO", timestamp)
        publicacionDao.actualizarEstadoImagenes(publicacionId, "ELIMINADO", timestamp)

        try {
            syncPendientes()
        } catch (e: Exception) {
            Log.e("SYNC", "No se pudo borrar en servidor (Offline): ${e.message}")
        }
    }

    suspend fun syncFeedConServidor(id_logueado: Int) {
        try {
            val response = RetrofitClient.api.obtenerFeed(id_logueado)
            if (!response.isSuccessful || response.body()?.exito != true) {
                Log.e("FEED_SYNC", "Error al obtener feed del servidor")
                return
            }

            val publicacionesServidor = response.body()!!.datos

            // 1. Gestión de Usuarios Remotos (ESTO SE QUEDA IGUAL)
            for (pubDto in publicacionesServidor) {
                val avatarBytes = if (!pubDto.avatar_usuario.isNullOrEmpty()) {
                    android.util.Base64.decode(pubDto.avatar_usuario, android.util.Base64.DEFAULT)
                } else ByteArray(0)

                val existente = usuarioDao.findByIdRemoto(pubDto.id_usuario)

                if (existente == null) {
                    val nuevo = Usuario(
                        id_usuario = 0,
                        id_remoto = pubDto.id_usuario,
                        correo = "remote_${pubDto.id_usuario}@placeholder",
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
                    usuarioDao.updateUsuario(
                        existente.copy(alias = pubDto.alias, avatar = avatarBytes, sincronizado = true)
                    )
                }
            }

            // 2. Limpieza de Publicaciones que YA NO existen en el servidor
            val idsRemotosServidor = publicacionesServidor.map { it.id_publicacion }.toSet()
            val idsLocalesRemotos = publicacionDao.getAllRemoteIds().toSet()
            // Solo borramos si NO tenemos cambios pendientes en esa publicación
            // (Aunque es raro que tengamos cambios en algo que el server borró, es buena práctica)
            val idsParaEliminar = idsLocalesRemotos.filter { it !in idsRemotosServidor }

            for (idRemoto in idsParaEliminar) {
                // Verificación extra: ¿Tengo algo pendiente con este ID?
                val local = publicacionDao.getPublicacionLocal(idRemoto)
                if (local != null && !local.sincronizado) {
                    continue // No la borres todavía, tengo algo que decir al respecto
                }

                publicacionDao.eliminarImagenesDePublicacion(idRemoto)
                publicacionDao.eliminarPublicacion(idRemoto)
            }

            // 3. Insertar o Actualizar Publicaciones (CON PROTECCIÓN)
            for (pubDto in publicacionesServidor) {

                val usuarioLocal = usuarioDao.findByIdRemoto(pubDto.id_usuario) ?: continue

                // Consultamos la versión LOCAL actual
                val localPub = publicacionDao.getPublicacionLocal(pubDto.id_publicacion)

                // --- EL ESCUDO PROTECTOR 🛡️ ---
                // Si existe localmente Y tiene "sincronizado = false", significa que
                // el usuario la editó o la borró y aún no se sube.
                // EN ESTE CASO: IGNORAMOS AL SERVIDOR. La verdad local gana.
                if (localPub != null && !localPub.sincronizado) {
                    Log.d("FEED_SYNC", "Saltando actualización de post ${pubDto.id_publicacion} (Tiene cambios pendientes locales).")
                    continue
                }
                // ------------------------------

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
                    comentarios = pubDto.comentarios,
                    sincronizado = true
                )

                if (localPub != null) {
                    publicacionDao.updatePublicacionEntidad(pubEntity)
                } else {
                    publicacionDao.insertPublicacion(pubEntity)
                }

                val imagenesEntity = pubDto.imagenes.map { imgDto ->
                    Imagen(
                        id_imagen = 0,
                        id_publicacion = pubDto.id_publicacion,
                        imagen = android.util.Base64.decode(imgDto.imagen_base64, android.util.Base64.DEFAULT),
                        descripcion = imgDto.descripcion,
                        estado = "ACTIVO",
                        fecha_creacion = pubDto.fecha,
                        fecha_modificacion = pubDto.fecha
                    )
                }

                publicacionDao.eliminarImagenesDePublicacion(pubDto.id_publicacion)
                publicacionDao.insertImagenes(imagenesEntity)
            }

            Log.d("FEED_SYNC", "Feed sincronizado correctamente")

        } catch (e: Exception) {
            Log.e("FEED_SYNC", "Error al sincronizar feed: ${e.message}")
        }
    }

    private suspend fun actualizarImagenesDelServidor(pubDto: com.example.connectra.data.remoto.PublicacionRemotaDto) {
        val imagenesEntity = pubDto.imagenes.map { imgDto ->
            Imagen(
                id_imagen = 0,
                id_publicacion = pubDto.id_publicacion,
                // USO EXPLÍCITO DE android.util.Base64
                imagen = android.util.Base64.decode(imgDto.imagen_base64, android.util.Base64.DEFAULT),
                descripcion = imgDto.descripcion,
                estado = "ACTIVO",
                fecha_creacion = pubDto.fecha,
                fecha_modificacion = pubDto.fecha
            )
        }
        // Borrar viejas y poner nuevas
        publicacionDao.eliminarImagenesDePublicacion(pubDto.id_publicacion)
        publicacionDao.insertImagenes(imagenesEntity)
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

    // --- REEMPLAZAR TU FUNCIÓN ACTUAL POR ESTA ---
    suspend fun syncPendientes() {
        val pendientes = publicacionDao.obtenerPendientesDeSubir()

        if (pendientes.isEmpty()) return

        for (pub in pendientes) {
            Log.d("SYNC", "Procesando ID: ${pub.id_publicacion} | Estado: ${pub.estado}")

            // --- CASO A: BAJA (ELIMINAR) ---
            if (pub.estado == "ELIMINADO") {
                // Solo intentamos borrar en el servidor si la publicación ya existía allá (tiene ID remoto)
                if (pub.id_usuario_remoto != null) {
                    try {
                        val response = RetrofitClient.api.darBajaPublicacion(
                            com.example.connectra.data.remoto.IdPublicacionDto(pub.id_publicacion)
                        )
                        if (response.isSuccessful && response.body()?.exito == true) {
                            publicacionDao.marcarComoSincronizado(pub.id_publicacion)
                            Log.d("SYNC", "Publicación ${pub.id_publicacion} dada de BAJA en servidor.")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    // Si nunca se subió, solo marcamos sync (o podríamos borrarla física)
                    publicacionDao.marcarComoSincronizado(pub.id_publicacion)
                }
                continue
            }

            // --- CASO B: ALTA O EDICIÓN (PUBLICADO) ---
            if (pub.estado == "PUBLICADO") {

                // 1. Intentar ACTUALIZAR primero
                val actualizado = actualizarPublicacionEnServidor(pub)

                if (actualizado) {
                    publicacionDao.marcarComoSincronizado(pub.id_publicacion)
                    Log.d("SYNC", "Publicación ${pub.id_publicacion} ACTUALIZADA en servidor.")

                } else {
                    // 2. Si falló actualización (no existe), intentar CREAR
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
    }



    suspend fun getUsuarioPorId(idLocal: Int): Usuario? {
        return usuarioDao.findUsuarioById(idLocal)
    }

}
