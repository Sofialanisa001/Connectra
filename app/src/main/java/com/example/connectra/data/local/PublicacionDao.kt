package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import androidx.room.Query
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.PublicacionConDetalles

@Dao
interface PublicacionDao {

    // Inserta una tabla
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPublicacion(publicacion: Publicacion): Long

    // Inserta una lista de imagenes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImagenes(imagenes: List<Imagen>)

    // Publicacion con imagenes
    @Transaction
    suspend fun insertPublicacionConImagenes(publicacion: Publicacion, imagenes: List<Imagen>) {
        val publicacionId = insertPublicacion(publicacion)

        val imagenesConId = imagenes.map {
            it.copy(id_publicacion = publicacionId.toInt())
        }

        insertImagenes(imagenesConId)
    }

    // Posts
    @Transaction
    @Query("""
        SELECT 
            id_publicacion, id_usuario, titulo, descripcion, 
            estado, fecha_creacion, fecha_modificacion
        FROM publicaciones 
        WHERE estado = 'PUBLICADO' 
        ORDER BY fecha_creacion DESC
    """)
    suspend fun getPublicacionesConDetalles(): List<PublicacionConDetalles>

    // Busqueda posts
    @Transaction
    @Query("""
        SELECT 
            P.id_publicacion, P.id_usuario, P.titulo, P.descripcion, 
            P.estado, P.fecha_creacion, P.fecha_modificacion
        FROM publicaciones P
        JOIN usuarios U ON P.id_usuario = U.id_usuario
        WHERE P.estado = 'PUBLICADO' AND (
            P.titulo LIKE '%' || :query || '%' OR
            P.descripcion LIKE '%' || :query || '%' OR
            U.alias LIKE '%' || :query || '%'
        )
        ORDER BY P.fecha_creacion DESC
    """)
    suspend fun buscarPublicacionesConDetalles(query: String): List<PublicacionConDetalles>

    // Publicacion con detalles por id
    @Transaction
    @Query("""
        SELECT 
            id_publicacion, id_usuario, titulo, descripcion, 
            estado, fecha_creacion, fecha_modificacion
        FROM publicaciones 
        WHERE id_publicacion = :publicacionId
    """)
    suspend fun getPublicacionConDetallesPorId(publicacionId: Int): PublicacionConDetalles?

    // Obtiene publicaciones del usuario logueado
    @Transaction
    @Query("""
        SELECT 
            id_publicacion, id_usuario, titulo, descripcion, 
            estado, fecha_creacion, fecha_modificacion
        FROM publicaciones 
        WHERE id_usuario = :usuarioId AND estado = 'PUBLICADO' 
        ORDER BY fecha_creacion DESC
    """)
    suspend fun getPublicacionesPorUsuario(usuarioId: Int): List<PublicacionConDetalles>

    // Eliminar publicacion
    @Query("""
        UPDATE publicaciones 
        SET estado = :nuevoEstado, fecha_modificacion = :timestamp 
        WHERE id_publicacion = :publicacionId
    """)
    suspend fun actualizarEstadoPublicacion(publicacionId: Int, nuevoEstado: String, timestamp: String)

    // Eliminar fotos de una publicacion
    @Query("""
        UPDATE imagenes 
        SET estado = :nuevoEstado, fecha_modificacion = :timestamp 
        WHERE id_publicacion = :publicacionId
    """)
    suspend fun actualizarEstadoImagenes(publicacionId: Int, nuevoEstado: String, timestamp: String)
}