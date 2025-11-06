package com.example.connectra.ui.busqueda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.FavoritoRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.VotoRepository

class BusquedaViewModelFactory(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val loggedInUserId: Int
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BusquedaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BusquedaViewModel(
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