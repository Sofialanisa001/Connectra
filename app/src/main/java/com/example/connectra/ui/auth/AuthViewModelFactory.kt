package com.example.connectra.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.UsuarioRepository

// Crea el ViewModel y le pasa el repositorio para interactuar con los datos
class AuthViewModelFactory(private val repository: UsuarioRepository, private val publicacionRepository: PublicacionRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository, publicacionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}