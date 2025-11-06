package com.example.connectra.ui.post_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.FavoritoRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.UsuarioRepository
import com.example.connectra.data.repository.VotoRepository

class DetallePostViewModelFactory(
    private val publicacionId: Int,
    private val loggedInUserId: Int,
    private val usuarioRepository: UsuarioRepository,
    private val publicacionRepository: PublicacionRepository,
    private val comentarioRepository: ComentarioRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetallePostViewModel::class.java)) {
            return DetallePostViewModel(
                publicacionId = publicacionId,
                loggedInUserId = loggedInUserId,
                usuarioRepository = usuarioRepository,
                publicacionRepository = publicacionRepository,
                comentarioRepository = comentarioRepository,
                votoRepository = votoRepository,
                favoritoRepository = favoritoRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}