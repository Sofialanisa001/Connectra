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
        SELECT 
            id_favorito, id_usuario, id_publicacion, estado
        FROM favoritos 
        WHERE id_publicacion = :publicacionId AND id_usuario = :usuarioId 
        LIMIT 1
    """)
    suspend fun getFavorito(publicacionId: Int, usuarioId: Int): Favorito?

    // Eliminar fav
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE id_publicacion = :publicacionId AND id_usuario = :usuarioId AND estado = 'ACTIVO' LIMIT 1)")
    suspend fun isFavorito(publicacionId: Int, usuarioId: Int): Boolean


}