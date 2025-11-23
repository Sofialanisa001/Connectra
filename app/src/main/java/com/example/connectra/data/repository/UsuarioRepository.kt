package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.remoto.RetrofitClient
import com.example.connectra.data.remoto.UsuarioAuthDto
import com.example.connectra.data.remoto.UsuarioDto
import com.example.connectra.data.remoto.authDto
import java.security.MessageDigest
import com.example.connectra.data.remoto.ActualizarUsuarioDto

class UsuarioRepository(private val userDao: UsuarioDao) {

    // Registrar un usuario en la base de datos
    suspend fun registerUserInLocalDB(usuario: Usuario): Int {
        return userDao.insertUsuario(usuario).toInt() // NO HASEHADMOS LOCAL
    }

    suspend fun registerUserInServer(usuario: Usuario): Boolean {
        // Prepara los datos
        val usuarioConPassHasheada = hashPassword(usuario.contrasena)

        try {
            Log.d("API_TEST", "Intentando registrar usuario en servidor: ${usuario.correo}")

            val avatarBase64 = android.util.Base64.encodeToString(usuario.avatar, android.util.Base64.DEFAULT)

            val usuarioDto = UsuarioDto(
                correo = usuario.correo,
                contrasena = usuarioConPassHasheada,
                nombre = usuario.nombre,
                apellido_paterno = usuario.apellido_paterno,
                apellido_materno = usuario.apellido_materno,
                alias = usuario.alias,
                telefono = usuario.telefono,
                direccion = usuario.direccion,
                avatar_base64 = avatarBase64
            )

            // Llama al Servidor
            val response = RetrofitClient.api.registrarUsuario(usuarioDto)

            if (!response.isSuccessful) {
                // Hay internet, pero error 500/404
                val errorReal = response.errorBody()?.string() ?: "Error desconocido"
                throw Exception("SERVER_ERROR: $errorReal")
            }

            val body = response.body()
            if (body?.exito == true) {
                // HAY INTERNET Y EL SERVIDOR ACEPTÓ
                Log.d("API_TEST", "Registro exitoso en servidor.")
                val idRemotoRecibido = body.id_usuario

                val usuarioParaGuardar = usuario.copy(
                    contrasena = usuarioConPassHasheada,
                    sincronizado = true,
                    id_remoto = idRemotoRecibido ?: 0
                )
                userDao.insertUsuario(usuarioParaGuardar)
                return true

            } else {
                // Conexión exitosa, pero lógica fallida
                throw Exception("El servidor rechazó el registro: ${body?.mensaje}")
            }

        } catch (e: java.io.IOException) {
            // ESTO SÍ ES FALTA DE INTERNET
            throw Exception("NETWORK_ERROR: No tienes conexión a internet o el servidor no responde.")

        } catch (e: Exception) {
            // Este catch atrapa las excepciones que lanzamos nosotros arriba
            throw e
        }
    }

    suspend fun saveOrUpdateUserFromServer(usuarioServer: Usuario) {

        // Buscar por correo
        val existente = userDao.findUsuarioByAlias(usuarioServer.alias)

        if (existente != null) {
            val actualizado = usuarioServer.copy(
                id_usuario = existente.id_usuario,    // conservar ID LOCAL
                id_remoto = usuarioServer.id_remoto,  // guardar el remoto
                sincronizado = true
            )

            userDao.updateUsuario(actualizado)

        } else {
            // No existe → insertarlo como nuevo
            val nuevo = usuarioServer.copy(
                id_usuario = 0,                       // autogenerado por Room
                id_remoto = usuarioServer.id_remoto,  // id remoto
                sincronizado = true
            )

            userDao.insertUsuario(nuevo)
        }
    }

    suspend fun marcarUsuarioComoSincronizado(id: Int) {
        userDao.marcarUsuarioComoSincronizado(id)
    }


    // Busca un usuario con email y contrasena
    suspend fun findUserByCredentials(email: String, passwordPlana: String): Usuario? {

        // Convertir la contraseña a hash EXACTAMENTE igual que cuando se guardó
        val hashed = hashPassword(passwordPlana)

        return userDao.findUsuarioByCredentials(email, hashed)
    }


//    suspend fun loginInServer(email: String, passwordPlana: String): Usuario? {
//        val hashed = hashPassword(passwordPlana) // Hasheamos una sola vez
//
//        try {
//            // INTENTO CONECTAR AL SERVIDOR
//            val dto = authDto(correo = email, contrasena = hashed)
//            val response = RetrofitClient.api.loginUsuario(dto)
//
//            if (response.isSuccessful && response.body()?.exito == true) {
//                // HAY INTERNET Y CREDENCIALES CORRECTAS
//                val u = response.body()!!.usuario!!
//
//                val avatarBytes = if (!u.avatar_base64.isNullOrEmpty())
//                    android.util.Base64.decode(u.avatar_base64, android.util.Base64.DEFAULT)
//                else ByteArray(0)
//
//                val usuarioRemoto = Usuario(
//                    id_usuario = 0, // Se generará ID local nuevo o se buscará el existente
//                    id_remoto = u.id_usuario,
//                    correo = email,
//                    contrasena = hashed,
//                    nombre = u.nombre,
//                    apellido_paterno = u.apellido_paterno,
//                    apellido_materno = u.apellido_materno,
//                    alias = u.alias,
//                    telefono = u.telefono,
//                    direccion = u.direccion,
//                    avatar = avatarBytes,
//                    sincronizado = true
//                )
//
//                // Guardar o Actualizar en Local para que funcione offline después
//                saveOrUpdateUserFromServer(usuarioRemoto)
//
//                // Devolvemos el usuario
//                return userDao.findUsuarioByCorreo(email)
//            } else {
//                // HAY INTERNET PERO CONTRASEÑA INCORRECTA
//                Log.e("LOGIN", "Servidor rechazó el login (Credenciales mal o error 400/500)")
//                return null
//            }
//
//        } catch (e: Exception) {
//            // NO HAY INTERNET O SERVIDOR APAGADO
//            Log.e("LOGIN", "Modo Offline activado: ${e.message}")
//
//            // BUSCAR LOCALMENTE
//            return userDao.findUsuarioByCredentials(email, hashed)
//        }
//    }


    suspend fun findUserByCorreo(correo: String): Usuario? {
        return userDao.findUsuarioByCorreo(correo)
    }

    suspend fun updateUserStrict(usuario: Usuario, nuevaPassPlana: String?): Boolean {

        val passParaEnviar = if (!nuevaPassPlana.isNullOrEmpty()) hashPassword(nuevaPassPlana) else ""

        val avatarBase64 = android.util.Base64.encodeToString(usuario.avatar, android.util.Base64.NO_WRAP)

        val dto = ActualizarUsuarioDto(
            id_usuario = usuario.id_remoto ?: 0,
            correo = usuario.correo,
            contrasena = passParaEnviar,
            nombre = usuario.nombre,
            apellido_paterno = usuario.apellido_paterno,
            apellido_materno = usuario.apellido_materno,
            alias = usuario.alias,
            telefono = usuario.telefono,
            direccion = usuario.direccion,
            avatar_base64 = avatarBase64
        )

        try {
            // INTENTO DE CONEXIÓN
            val response = RetrofitClient.api.actualizarUsuario(dto)

            if (!response.isSuccessful) {
                throw Exception("SERVER_ERROR: ${response.code()}")
            }

            val body = response.body()
            if (body?.exito == true) {
                val usuarioParaLocal = if (passParaEnviar.isNotEmpty()) {
                    usuario.copy(contrasena = passParaEnviar, sincronizado = true)
                } else {
                    usuario.copy(sincronizado = true)
                }

                userDao.updateUsuario(usuarioParaLocal)
                return true
            } else {
                throw Exception("LOGIC_ERROR: ${body?.mensaje}")
            }

        } catch (e: java.io.IOException) {
            Log.e("ERROR_REAL", "Causa del fallo: ${e.message}")
            e.printStackTrace()

            throw Exception("NETWORK_ERROR: Necesitas internet para actualizar tu perfil.")
        } catch (e: Exception) {
            throw e
        }
    }


    fun mapUsuarioAuthDtoToUsuario(
        dto: UsuarioAuthDto,
        correo: String,
        contrasenaHash: String
    ): Usuario {

        val avatarBytes = if (!dto.avatar_base64.isNullOrEmpty()) {
            android.util.Base64.decode(dto.avatar_base64, android.util.Base64.DEFAULT)
        } else {
            ByteArray(0)
        }

        return Usuario(
            id_usuario = 0,            // LOCAL Room lo autogenera
            id_remoto = dto.id_usuario, // REMOTO viene del server

            correo = correo,
            contrasena = contrasenaHash,

            nombre = dto.nombre,
            apellido_paterno = dto.apellido_paterno,
            apellido_materno = dto.apellido_materno,

            alias = dto.alias,
            telefono = dto.telefono,
            direccion = dto.direccion,

            avatar = avatarBytes,
            sincronizado = true
        )
    }


    suspend fun getUsuarioActual(): Usuario? {
        return userDao.getUsuarioActual()
    }

    suspend fun eliminarUsuariosLocales() {
        userDao.clearUsuarios()
    }


    suspend fun insertarUsuarioDesdeServidor(serverUser: Usuario): Usuario {
        val nuevo = serverUser.copy(id_usuario = 0)
        val idLocal = userDao.insertUsuario(nuevo).toInt()
        return nuevo.copy(id_usuario = idLocal)
    }

    suspend fun loginAndSync(email: String, passwordPlana: String): Usuario? {
        val hashed = hashPassword(passwordPlana)

        Log.d("LOGIN_TRACE", "1. Iniciando LoginAndSync para: $email")

        try {
            val dto = authDto(correo = email, contrasena = hashed)
            val response = RetrofitClient.api.loginUsuario(dto)

            Log.d("LOGIN_TRACE", "2. Respuesta del servidor recibida. Código: ${response.code()}")

            if (response.isSuccessful && response.body()?.exito == true) {
                Log.d("LOGIN_TRACE", "3. Servidor dijo ÉXITO (Credenciales correctas)")

                val uDto = response.body()!!.usuario!!
                val usuarioRemoto = mapUsuarioAuthDtoToUsuario(uDto, email, hashed)

                // Verificar si ya existe localmente
                val usuarioLocal = userDao.findUsuarioByCorreo(email)

                val usuarioFinal: Usuario

                if (usuarioLocal != null) {
                    Log.d("LOGIN_TRACE", "4A. Usuario YA existía localmente. Actualizando...")
                    val usuarioActualizado = usuarioRemoto.copy(
                        id_usuario = usuarioLocal.id_usuario
                    )
                    userDao.updateUsuario(usuarioActualizado)
                    usuarioFinal = usuarioActualizado
                } else {
                    Log.d("LOGIN_TRACE", "4B. Usuario NO existía localmente. Insertando nuevo...")
                    // Limpiar BD para asegurar sesión única
                    userDao.clearUsuarios()

                    val newId = userDao.insertUsuario(usuarioRemoto)
                    Log.d("LOGIN_TRACE", "5. Insertado con ID local: $newId")

                    usuarioFinal = usuarioRemoto.copy(id_usuario = newId.toInt())
                }

                return usuarioFinal

            } else {
                Log.e("LOGIN_TRACE", "3. ERROR: El servidor rechazó el login. Mensaje: ${response.body()?.mensaje}")
                return null
            }

        } catch (e: Exception) {
            Log.e("LOGIN_TRACE", "CRASH: Excepción en loginAndSync: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    suspend fun loginOffline(email: String, passwordPlana: String): Usuario? {
        val hashed = hashPassword(passwordPlana)
        return userDao.findUsuarioByCredentials(email, hashed)
    }

    // Busca el usuario logueado
    suspend fun findUserById(id: Int): Usuario? {
        return userDao.findUsuarioById(id)
    }

    // Actualizar usuariol
    suspend fun updateUserInLocalDB(usuarioActualizado: Usuario, nuevaContrasenaPlana: String?) {

        val usuarioParaGuardar = if (!nuevaContrasenaPlana.isNullOrBlank()) {
            usuarioActualizado.copy(
                contrasena = hashPassword(nuevaContrasenaPlana)
            )
        } else {
            usuarioActualizado
        }

        userDao.updateUsuario(usuarioParaGuardar)
    }

    suspend fun debugUsuarioActual(id: Int) {
        val u = userDao.findUsuarioById(id)
        Log.e("DEBUG_USUARIO", "LOCAL=${u?.id_usuario}, REMOTO=${u?.id_remoto}, correo=${u?.correo}")
    }

    suspend fun replaceLoggedUser(usuario: Usuario) {
        // Limpia tabla
        userDao.clearUsuarios()

        // Inserta nuevo usuario sin contraseña HASH
        userDao.insertUsuario(usuario)
    }


    // Metodo para verificar si un usuario existe en la base de datos
    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        // Convierte el array de bytes a un string hexadecimal
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}