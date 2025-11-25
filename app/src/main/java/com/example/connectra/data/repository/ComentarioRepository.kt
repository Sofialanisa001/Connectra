package com.example.connectra.data.repository

import android.util.Base64
import android.util.Log
import com.example.connectra.data.local.ComentarioDao
import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.ComentarioConUsuario
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.remoto.ComentarioRemotoDtoCrear
import com.example.connectra.data.remoto.RetrofitClient

class ComentarioRepository(private val comentarioDao: ComentarioDao, private val usuarioDao: UsuarioDao) {

    // Inserta comentario o respuesta
    suspend fun insertarComentario(c: Comentario): Int {
        return comentarioDao.insertComentario(c).toInt()
    }


    suspend fun crearComentarioServerPendiente(comentario: Comentario, localId: Int, userId: Int, padreId: Int?): Int? {
        return try {
            Log.e("API_COM", "remote i id_padre: $userId")

            val dto = ComentarioRemotoDtoCrear(
                id_publicacion = comentario.id_publicacion,
                id_usuario = userId,
                id_padre = padreId,
                comentario = comentario.comentario,
                fecha_creacion = comentario.fecha_hora_creacion
            )

            val response = RetrofitClient.api.crearComentarioServer(dto)

            if (response.isSuccessful && response.body()?.exito == true) {
                val remoteId = response.body()!!.id_comentario!!
                val id_padre = comentario.id_padre_remoto
                Log.e("API_COM", "remote id: $remoteId id_padre: $id_padre")
                comentarioDao.actualizarIdRemoto(localId, remoteId, id_padre)
                remoteId
            } else {
                null
            }

        } catch (e: Exception) {
            Log.e("API_PUB", "Error al subir el comentario: ${e.message}")
            null
        }
    }

    suspend fun getComentarioPorIdLocal(idLocal: Int): Comentario? {
        return comentarioDao.getComentarioPorIdLocal(idLocal)
    }

    // Obtiene comentarios padres
    suspend fun getComentariosRaiz(publicacionId: Int): List<ComentarioConUsuario> {
        return comentarioDao.getComentariosRaizPorPublicacion(publicacionId)
    }

    // Obtiene respuestas a un comentario
    suspend fun getRespuestas(comentarioPadreId: Int): List<ComentarioConUsuario> {
        return comentarioDao.getRespuestasParaComentario(comentarioPadreId)
    }

    // Contador respuestas raiz
    suspend fun getRespuestasCount(comentarioPadreId: Int): Int {
        return comentarioDao.getRespuestasCount(comentarioPadreId)
    }

    // Contador comentarios de publicacion
    suspend fun getComentarioCountForPublicacion(publicacionId: Int): Int {
        return comentarioDao.getComentarioCountForPublicacion(publicacionId)
    }

    suspend fun syncPendientes() {
        val pendientes = comentarioDao.getComentariosPendientes()

        for (c in pendientes) {

            val padreRemoto = if (c.id_padre != null) {
                comentarioDao.getRemoteIdByLocalId(c.id_padre!!)
            } else null

            val remoteId = crearComentarioServerPendiente(c, c.id_comentario, c.id_usuario_remoto, padreRemoto)

            if (remoteId != null) {
                Log.e("SYNC_COM", "Comentario ${c.id_comentario} sincronizado con ID remoto $remoteId")
            } else {
                Log.e("SYNC_COM", "Falló sync del comentario local ${c.id_comentario}")
            }
        }
    }


    suspend fun descargarComentariosDesdeServer(publicacionId: Int) {
        val response = RetrofitClient.api.obtenerComentariosServer(publicacionId)

        if (!response.isSuccessful || response.body()?.exito != true) {
            Log.e("SYNC_COM", "No se pudo obtener comentarios online")
            return
        }

        val lista = response.body()!!.datos

        for (c in lista) {

            // asegurar usuario remoto
            var usuarioLocal = usuarioDao.findByIdRemoto(c.id_usuario)

            if (usuarioLocal == null) {
                val avatarBytes = if (!c.avatar_usuario.isNullOrEmpty())
                    Base64.decode(c.avatar_usuario, Base64.DEFAULT)
                else ByteArray(0)

                val nuevoUsuario = Usuario(
                    id_usuario = 0,
                    id_remoto = c.id_usuario,
                    correo = "remote_${c.id_usuario}@placeholder",
                    contrasena = "",
                    nombre = "(remoto)",
                    apellido_paterno = "",
                    apellido_materno = "",
                    alias = c.alias,
                    telefono = null,
                    direccion = null,
                    avatar = avatarBytes,
                    sincronizado = true
                )

                val usuarioIdLocal = usuarioDao.insertUsuario(nuevoUsuario).toInt()
                usuarioLocal = nuevoUsuario.copy(id_usuario = usuarioIdLocal)
            }

            // 2. Crear comentario local
            val comentarioLocal = Comentario(
                id_comentario_remoto = c.id_comentario,
                id_publicacion = publicacionId,
                id_usuario = usuarioLocal.id_usuario,
                id_usuario_remoto = c.id_usuario,
                id_padre = null,
                id_padre_remoto = c.id_padre,
                comentario = c.comentario,
                fecha_hora_creacion = c.fecha_creacion,
                sincronizado = true
            )

            // 3. Insertar comentario
            val localId = comentarioDao.insertComentario(comentarioLocal).toInt()

            // 4. Resolver padre si existe
            if (c.id_padre != null) {
                val padreLocal = comentarioDao.getByRemoteId(c.id_padre)
                comentarioDao.updatePadreLocal(localId, padreLocal?.id_comentario)
            }
        }

        Log.d("SYNC_COM", "Comentarios sincronizados correctamente")
    }




}