package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.connectra.data.model.Usuario

@Dao
interface UsuarioDao {
    // Inserta un usuario a la base de datos
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUsuario(usuario: Usuario)

    // Login de un usuario
    @Query("""
        SELECT 
            id_usuario, correo, contrasena, nombre, apellido_paterno, 
            apellido_materno, alias, telefono, direccion, avatar
        FROM usuarios 
        WHERE correo = :email AND contrasena = :hashedPassword 
        LIMIT 1
    """)
    suspend fun findUsuarioByCredentials(email: String, hashedPassword: String): Usuario?

    // Obtener usuario logueado
    @Query("""
        SELECT 
            id_usuario, correo, contrasena, nombre, apellido_paterno, 
            apellido_materno, alias, telefono, direccion, avatar
        FROM usuarios 
        WHERE id_usuario = :id 
        LIMIT 1
    """)
    suspend fun findUsuarioById(id: Int): Usuario?

    // Actualizar usuario
    @Update
    suspend fun updateUsuario(usuario: Usuario)
}