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
    suspend fun insertPublicacionConImagenes(
        publicacion: Publicacion,
        imagenes: List<Imagen>
    ): Long {

        val idLocal = insertPublicacion(publicacion)
        val imagenesActualizadas = imagenes.map {
            it.copy(id_publicacion = idLocal.toInt())
        }

        insertImagenes(imagenesActualizadas)

        return idLocal
    }


    // Posts
    @Transaction
    @Query("SELECT id_publicacion, id_usuario, id_usuario_remoto, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, comentarios, sincronizado, likes, dislikes FROM publicaciones ORDER BY fecha_creacion DESC")
    suspend fun getPublicacionesConDetalles(): List<PublicacionConDetalles>

    // Busqueda posts
    @Transaction
    @Query("""
        SELECT 
           P. id_publicacion, P.id_usuario, P.id_usuario_remoto, P.titulo, P.descripcion, P.estado, P.fecha_creacion, P.fecha_modificacion, P.comentarios, P.sincronizado, P.likes, P.dislikes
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
            id_publicacion, id_usuario, id_usuario_remoto, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, comentarios, sincronizado, likes, dislikes
        FROM publicaciones 
        WHERE id_publicacion = :publicacionId
    """)
    suspend fun getPublicacionConDetallesPorId(publicacionId: Int): PublicacionConDetalles?

    // Obtiene publicaciones del usuario logueado
    @Transaction
    @Query("""
        SELECT 
            p.id_publicacion, p.id_usuario, p.id_usuario_remoto, p.titulo, p.descripcion, p.estado, p.fecha_creacion, p.fecha_modificacion, p.comentarios, p.sincronizado, p.likes, p.dislikes
        FROM publicaciones AS p
        WHERE id_usuario = :usuarioId AND p.estado = 'PUBLICADO' 
        ORDER BY p.fecha_creacion DESC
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
        P.id_publicacion, P.id_usuario, P.id_usuario_remoto, P.titulo, P.descripcion, P.estado, P.fecha_creacion, P.fecha_modificacion, P.comentarios, P.sincronizado, P.likes, P.dislikes
    FROM publicaciones P
    INNER JOIN favoritos F ON P.id_publicacion = F.id_publicacion
    INNER JOIN usuarios U ON P.id_usuario = U.id_usuario
    WHERE 
        F.id_usuario = :usuarioId 
        AND F.estado = 'ACTIVO' 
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
                    (P.titulo LIKE '%' || :query || '%' OR 
                     P.descripcion LIKE '%' || :query || '%') AND
                    (U.alias LIKE '%' || :aliasQuery || '%')
                )
            ))
        )
    ORDER BY 
        CASE WHEN (:orderBy = 'fecha' OR :orderBy = 'usuario') 
             AND :sortOrder = 'ASC' THEN P.fecha_creacion END ASC,
        CASE WHEN (:orderBy = 'fecha' OR :orderBy = 'usuario') 
             AND :sortOrder = 'DESC' THEN P.fecha_creacion END DESC,
        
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
           id_publicacion, id_usuario, id_usuario_remoto, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, comentarios, sincronizado, likes, dislikes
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

    @Query("SELECT id_imagen, id_publicacion, imagen, descripcion, estado, fecha_creacion, fecha_modificacion FROM imagenes WHERE id_imagen = :id LIMIT 1")
    suspend fun getImagenById(id: Int): Imagen?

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

    @Query("SELECT id_publicacion, id_usuario, id_usuario_remoto, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, comentarios, sincronizado, likes, dislikes FROM publicaciones WHERE sincronizado = 0 AND estado = 'PUBLICADO'\n")
    suspend fun getPendientes(): List<Publicacion>

    // Simular que se subiò al servidor
    @Query("UPDATE publicaciones SET sincronizado = 1 WHERE id_publicacion = :id")
    suspend fun marcarComoSincronizado(id: Int)

    @Query("DELETE FROM imagenes")
    suspend fun borrarTodasLasImagenes()

    @Query("DELETE FROM publicaciones")
    suspend fun borrarTodasLasPublicaciones()

    @Transaction
    suspend fun borrarTodoElFeed() {
        borrarTodasLasImagenes()
        borrarTodasLasPublicaciones()
    }

    // Obtener lo que falta para subir al servidor
    @Query("SELECT id_publicacion, id_usuario, id_usuario_remoto, titulo, descripcion, estado, fecha_creacion, fecha_modificacion, comentarios, sincronizado, likes, dislikes FROM publicaciones WHERE sincronizado = 0 AND estado = 'PUBLICADO'")
    suspend fun obtenerPendientesDeSubir(): List<Publicacion>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSinAutoID(publicacion: Publicacion)

    @Query("""
    UPDATE publicaciones 
    SET id_publicacion = :nuevoIdRemoto, sincronizado = 1 
    WHERE id_publicacion = :idLocal
""")
    suspend fun reemplazarIdLocalConRemoto(idLocal: Int, nuevoIdRemoto: Int)

    @Query("SELECT id_publicacion FROM publicaciones WHERE id_usuario_remoto IS NOT NULL")
    suspend fun getAllRemoteIds(): List<Int>

    @Query("""
    UPDATE publicaciones 
    SET estado = :nuevoEstado 
    WHERE id_publicacion = :idRemoto
""")
    suspend fun actualizarEstadoPublicacionPorIdRemoto(idRemoto: Int, nuevoEstado: String)

    @Query("DELETE FROM imagenes WHERE id_publicacion = :idRemoto")
    suspend fun eliminarImagenesDePublicacion(idRemoto: Int)

    @Query("DELETE FROM publicaciones WHERE id_publicacion = :idRemoto")
    suspend fun eliminarPublicacion(idRemoto: Int)

    @Query("UPDATE imagenes SET id_publicacion = :nuevoIdRemoto WHERE id_publicacion = :idLocal")
    suspend fun actualizarIdPublicacionEnImagenes(idLocal: Int, nuevoIdRemoto: Int)

    @Transaction
    suspend fun reemplazarIdLocalConRemotoYActualizarImagenes(idLocal: Int, nuevoIdRemoto: Int) {
        reemplazarIdLocalConRemoto(idLocal, nuevoIdRemoto)
        actualizarIdPublicacionEnImagenes(idLocal, nuevoIdRemoto)
    }
    @Query("UPDATE publicaciones SET likes = likes + 1 WHERE id_publicacion = :publicacionId")
    suspend fun incrementarLike(publicacionId: Int)

    @Query("UPDATE publicaciones SET likes = likes - 1 WHERE id_publicacion = :publicacionId AND likes > 0")
    suspend fun decrementarLike(publicacionId: Int)

    @Query("UPDATE publicaciones SET dislikes = dislikes + 1 WHERE id_publicacion = :publicacionId")
    suspend fun incrementarDislike(publicacionId: Int)

    @Query("UPDATE publicaciones SET dislikes = dislikes - 1 WHERE id_publicacion = :publicacionId AND dislikes > 0")
    suspend fun decrementarDislike(publicacionId: Int)
}