package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.ComentarioDao
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.ComentarioConUsuario
import com.example.connectra.data.remoto.ComentarioRemotoDto
import com.example.connectra.data.remoto.ComentarioRemotoDtoCrear
import com.example.connectra.data.remoto.CrearPublicacionDto
import com.example.connectra.data.remoto.RetrofitClient

class ComentarioRepository(private val comentarioDao: ComentarioDao) {

    // Inserta comentario o respuesta
    suspend fun insertarComentario(c: Comentario): Int {
        return comentarioDao.insertComentario(c).toInt()
    }

    suspend fun crearComentarioServer(comentario: Comentario, localId: Int, userId: Int): Int? {
        return try {

            val dto = ComentarioRemotoDtoCrear(
                id_publicacion = comentario.id_publicacion,
                id_usuario = userId,
                id_padre = comentario.id_padre,
                comentario = comentario.comentario,
                fecha_creacion = comentario.fecha_hora_creacion
            )
            Log.d("API_PUB", "Respuesta crear-comentario: code=${dto}")

            val response = RetrofitClient.api.crearComentarioServer(dto)

            Log.d("API_PUB", "Respuesta crear-comentario: code=${response.code()}, body=${response.body()}")

            if (response.isSuccessful && response.body()?.exito == true) {
                val remoteId = response.body()!!.id_comentario!!
                comentarioDao.actualizarIdRemoto(localId, remoteId)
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