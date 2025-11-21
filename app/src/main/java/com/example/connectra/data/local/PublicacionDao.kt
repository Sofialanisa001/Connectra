package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import androidx.room.Query
import androidx.room.Update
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
            estado, fecha_creacion, fecha_modificacion, sincronizado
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
            P.estado, P.fecha_creacion, P.fecha_modificacion, P.sincronizado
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
            estado, fecha_creacion, fecha_modificacion, sincronizado
        FROM publicaciones 
        WHERE id_publicacion = :publicacionId
    """)
    suspend fun getPublicacionConDetallesPorId(publicacionId: Int): PublicacionConDetalles?

    // Obtiene publicaciones del usuario logueado
    @Transaction
    @Query("""
        SELECT 
            id_publicacion, id_usuario, titulo, descripcion, 
            estado, fecha_creacion, fecha_modificacion, sincronizado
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

    // Publicaciones favs
    @Transaction
    @Query("""
        SELECT 
            P.id_publicacion, P.id_usuario, P.titulo, P.descripcion, 
            P.estado, P.fecha_creacion, P.fecha_modificacion, sincronizado
        FROM publicaciones P
        INNER JOIN favoritos F ON P.id_publicacion = F.id_publicacion
        INNER JOIN usuarios U ON P.id_usuario = U.id_usuario
        WHERE 
            F.id_usuario = :usuarioId AND F.estado = 'ACTIVO' 
            AND P.estado = 'PUBLICADO'
            AND (
                (:orderBy = 'fecha' AND (
                    :query = '' 
                    OR
                    (:query != '' AND (
                        P.titulo LIKE '%' || :query || '%' OR 
                        P.descripcion LIKE '%' || :query || '%' OR 
                        U.alias LIKE '%' || :query || '%'
                    ))
                ))
                OR
                (:orderBy = 'titulo' AND P.titulo LIKE '%' || :query || '%')
                OR
                (:orderBy = 'usuario' AND (
                   (:query = '' AND U.alias LIKE '%' || :aliasQuery || '%')
                    OR
                    (:query != '' AND 
                        (P.titulo LIKE '%' || :query || '%' OR P.descripcion LIKE '%' || :query || '%') AND
                        (U.alias LIKE '%' || :aliasQuery || '%')
                    )
                ))
            )
        ORDER BY 
            CASE WHEN (:orderBy = 'fecha' OR :orderBy = 'usuario') AND :sortOrder = 'ASC' THEN P.fecha_creacion END ASC,
            CASE WHEN (:orderBy = 'fecha' OR :orderBy = 'usuario') AND :sortOrder = 'DESC' THEN P.fecha_creacion END DESC,
            
            CASE WHEN :orderBy = 'titulo' AND :sortOrder = 'ASC' THEN P.titulo END ASC,
            CASE WHEN :orderBy = 'titulo' AND :sortOrder = 'DESC' THEN P.titulo END DESC
    """)
    suspend fun getPublicacionesFavoritas(
        usuarioId: Int,
        query: String,
        aliasQuery: String,
        orderBy: String,
        sortOrder: String
    ): List<PublicacionConDetalles>

    // Obtener borradores
    @Transaction
    @Query("""
        SELECT 
            id_publicacion, id_usuario, titulo, descripcion, 
            estado, fecha_creacion, fecha_modificacion, sincronizado
        FROM publicaciones 
        WHERE id_usuario = :usuarioId AND estado = 'BORRADOR' 
        ORDER BY fecha_creacion DESC
    """)
    suspend fun getBorradoresPorUsuario(usuarioId: Int): List<PublicacionConDetalles>

    // Actualizar publicacion
    @Update
    suspend fun updatePublicacionEntidad(publicacion: Publicacion)

    // Imagenes activas por publicacion
    @Query("SELECT id_imagen FROM imagenes WHERE id_publicacion = :publicacionId AND estado = 'ACTIVO'") // <-- NUEVO
    suspend fun getImagenIdsPorPublicacion(publicacionId: Int): List<Int>

    // Actualiza estado de imagenes por ids
    @Query("UPDATE imagenes SET estado = :estado, fecha_modificacion = :timestamp WHERE id_imagen IN (:ids)") // <-- NUEVO
    suspend fun actualizarEstadoImagenesPorIds(estado: String, timestamp: String, ids: List<Int>)

    // Actualiza estado de publicacion
    @Query("""
    UPDATE imagenes
    SET 
        imagen = :nuevaImagen,
        descripcion = :nuevaDescripcion,
        estado = :nuevoEstado,
        fecha_modificacion = :fechaModificacion
    WHERE id_imagen = :idImagen
""")
    suspend fun actualizarImagenIndividual(
        idImagen: Int,
        nuevaImagen: ByteArray,
        nuevaDescripcion: String?,
        nuevoEstado: String,
        fechaModificacion: String
    )

    // Simular que se subiò al servidor
    @Query("UPDATE publicaciones SET sincronizado = 1 WHERE id_publicacion = :id")
    suspend fun marcarComoSincronizado(id: Int)

    // Obtener lo que falta para subir al servidor
    @Query("SELECT id_publicacion, id_usuario, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, sincronizado FROM publicaciones WHERE sincronizado = 0 AND estado = 'PUBLICADO'")
    suspend fun obtenerPendientesDeSubir(): List<Publicacion>

}