package com.example.connectra.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "imagenes",
    foreignKeys = [
        ForeignKey(
            entity = Publicacion::class,
            parentColumns = ["id_publicacion"],
            childColumns = ["id_publicacion"],
            onDelete = ForeignKey.CASCADE // Si se borra la publicacion, se borran sus imagenes
        )
    ]
)
data class Imagen(
    @PrimaryKey(autoGenerate = true)
    val id_imagen: Int = 0,
    val id_publicacion: Int,
    val imagen: ByteArray,
    val descripcion: String?,
    val estado: String, // "ACTIVO" o "ELIMINADO"
    val fecha_creacion: String,
    val fecha_modificacion: String?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Imagen

        if (id_imagen != other.id_imagen) return false
        if (id_publicacion != other.id_publicacion) return false
        if (!imagen.contentEquals(other.imagen)) return false
        if (descripcion != other.descripcion) return false
        if (estado != other.estado) return false
        if (fecha_creacion != other.fecha_creacion) return false
        if (fecha_modificacion != other.fecha_modificacion) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id_imagen
        result = 31 * result + id_publicacion
        result = 31 * result + imagen.contentHashCode()
        result = 31 * result + (descripcion?.hashCode() ?: 0)
        result = 31 * result + estado.hashCode()
        result = 31 * result + fecha_creacion.hashCode()
        result = 31 * result + (fecha_modificacion?.hashCode() ?: 0)
        return result
    }
}