package com.example.connectra.data.repository

import com.example.connectra.data.local.ComentarioDao
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.ComentarioConUsuario

class ComentarioRepository(private val comentarioDao: ComentarioDao) {

    // Inserta comentario o respuesta
    suspend fun insertarComentario(comentario: Comentario) {
        comentarioDao.insertComentario(comentario)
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