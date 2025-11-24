package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.ComentarioDao
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.ComentarioConUsuario
import com.example.connectra.data.remoto.ComentarioRemotoDtoCrear
import com.example.connectra.data.remoto.RetrofitClient

class ComentarioRepository(private val comentarioDao: ComentarioDao) {

    // Inserta comentario o respuesta
    suspend fun insertarComentario(c: Comentario): Int {
        return comentarioDao.insertComentario(c).toInt()
    }

    suspend fun crearComentarioServer(comentario: Comentario, localId: Int, userId: Int): Int? {
        return try {
            Log.e("API_COM", "remote i id_padre: $userId")

            val dto = ComentarioRemotoDtoCrear(
                id_publicacion = comentario.id_publicacion,
                id_usuario = userId,
                id_padre = comentario.id_padre_remoto,
                comentario = comentario.comentario,
                fecha_creacion = comentario.fecha_hora_creacion
            )
            Log.e("API_COM", "remote i id_padre: $dto")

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

    suspend fun syncPendientes(userIdRemoto: Int) {
        val pendientes = comentarioDao.getComentariosPendientes()

        for (c in pendientes) {

            val remoteId = crearComentarioServer(c, c.id_comentario, userIdRemoto)

            if (remoteId != null) {
                Log.e("SYNC_COM", "Comentario ${c.id_comentario} sincronizado con ID remoto $remoteId")
            } else {
                Log.e("SYNC_COM", "Falló sync del comentario local ${c.id_comentario}")
            }
        }
    }

    suspend fun descargarComentariosDesdeServer(publicacionId: Int) {
        val response = RetrofitClient.api.obtenerComentariosServer(publicacionId)
        if (!response.isSuccessful || response.body().isNullOrEmpty()) return

        val lista = response.body()!!

        for (c in lista) {
            val comentarioLocal = Comentario(
                id_comentario = 0,
                id_comentario_remoto = c.id_comentario,
                id_publicacion = c.id_publicacion,
                id_usuario = c.id_usuario,
                id_usuario_remoto = c.id_usuario,
                id_padre = null,
                id_padre_remoto = c.id_padre,
                comentario = c.comentario,
                fecha_hora_creacion = c.fecha_creacion,
                sincronizado = true
            )

            val localId = comentarioDao.insertComentario(comentarioLocal).toInt()

            // resolver padre si existe
            if (c.id_padre != 0) {
                val padre = comentarioDao.getByRemoteId(c.id_padre)
                comentarioDao.updatePadreLocal(localId, padre?.id_comentario)
            }
        }
    }


}