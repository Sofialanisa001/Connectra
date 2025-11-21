package com.example.connectra.data.remoto

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class RespuestaServidor( // es lo que esperamos recibir del servidor
    val exito: Boolean,
    val mensaje: String,
    val id_publicacion: Int?
)

// definir los datos que vamos a mandar
data class PublicacionDto(
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String,
    val estado: Int
)

interface ConnectraApi {
    // ruta para la api
    @POST("Connectra/crear_publicacion.php")
    suspend fun crearPublicacion(@Body publicacion: PublicacionDto): Response<RespuestaServidor>
}