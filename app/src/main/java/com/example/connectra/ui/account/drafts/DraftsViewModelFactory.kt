package com.example.connectra.ui.account.drafts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.connectra.data.repository.PublicacionRepository

class DraftsViewModelFactory(
    private val publicacionRepository: PublicacionRepository,
    private val loggedInUserId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DraftsViewModel::class.java)) {
            return DraftsViewModel(
                publicacionRepository,
                loggedInUserId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}