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
                val exito = userRepository.updateUserStrict(usuarioActualizado, nuevaContrasena)

                if (exito) {
                    _user.postValue(usuarioActualizado)
                    _updateStatus.postValue(UpdateResult.Success)
                }

            } catch (e: Exception) {
                android.util.Log.e("ERROR_PERFIL", "Error crudo: ${e.message}")
                e.printStackTrace()

                val mensaje = e.message?.lowercase() ?: ""

                when {
                    mensaje.contains("network_error") || mensaje.contains("connect") -> {
                        _updateStatus.postValue(
                            UpdateResult.ErrorGeneral("No tienes conexión a internet para actualizar tu perfil.")
                        )
                    }

                    mensaje.contains("duplicate") && mensaje.contains("correo") -> {
                        _updateStatus.postValue(UpdateResult.ErrorEmail("Este correo ya está en uso."))
                    }

                    mensaje.contains("duplicate") && mensaje.contains("alias") -> {
                        _updateStatus.postValue(UpdateResult.ErrorAlias("Este alias ya está en uso."))
                    }

                    else -> {
                        val textoLimpio = mensaje
                            .replace("logic_error:", "")
                            .replace("server_error:", "")
                            .trim()

                        _updateStatus.postValue(UpdateResult.ErrorGeneral(textoLimpio))
                    }
                }
            }
        }
    }
}