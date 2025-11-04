package com.example.connectra.ui.auth

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

sealed class RegistrationResult {
    object Success : RegistrationResult()
    data class Error(val message: String) : RegistrationResult()
}

class AuthViewModel(private val userRepository: UsuarioRepository) : ViewModel() {

    private val _registrationStatus = MutableLiveData<RegistrationResult>()
    val registrationStatus: LiveData<RegistrationResult> = _registrationStatus

    fun registerUser(
        email: String,
        pass: String,
        nombre: String,
        apPaterno: String,
        apMaterno: String,
        alias: String,
        telefono: String?,
        direccion: String?,
        avatar: ByteArray
    ) {
        viewModelScope.launch {
            try {
                val nuevoUsuario = Usuario(
                    correo = email,
                    contrasena = pass,
                    nombre = nombre,
                    apellido_paterno = apPaterno,
                    apellido_materno = apMaterno,
                    alias = alias,
                    telefono = telefono,
                    direccion = direccion,
                    avatar = avatar
                )

                userRepository.registerUserInLocalDB(nuevoUsuario)
                _registrationStatus.postValue(RegistrationResult.Success)

            } catch (e: Exception) {
                val errorMessage = when {
                    // Revisa si es un error de BD
                    e is SQLiteConstraintException && e.message != null -> {
                        when {
                            // Revisa si el mensaje de error contiene el nombre de la columna
                            e.message!!.contains(".correo") -> "El correo electrónico ya está registrado."
                            e.message!!.contains(".alias") -> "El alias ya está en uso. Escribe otro."
                            else -> "Error al guardar en la base de datos."
                        }
                    }
                    // Error general
                    else -> e.message ?: "Error desconocido al registrar"
                }
                _registrationStatus.postValue(RegistrationResult.Error(errorMessage))
            }
        }
    }
}