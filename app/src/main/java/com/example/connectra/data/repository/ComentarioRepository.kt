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
}