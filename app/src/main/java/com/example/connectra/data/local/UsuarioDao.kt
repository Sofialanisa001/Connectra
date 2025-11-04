package com.example.connectra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.connectra.data.model.Usuario

@Dao
interface UsuarioDao {
    // Inserta un usuario a la base de datos
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUsuario(usuario: Usuario)
}