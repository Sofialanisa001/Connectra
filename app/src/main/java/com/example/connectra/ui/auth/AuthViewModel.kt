package com.example.connectra.ui.auth

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

sealed class RegistrationResult {
    object Success : RegistrationResult()
    data class ErrorEmail(val message: String) : RegistrationResult()
    data class ErrorAlias(val message: String) : RegistrationResult()
    data class ErrorGeneral(val message: String) : RegistrationResult()
    object Loading : RegistrationResult()
}

sealed class LoginResult {
    data class Success(val usuario: Usuario) : LoginResult()
    data class Error(val message: String) : LoginResult()
    object Loading : LoginResult()
}

class AuthViewModel(private val userRepository: UsuarioRepository, private val publicacionRepository: PublicacionRepository) : ViewModel() {
    // Register
    private val _registrationStatus = MutableLiveData<RegistrationResult>()
    val registrationStatus: LiveData<RegistrationResult> = _registrationStatus

    // Login
    private val _loginStatus = MutableLiveData<LoginResult>()
    val loginStatus: LiveData<LoginResult> = _loginStatus

    // Logica registro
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
            _registrationStatus.postValue(RegistrationResult.Loading)

            try {
                // Crear el objeto
                val nuevoUsuario = Usuario(
                    id_remoto = null,
                    correo = email,
                    contrasena = pass,
                    nombre = nombre,
                    apellido_paterno = apPaterno,
                    apellido_materno = apMaterno,
                    alias = alias,
                    telefono = telefono,
                    direccion = direccion,
                    avatar = avatar,
                    sincronizado = true
                )

                // El repositorio intentará subirlo.

                userRepository.registerUserInServer(nuevoUsuario)

                // Si llegamos aquí, es que todo salió bien
                _registrationStatus.postValue(RegistrationResult.Success)

            } catch (e: Exception) {
                // Obtenemos el mensaje de error
                val mensaje = e.message?.lowercase() ?: ""

                when {
                    // ERROR DE ALIAS
                    (mensaje.contains("duplicate") && mensaje.contains("alias")) -> {
                        _registrationStatus.postValue(
                            RegistrationResult.ErrorAlias("Error: Alias en uso")
                        )
                    }

                    // ERROR DE CORREO
                    (mensaje.contains("duplicate") && mensaje.contains("correo")) -> {
                        _registrationStatus.postValue(
                            RegistrationResult.ErrorEmail("Error: Correo en uso")
                        )
                    }

                    // ERROR DE INTERNET
                    (mensaje.contains("network_error") || mensaje.contains("connect") || mensaje.contains("failed to connect")) -> {
                        _registrationStatus.postValue(
                            RegistrationResult.ErrorGeneral("No tienes conexión a internet.")
                        )
                    }

                    // CUALQUIER OTRO ERROR
                    else -> {
                        val textoLimpio = mensaje
                            .replace("logic_error:", "")
                            .replace("server_error:", "")
                            .replace("java.lang.exception:", "")
                            .trim()
                            .replaceFirstChar { it.uppercase() }

                        _registrationStatus.postValue(RegistrationResult.ErrorGeneral(textoLimpio))
                    }
                }
            }
        }
    }

    // Logica login
    fun loginUser(email: String, pass: String) {
        _loginStatus.postValue(LoginResult.Loading)

        viewModelScope.launch {
            try {
                // INTENTO ONLINE
                val usuarioLogueado = userRepository.loginAndSync(email, pass)

                if (usuarioLogueado != null) {
                    // Éxito Online
                    try { publicacionRepository.syncPendientes() } catch (e: Exception) {}
                    _loginStatus.postValue(LoginResult.Success(usuarioLogueado))
                } else {
                    // Hay internet pero credenciales mal
                    _loginStatus.postValue(LoginResult.Error("Credenciales incorrectas"))
                }

            } catch (e: Exception) {
                // INTENTO OFFLINE
                android.util.Log.e("LOGIN_DEBUG", "Fallo Online, intentando Offline: ${e.message}")

                // Buscamos en la base de datos local
                val usuarioOffline = userRepository.loginOffline(email, pass)

                if (usuarioOffline != null) {
                    // Éxito Offline (Sin internet, pero te conozco)
                    _loginStatus.postValue(LoginResult.Success(usuarioOffline))
                } else {
                    // Fallo total (Sin internet y no te conozco)
                    val errorMsg = if (e.message?.contains("NETWORK") == true || e is java.io.IOException)
                        "Sin conexión y usuario no encontrado en el dispositivo."
                    else
                        "Error: ${e.message}"

                    _loginStatus.postValue(LoginResult.Error(errorMsg))
                }
            }
        }
    }
}