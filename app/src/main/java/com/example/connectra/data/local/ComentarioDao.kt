package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.ComentarioConUsuario

@Dao
interface ComentarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComentario(comentario: Comentario)

    // Obtiene solo los comentarios raíz
    @Transaction
    @Query("""
        SELECT C.id_comentario, C.id_publicacion, C.id_usuario, C.id_padre, 
               C.comentario, C.fecha_hora_creacion
        FROM comentarios C
        WHERE C.id_publicacion = :publicacionId AND C.id_padre IS NULL
        ORDER BY C.fecha_hora_creacion DESC
    """)
    suspend fun getComentariosRaizPorPublicacion(publicacionId: Int): List<ComentarioConUsuario>

    // Obtiene las respuestas para un comentario padre
    @Transaction
    @Query("""
        SELECT C.id_comentario, C.id_publicacion, C.id_usuario, C.id_padre, 
               C.comentario, C.fecha_hora_creacion
        FROM comentarios C
        WHERE C.id_padre = :comentarioPadreId
        ORDER BY C.fecha_hora_creacion DESC
    """)
    suspend fun getRespuestasParaComentario(comentarioPadreId: Int): List<ComentarioConUsuario>

    // Contador comentarios raíz
    @Query("SELECT COUNT(*) FROM comentarios WHERE id_padre = :comentarioPadreId")
    suspend fun getRespuestasCount(comentarioPadreId: Int): Int

    // Contador total comentarios
    @Query("SELECT COUNT(*) FROM comentarios WHERE id_publicacion = :publicacionId")
    suspend fun getComentarioCountForPublicacion(publicacionId: Int): Int
}