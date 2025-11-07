package com.example.connectra.ui.account.edit_posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.PublicacionRepository

class EditPostViewModelFactory(
    private val publicacionRepository: PublicacionRepository,
    private val publicacionId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditPostViewModel::class.java)) {
            return EditPostViewModel(publicacionRepository, publicacionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}