package com.example.connectra.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.FavoritoRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.VotoRepository

class FeedViewModelFactory(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val loggedInUserId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeedViewModel::class.java)) {
            return FeedViewModel(
                publicacionRepository,
                votoRepository,
                favoritoRepository,
                comentarioRepository,
                loggedInUserId
            ) as T
        }
        if (loggedInUserId == -1) {
            throw IllegalStateException("No hay usuario logueado")
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}