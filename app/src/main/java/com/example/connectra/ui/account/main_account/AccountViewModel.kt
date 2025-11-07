package com.example.connectra.ui.account.main_account

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.launch


sealed class UpdateResult {
    object Success : UpdateResult()
    data class ErrorEmail(val message: String) : UpdateResult()
    data class ErrorAlias(val message: String) : UpdateResult()
    data class ErrorGeneral(val message: String) : UpdateResult()
}

class AccountViewModel(private val userRepository: UsuarioRepository) : ViewModel() {

    // LiveData para exponer la información del usuario a la UI
    private val _user = MutableLiveData<Usuario>()
    val user: LiveData<Usuario> = _user

    private val _updateStatus = MutableLiveData<UpdateResult>()
    val updateStatus: LiveData<UpdateResult> = _updateStatus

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

    // Actualiza los datos del usuario
    fun updateUser(
        usuarioActualizado: Usuario,
        nuevaContrasena: String?
    ) {
        viewModelScope.launch {
            try {
                userRepository.updateUserInLocalDB(usuarioActualizado, nuevaContrasena)
                _updateStatus.postValue(UpdateResult.Success)

            } catch (e: Exception) {
                when {
                    e is SQLiteConstraintException && e.message != null -> {
                        when {
                            e.message!!.contains(".correo") ->
                                _updateStatus.postValue(UpdateResult.ErrorEmail("Este correo ya está en uso."))
                            e.message!!.contains(".alias") ->
                                _updateStatus.postValue(UpdateResult.ErrorAlias("Este alias ya está en uso."))
                            else ->
                                _updateStatus.postValue(UpdateResult.ErrorGeneral("Error al guardar en la base de datos."))
                        }
                    }
                    else -> _updateStatus.postValue(UpdateResult.ErrorGeneral(e.message ?: "Error desconocido al actualizar"))
                }
            }
        }
    }
}