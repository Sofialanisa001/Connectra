package com.example.connectra.data.repository

import android.util.Log
import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.remoto.RetrofitClient
import com.example.connectra.data.remoto.UsuarioAuthDto
import com.example.connectra.data.remoto.UsuarioDto
import com.example.connectra.data.remoto.authDto
import java.security.MessageDigest

class UsuarioRepository(private val userDao: UsuarioDao) {

    // Registrar un usuario en la base de datos
    suspend fun registerUserInLocalDB(usuario: Usuario): Int {
        return userDao.insertUsuario(usuario).toInt() // NO HASEHADMOS LOCAL
    }

    suspend fun registerUserInServer(usuario: Usuario): Boolean {
        return try {
            Log.d("API_TEST", "Intentando registrar usuario en servidor: ${usuario.correo}")

            // ByteArray a Base64
            val avatarBase64 = android.util.Base64.encodeToString(usuario.avatar, android.util.Base64.DEFAULT)
            val usuarioConPassHasheada = hashPassword(usuario.contrasena)

            // Crear DTO para enviar al servidor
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

            // Llamada Retrofit
            val response = RetrofitClient.api.registrarUsuario(usuarioDto)

            if (!response.isSuccessful) {
                // Si el servidor devuelve error
                val errorReal = response.errorBody()?.string()
                Log.e("API_TEST", "ERROR FATAL DEL SERVIDOR (Código ${response.code()}): $errorReal")
                return false
            }

            val body = response.body()
            if (body?.exito == true) {
                Log.d("API_TEST", "Registro exitoso en servidor")
                return true
            } else {
                // Si conectó, pero el PHP dijo "exito": false
                Log.e("API_TEST", "El servidor rechazó el registro. Razón: ${body?.toString()}")
                return false
            }

        } catch (e: Exception) {
            // Si no hay internet o la IP está mal
            Log.e("API_TEST", "EXCEPCIÓN AL CONECTAR: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    suspend fun saveOrUpdateUserFromServer(usuarioServer: Usuario) {

        // Buscar por correo
        val existente = userDao.findUsuarioByCorreo(usuarioServer.correo)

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


    suspend fun loginInServer(email: String, passwordPlana: String): Usuario? {
        return try {
            // Hashear contraseña
            val hashed = hashPassword(passwordPlana)

            // crear el DTO
            val dto = authDto(
                correo = email,
                contrasena = hashed
            )

            // llamar el servidor
            val response = RetrofitClient.api.loginUsuario(dto)

            if (!response.isSuccessful) return null

            val body = response.body() ?: return null
            if (!body.exito || body.usuario == null) return null

            val u = body.usuario

            // base64 a ByteArray
            val avatarBytes =
                if (!u.avatar_base64.isNullOrEmpty())
                    android.util.Base64.decode(u.avatar_base64, android.util.Base64.DEFAULT)
                else
                    ByteArray(0)

            Log.d("LOGIN_REMOTE", "Usuario REMOTO recibido: ${u.id_usuario}")

            // Mapear DTO a Usuario que es el modelo
            return Usuario(
                id_usuario = 0,               // 0 pq room lo autogenera
                id_remoto = u.id_usuario,     // id del server
                correo = email,
                contrasena = hashed,
                nombre = u.nombre,
                apellido_paterno = u.apellido_paterno,
                apellido_materno = u.apellido_materno,
                alias = u.alias,
                telefono = u.telefono,
                direccion = u.direccion,
                avatar = avatarBytes,
                sincronizado = true
            )

        } catch (e: Exception) {
            null
        }
    }


    suspend fun findUserByCorreo(correo: String): Usuario? {
        return userDao.findUsuarioByCorreo(correo)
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