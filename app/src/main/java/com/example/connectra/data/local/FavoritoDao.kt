package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.connectra.data.model.Favorito

@Dao
interface FavoritoDao {

    // Insertar fav
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorito(favorito: Favorito)

    // Obtener fav
    @Query("""
        SELECT *
        FROM favoritos 
        WHERE id_publicacion = :publicacionId AND id_usuario = :usuarioId 
        LIMIT 1
    """)
    suspend fun getFavorito(publicacionId: Int, usuarioId: Int): Favorito?

    // Eliminar fav (verificar si existe y está activo)
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE id_publicacion = :publicacionId AND id_usuario = :usuarioId AND estado = 'ACTIVO' LIMIT 1)")
    suspend fun isFavorito(publicacionId: Int, usuarioId: Int): Boolean

    // Sincronizacion
    @Query("SELECT * FROM favoritos WHERE sincronizado = 0")
    suspend fun getFavoritosPendientes(): List<Favorito>

    @Query("UPDATE favoritos SET sincronizado = 1 WHERE id_favorito = :id")
    suspend fun marcarComoSincronizado(id: Int)
}