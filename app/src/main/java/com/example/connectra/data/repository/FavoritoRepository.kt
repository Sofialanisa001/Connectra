package com.example.connectra.data.repository

import com.example.connectra.data.local.FavoritoDao
import com.example.connectra.data.model.Favorito

class FavoritoRepository(private val favoritoDao: FavoritoDao) {

    // Insertar fav
    suspend fun upsertFavorito(favorito: Favorito) {
        favoritoDao.upsertFavorito(favorito)
    }

    // Obtener fav
    suspend fun getFavorito(publicacionId: Int, usuarioId: Int): Favorito? {
        return favoritoDao.getFavorito(publicacionId, usuarioId)
    }

    // Eliminar fav
    suspend fun isFavorito(publicacionId: Int, usuarioId: Int): Boolean {
        return favoritoDao.isFavorito(publicacionId, usuarioId)
    }
}