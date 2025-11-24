package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.FavoritoDao
import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.model.Favorito
import com.example.connectra.data.remoto.FavoritoDto
import com.example.connectra.data.remoto.RetrofitClient

class FavoritoRepository(
    private val favoritoDao: FavoritoDao,
    private val usuarioDao: UsuarioDao
) {

    suspend fun upsertFavorito(favorito: Favorito) {
        val favoritoLocal = favorito.copy(sincronizado = false)
        favoritoDao.upsertFavorito(favoritoLocal)

        try {
            syncPendientes()
        } catch (e: Exception) {
            Log.e("FAV_SYNC", "Offline: ${e.message}")
        }
    }

    suspend fun syncPendientes() {
        val pendientes = favoritoDao.getFavoritosPendientes()
        if (pendientes.isEmpty()) return

        val dtos = pendientes.mapNotNull { favLocal ->
            val usuario = usuarioDao.findUsuarioById(favLocal.id_usuario)

            if (usuario?.id_remoto != null) {
                FavoritoDto(
                    id_usuario = usuario.id_remoto,
                    id_publicacion = favLocal.id_publicacion,
                    estado = favLocal.estado
                )
            } else {
                Log.w("FAV_SYNC", "Usuario local ${favLocal.id_usuario} no sincronizado aún.")
                null
            }
        }

        if (dtos.isEmpty()) return

        try {
            val response = RetrofitClient.api.sincronizarFavoritos(dtos)

            if (response.isSuccessful && response.body()?.exito == true) {
                Log.d("FAV_SYNC", "Sincronizados ${dtos.size} favoritos.")
                pendientes.forEach {
                    favoritoDao.marcarComoSincronizado(it.id_favorito)
                }
            } else {
                Log.e("FAV_SYNC", "Error servidor: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e("FAV_SYNC", "Error red: ${e.message}")
            throw e
        }
    }

    suspend fun descargarFavoritosDelServidor(idUsuarioRemoto: Int) {
        try {
            val response = RetrofitClient.api.obtenerFavoritosUsuario(idUsuarioRemoto)

            if (response.isSuccessful && response.body()?.exito == true) {
                val listaFavoritos = response.body()!!.datos

                val usuarioLocal = usuarioDao.findByIdRemoto(idUsuarioRemoto) ?: return
                val idLocal = usuarioLocal.id_usuario

                listaFavoritos.forEach { dto ->
                    val fav = Favorito(
                        id_usuario = idLocal,
                        id_publicacion = dto.id_publicacion,
                        estado = "ACTIVO",
                        sincronizado = true,
                        estado_local = "CREADO"
                    )
                    favoritoDao.upsertFavorito(fav)
                }
                Log.d("FAV_SYNC", "Descargados ${listaFavoritos.size} favoritos del servidor.")
            }
        } catch (e: Exception) {
            Log.e("FAV_SYNC", "Error al descargar favoritos: ${e.message}")
        }
    }

    suspend fun getFavorito(publicacionId: Int, usuarioId: Int): Favorito? {
        return favoritoDao.getFavorito(publicacionId, usuarioId)
    }

    suspend fun isFavorito(publicacionId: Int, usuarioId: Int): Boolean {
        return favoritoDao.isFavorito(publicacionId, usuarioId)
    }
}