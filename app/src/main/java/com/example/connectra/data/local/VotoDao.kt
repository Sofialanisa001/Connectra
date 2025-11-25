package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.Voto

@Dao
interface VotoDao {

    @Upsert
    suspend fun upsertVoto(voto: Voto)
    @Query("""
    DELETE FROM votos
    WHERE id_usuario = :userId
      AND id_comentario = :comentarioId
""")
    suspend fun borrarVotoComentario(userId: Int, comentarioId: Int)

    @Query("""
        SELECT 
            id_voto,
            id_usuario,
            id_usuario_remoto,
            id_publicacion,
            id_comentario,
            target,
            tipo,
            estado,
            sincronizado,
            estado_local
        FROM votos
        WHERE id_publicacion = :publicacionId
          AND id_usuario = :usuarioId
        LIMIT 1
    """)
    suspend fun getVotoPublicacion(publicacionId: Int, usuarioId: Int): Voto?

    @Query("""
        SELECT 
            id_voto,
            id_usuario,
            id_usuario_remoto,
            id_publicacion,
            id_comentario,
            target,
            tipo,
            estado,
            sincronizado,
            estado_local
        FROM votos
        WHERE id_comentario = :comentarioId
          AND id_usuario = :usuarioId
        LIMIT 1
    """)
    suspend fun getVotoComentario(comentarioId: Int, usuarioId: Int): Voto?

    @Query("""
        SELECT COUNT(*) 
        FROM votos
        WHERE id_publicacion = :publicacionId
          AND tipo = 'LIKE'
          AND estado = 'ACTIVO'
    """)
    suspend fun getLikeCountPublicacion(publicacionId: Int): Int

    @Query("""
        SELECT COUNT(*) 
        FROM votos
        WHERE id_publicacion = :publicacionId
          AND tipo = 'DISLIKE'
          AND estado = 'ACTIVO'
    """)
    suspend fun getDislikeCountPublicacion(publicacionId: Int): Int

    @Query("""
        SELECT COUNT(*) 
        FROM votos
        WHERE id_comentario = :comentarioId
          AND tipo = 'LIKE'
          AND estado = 'ACTIVO'
    """)
    suspend fun getLikeCountComentario(comentarioId: Int): Int

    @Query("""
        SELECT COUNT(*) 
        FROM votos
        WHERE id_comentario = :comentarioId
          AND tipo = 'DISLIKE'
          AND estado = 'ACTIVO'
    """)
    suspend fun getDislikeCountComentario(comentarioId: Int): Int

    // Obtener votos que NO están sincronizados
    @Query("SELECT * FROM votos WHERE sincronizado = 0")
    suspend fun getVotosPendientes(): List<Voto>

    // Marcar voto sincronizado
    @Query("UPDATE votos SET sincronizado = 1, estado_local = 'SINCRONIZADO' WHERE id_voto = :idVoto")
    suspend fun marcarVotoSincronizado(idVoto: Int)

    @Query("DELETE FROM votos WHERE id_usuario = :userId AND id_publicacion = :publicacionId")
    suspend fun borrarVotoPublicacion(userId: Int, publicacionId: Int)
    @Query("DELETE FROM votos WHERE id_usuario = :userId")
    suspend fun borrarVotosUsuario(userId: Int)




}
