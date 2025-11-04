package com.example.connectra.data.repository

import com.example.connectra.data.local.UsuarioDao
import com.example.connectra.data.model.Usuario
import java.security.MessageDigest

// Puente entre la bd y el ViewModel
class UsuarioRepository(private val userDao: UsuarioDao) {

    // Metodo para registrar un usuario en la base de datos
    suspend fun registerUserInLocalDB(usuario: Usuario) {
        // Crea una copia del usuario pero con la contrasena hasheada
        val usuarioConPassHasheada = usuario.copy(
            contrasena = hashPassword(usuario.contrasena)
        )
        // Inserta el usuario con la contrasena segura
        userDao.insertUsuario(usuarioConPassHasheada)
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