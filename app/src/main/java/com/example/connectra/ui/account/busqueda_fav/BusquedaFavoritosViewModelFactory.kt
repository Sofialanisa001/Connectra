package com.example.connectra.ui.account.busqueda_fav

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.FavoritoRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.VotoRepository
import com.example.connectra.data.repository.UsuarioRepository

class BusquedaFavoritosViewModelFactory(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val usuarioRepository: UsuarioRepository,
    private val loggedInUserId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BusquedaFavoritosViewModel::class.java)) {
            return BusquedaFavoritosViewModel(
                publicacionRepository,
                votoRepository,
                favoritoRepository,
                comentarioRepository,
                loggedInUserId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}