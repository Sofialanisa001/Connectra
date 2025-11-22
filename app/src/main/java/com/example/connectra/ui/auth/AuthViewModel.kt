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
            try {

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
                    sincronizado = false
                )

                val idLocal = userRepository.registerUserInLocalDB(nuevoUsuario)
                val exitoServer = userRepository.registerUserInServer(nuevoUsuario)
                if (exitoServer) {
                    userRepository.marcarUsuarioComoSincronizado(idLocal)
                }
                _registrationStatus.postValue(RegistrationResult.Success)

            } catch (e: Exception) {
                when {
                    e is SQLiteConstraintException && e.message != null -> {
                        when {
                            e.message!!.contains(".correo") ->
                                _registrationStatus.postValue(RegistrationResult.ErrorEmail("El correo electrónico ya está registrado."))
                            e.message!!.contains(".alias") ->
                                _registrationStatus.postValue(RegistrationResult.ErrorAlias("El alias ya está en uso. Escribe otro."))
                            else ->
                                _registrationStatus.postValue(RegistrationResult.ErrorGeneral("Error al guardar en la base de datos."))
                        }
                    }
                    else -> _registrationStatus.postValue(RegistrationResult.ErrorGeneral(e.message ?: "Error desconocido al registrar"))
                }
            }
        }
    }

    // Logica login
    fun loginUser(email: String, pass: String) {
        _loginStatus.postValue(LoginResult.Loading)

        viewModelScope.launch {
            try {
                // intentar login local SIEMPRE primero
                val usuarioLocal = userRepository.findUserByCredentials(email, pass)

                if (usuarioLocal != null) {
                    _loginStatus.postValue(LoginResult.Success(usuarioLocal))
                    return@launch
                }

                // intentar login remoto
                val usuarioServer = try {
                    userRepository.loginInServer(email, pass)
                } catch (e: Exception) {
                    // NO HAY INTERNET
                    if (usuarioLocal != null) {
                        // Deja entrar offline si ya estaba guardado
                        _loginStatus.postValue(LoginResult.Success(usuarioLocal))
                    } else {
                        _loginStatus.postValue(LoginResult.Error("Sin conexión y sin datos locales"))
                    }
                    return@launch
                }

                // ai login remoto fue exitoso se guardarda localmente
                if (usuarioServer != null) {
                    publicacionRepository.syncPendientes()

                    userRepository.replaceLoggedUser(usuarioServer)

                    val usuarioFinal = userRepository.findUserByCorreo(email)

                    _loginStatus.postValue(LoginResult.Success(usuarioFinal!!))
                } else {
                    _loginStatus.postValue(LoginResult.Error("Correo o contraseña incorrectos"))
                }

            } catch (e: Exception) {
                _loginStatus.postValue(LoginResult.Error(e.message ?: "Error desconocido"))
            }
        }
    }
}