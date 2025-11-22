package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "usuarios",
    // Evita duplicados los indices
    indices = [
        Index(value = ["correo"], unique = true),
        Index(value = ["alias"], unique = true)
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id_usuario: Int = 0,
    val id_remoto: Int?, // para poder diferenciar

    val correo: String,
    val contrasena: String,

    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String,

    val alias: String,

    val telefono: String? = null,
    val direccion: String? = null,

    val avatar: ByteArray,
    val sincronizado: Boolean = false
) {
    // Ayuda a buscar rapido un usuario
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Usuario) return false

        return id_usuario == other.id_usuario &&
                correo == other.correo &&
                alias == other.alias
    }

    // Genera un codigo unico para cada usuario
    override fun hashCode(): Int {
        var result = id_usuario
        result = 31 * result + correo.hashCode()
        result = 31 * result + alias.hashCode()
        return result
    }
}
