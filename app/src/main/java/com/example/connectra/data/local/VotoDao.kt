package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.connectra.data.model.Voto

@Dao
interface VotoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoto(voto: Voto)

    @Query("""
        SELECT 
            id_voto,
            id_usuario,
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
}
