package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.VotoDao
import com.example.connectra.data.model.Voto
import com.example.connectra.data.remoto.RetrofitClient
import com.example.connectra.data.remoto.VotoDto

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

    // ---------- NUEVO: obtener pendientes ----------
    suspend fun getPendientes(): List<Voto> =
        votoDao.getVotosPendientes()


    // ---------- NUEVO: llamar al server ----------
    suspend fun enviarVotoAlServidor(voto: Voto): Boolean {
        return try {

            val dto = VotoDto(
                id_usuario = voto.id_usuario,
                id_publicacion = voto.id_publicacion,
                id_comentario = voto.id_comentario,
                tipo = voto.tipo,
                target = voto.target,
                estado = voto.estado
            )

            val response = RetrofitClient.api.enviarVoto(dto)

            response.isSuccessful && (response.body()?.exito == true)

        } catch (e: Exception) {
            false
        }
    }
    suspend fun borrarVotoPublicacion(userId: Int, publicacionId: Int) {
        votoDao.borrarVotoPublicacion(userId, publicacionId)
    }


    // ---------- NUEVO: marcar sincronizado ----------
    suspend fun marcarComoSincronizado(idVoto: Int) {
        votoDao.marcarVotoSincronizado(idVoto)
    }

    suspend fun syncVotosUsuario(userId: Int) {
        val response = RetrofitClient.api.obtenerVotosUsuario(userId)

        if (response.isSuccessful && response.body()?.exito == true) {
            val votos = response.body()!!.votos

            // eliminar votos previos del usuario
            votoDao.borrarVotosUsuario(userId)

            // guardar sus votos actuales
            votos.forEach { dto ->
                votoDao.upsertVoto(
                    Voto(
                        id_voto = 0,
                        id_usuario = userId,
                        id_publicacion = dto.id_publicacion,
                        id_comentario = dto.id_comentario,
                        target = dto.target,
                        tipo = dto.tipo,
                        estado = "ACTIVO",
                        sincronizado = true,
                        estado_local = "SINCRONIZADO"
                    )
                )
            }
        }
    }

}
