package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion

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
}