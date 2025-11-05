package com.example.connectra.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.PublicacionRepository

class FeedViewModelFactory(
    private val publicacionRepository: PublicacionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FeedViewModel(publicacionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}