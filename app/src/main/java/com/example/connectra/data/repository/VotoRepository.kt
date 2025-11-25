package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.VotoDao
import com.example.connectra.data.model.Voto
import com.example.connectra.data.remoto.RetrofitClient
import com.example.connectra.data.remoto.VotoDto

class VotoRepository(private val votoDao: VotoDao, private val publicacionRepository: PublicacionRepository, private val usuarioRepository: UsuarioRepository, private val comentarioRepository: ComentarioRepository) {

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

    // obtener pendientes
    suspend fun getPendientes(): List<Voto> =
        votoDao.getVotosPendientes()


    // llamar al server
    suspend fun enviarVotoAlServidor(voto: Voto): Boolean {
        return try {
            // id usuario remoto el usuario remoto
            val usuario = usuarioRepository.findUserById(voto.id_usuario)
            val idUsuarioRemoto = usuario?.id_remoto ?: return false

            // id REMOTO del comentario si aplica
            val idComentarioRemoto = if (voto.target == "COMENTARIO" && voto.id_comentario != null) {
                val comentarioLocal = comentarioRepository.getComentarioPorIdLocal(voto.id_comentario)
                comentarioLocal?.id_comentario_remoto ?: return false
            } else null

            val dto = VotoDto(
                id_usuario = idUsuarioRemoto,
                id_publicacion = voto.id_publicacion,
                id_comentario = idComentarioRemoto,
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
                        id_usuario = userId,
                        id_usuario_remoto = dto.id_usuario,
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


    suspend fun borrarVotoComentario(userId: Int, comentarioId: Int) {
        votoDao.borrarVotoComentario(userId, comentarioId)
    }

}
