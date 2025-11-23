package com.example.connectra.data.repository

import com.example.connectra.data.local.VotoDao
import com.example.connectra.data.model.Voto

class VotoRepository(private val votoDao: VotoDao) {

    // Insertar / actualizar voto
    suspend fun upsertVoto(voto: Voto) {
        votoDao.upsertVoto(voto)
    }

    // Busca voto para publicacion
    suspend fun getVotoPublicacion(publicacionId: Int, usuarioId: Int): Voto? {
        return votoDao.getVotoPublicacion(publicacionId, usuarioId)
    }

    // Busca voto para comentario
    suspend fun getVotoComentario(comentarioId: Int, usuarioId: Int): Voto? {
        return votoDao.getVotoComentario(comentarioId, usuarioId)
    }

    // Likes activos para publicacion
    suspend fun getLikesPublicacion(publicacionId: Int): Int {
        return votoDao.getLikeCountPublicacion(publicacionId)
    }

    // Dislikes activos para publicacion
    suspend fun getDislikesPublicacion(publicacionId: Int): Int {
        return votoDao.getDislikeCountPublicacion(publicacionId)
    }

    // Likes activos para comentario
    suspend fun getLikesComentario(comentarioId: Int): Int {
        return votoDao.getLikeCountComentario(comentarioId)
    }

    // Dislikes activos para comentario
    suspend fun getDislikesComentario(comentarioId: Int): Int {
        return votoDao.getDislikeCountComentario(comentarioId)
    }
}
