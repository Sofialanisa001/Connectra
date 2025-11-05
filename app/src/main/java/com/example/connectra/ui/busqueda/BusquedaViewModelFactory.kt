package com.example.connectra.ui.busqueda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.PublicacionRepository

class BusquedaViewModelFactory(
    private val publicacionRepository: PublicacionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BusquedaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BusquedaViewModel(publicacionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}