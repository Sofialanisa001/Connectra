package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.connectra.data.model.Voto

@Dao
interface VotoDao {

    // Insertar voto
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoto(voto: Voto)

    // Busca voto para publicacion
    @Query("""
        SELECT 
            id_voto, id_usuario, id_publicacion, id_comentario, tipo, estado
        FROM votos 
        WHERE id_publicacion = :publicacionId AND id_usuario = :usuarioId 
        LIMIT 1
    """)
    suspend fun getVotoPublicacion(publicacionId: Int, usuarioId: Int): Voto?

    // Busca voto para comentario
    @Query("""
        SELECT 
            id_voto, id_usuario, id_publicacion, id_comentario, tipo, estado
        FROM votos 
        WHERE id_comentario = :comentarioId AND id_usuario = :usuarioId 
        LIMIT 1
    """)
    suspend fun getVotoComentario(comentarioId: Int, usuarioId: Int): Voto?

    // Likes activos para publicacion
    @Query("SELECT COUNT(*) FROM votos WHERE id_publicacion = :publicacionId AND tipo = 'LIKE' AND estado = 'ACTIVO'")
    suspend fun getLikeCountPublicacion(publicacionId: Int): Int

    // Dislikes activos para publicacion
    @Query("SELECT COUNT(*) FROM votos WHERE id_publicacion = :publicacionId AND tipo = 'DISLIKE' AND estado = 'ACTIVO'")
    suspend fun getDislikeCountPublicacion(publicacionId: Int): Int

    // Likes activos para comentario
    @Query("SELECT COUNT(*) FROM votos WHERE id_comentario = :comentarioId AND tipo = 'LIKE' AND estado = 'ACTIVO'")
    suspend fun getLikeCountComentario(comentarioId: Int): Int

    // Dislikes activos para comentario
    @Query("SELECT COUNT(*) FROM votos WHERE id_comentario = :comentarioId AND tipo = 'DISLIKE' AND estado = 'ACTIVO'")
    suspend fun getDislikeCountComentario(comentarioId: Int): Int
}