package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.FavoritoDao
import com.example.connectra.data.model.Favorito
import com.example.connectra.data.remoto.FavoritoDto
import com.example.connectra.data.remoto.RetrofitClient

class FavoritoRepository(private val favoritoDao: FavoritoDao) {

    // Guardar local y tratar de subir (Offline-First)
    suspend fun upsertFavorito(favorito: Favorito) {
        val favoritoLocal = favorito.copy(sincronizado = false)
        favoritoDao.upsertFavorito(favoritoLocal)

        try {
            syncPendientes()
        } catch (e: Exception) {
            Log.e("FAV_SYNC", "No se pudo sincronizar ahora (modo offline): ${e.message}")
        }
    }

    suspend fun syncPendientes() {
        val pendientes = favoritoDao.getFavoritosPendientes()

        if (pendientes.isEmpty()) return

        val dtos = pendientes.map {
            FavoritoDto(it.id_usuario, it.id_publicacion, it.estado)
        }

        try {
            val response = RetrofitClient.api.sincronizarFavoritos(dtos)

            if (response.isSuccessful && response.body()?.exito == true) {
                Log.d("FAV_SYNC", "Sincronizados ${pendientes.size} favoritos con éxito.")

                pendientes.forEach {
                    favoritoDao.marcarComoSincronizado(it.id_favorito)
                }
            } else {
                Log.e("FAV_SYNC", "Error del servidor al sincronizar: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e("FAV_SYNC", "Error de red al sincronizar: ${e.message}")
            throw e
        }
    }


    suspend fun getFavorito(publicacionId: Int, usuarioId: Int): Favorito? {
        return favoritoDao.getFavorito(publicacionId, usuarioId)
    }

    suspend fun isFavorito(publicacionId: Int, usuarioId: Int): Boolean {
        return favoritoDao.isFavorito(publicacionId, usuarioId)
    }
}