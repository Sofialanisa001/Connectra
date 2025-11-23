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
    suspend fun insertUsuario(usufindByIdRemotoario: Usuario): Long


    // Login de un usuario
    @Query("""
        SELECT 
            id_usuario, correo, contrasena, nombre, apellido_paterno, 
            apellido_materno, alias, telefono, direccion, avatar, sincronizado
        FROM usuarios 
        WHERE correo = :email AND contrasena = :hashedPassword 
        LIMIT 1
    """)
    suspend fun findUsuarioByCredentials(email: String, hashedPassword: String): Usuario?

    // Obtener usuario logueado
    @Query("""
        SELECT 
            id_usuario, id_remoto, correo, contrasena, nombre, apellido_paterno, 
            apellido_materno, alias, telefono, direccion, avatar, sincronizado
        FROM usuarios 
        WHERE id_usuario = :id 
        LIMIT 1
    """)
    suspend fun findUsuarioById(id: Int): Usuario?

    @Query("SELECT * FROM usuarios WHERE id_remoto = :idRemoto LIMIT 1")
    suspend fun findByIdRemoto(idRemoto: Int): Usuario?

    @Query("DELETE FROM usuarios WHERE correo = '' OR correo LIKE 'remote_%'")
    suspend fun deleteUsuariosInvalidos()

    // Actualizar usuario
    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun findUsuarioByCorreo(correo: String): Usuario?
    @Query("SELECT * FROM usuarios WHERE alias = :alias LIMIT 1")
    suspend fun findUsuarioByAlias(alias: String): Usuario?
    @Update
    suspend fun updateUsuario(usuario: Usuario)

    @Query("SELECT * FROM usuarios LIMIT 1")
    suspend fun getUsuarioActual(): Usuario?

    @Query("UPDATE usuarios SET sincronizado = 1 WHERE id_usuario = :id")
    suspend fun marcarUsuarioComoSincronizado(id: Int)

    @Query("DELETE FROM usuarios")
    suspend fun clearUsuarios()

}