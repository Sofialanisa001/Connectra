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
    suspend fun insertComentario(comentario: Comentario): Long



    // Obtiene solo los comentarios raíz
    @Transaction
    @Query("""
        SELECT C.*
        FROM comentarios C
        WHERE C.id_publicacion = :publicacionId AND C.id_padre IS NULL
        ORDER BY C.fecha_hora_creacion DESC
    """)
    suspend fun getComentariosRaizPorPublicacion(publicacionId: Int): List<ComentarioConUsuario>

    // Obtiene las respuestas para un comentario padre
    @Transaction
    @Query("""
        SELECT C.*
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

    @Query("""
    UPDATE comentarios 
    SET id_comentario_remoto = :remoteId,
        id_padre_remoto = :remoteIdPadre,
        sincronizado = 1
    WHERE id_comentario = :localId
    """)
    suspend fun actualizarIdRemoto(localId: Int, remoteId: Int, remoteIdPadre: Int?)

    @Query("""
    UPDATE comentarios 
        SET id_comentario_remoto = :idRemoto,
            sincronizado = 1
         WHERE id_comentario = :idLocal
    """)
    fun actualizarPadre(idLocal: Int, idRemoto: Int)

    @Query("SELECT * FROM comentarios WHERE id_comentario = :idLocal LIMIT 1")
    suspend fun getComentarioPorIdLocal(idLocal: Int): Comentario?
    @Query("SELECT * FROM comentarios WHERE id_comentario_remoto = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: Int): Comentario?

    @Query("SELECT id_comentario_remoto FROM comentarios WHERE id_comentario = :localId LIMIT 1")
    fun getRemoteIdByLocalId(localId: Int): Int?

    @Query("UPDATE comentarios SET id_padre = :padreLocalId WHERE id_comentario = :localId")
    suspend fun updatePadreLocal(localId: Int, padreLocalId: Int?)

    @Query("SELECT * FROM comentarios WHERE sincronizado = 0 ORDER BY fecha_hora_creacion ASC")
    suspend fun getComentariosPendientes(): List<Comentario>
}