package com.example.connectra.ui.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

class AccountViewModel(private val userRepository: UsuarioRepository) : ViewModel() {

    // LiveData para exponer la información del usuario a la UI
    private val _user = MutableLiveData<Usuario>()
    val user: LiveData<Usuario> = _user

    // Carga los datos del usuario
    fun loadUserData(id: Int) {
        viewModelScope.launch {
            val usuario = userRepository.findUserById(id)
            if (usuario != null) {
                _user.postValue(usuario)
            } else {

            }
        }
    }
}