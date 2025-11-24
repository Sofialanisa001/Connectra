package com.example.connectra.data.remoto

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query


// definir los datos que vamos a mandar
// USUARIOS
data class UsuarioDto( // PARA REGISTRAR
    val correo: String,
    val contrasena: String,
    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val alias: String,
    val telefono: String?,
    val direccion: String?,
    val avatar_base64: String // En base64
)

// LOGIN
data class authDto( // AUTH
    val correo: String,
    val contrasena: String
)
data class UsuarioAuthDto( // GUARDAR EL USUARIO LOGEADO
    val id_usuario: Int,
    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val alias: String,
    val telefono: String?,
    val direccion: String?,
    val avatar_base64: String
)

data class RespuestaAuth( // RESPUESTA LOGIN
    val exito: Boolean,
    val mensaje: String,
    val usuario: UsuarioAuthDto?
)

data class RespuestaRegistro( // RESPUESTA REGISTRO
    val exito: Boolean,
    val mensaje: String,
    val id_usuario: Int? = null
)

// ACTUALIZAR
data class ActualizarUsuarioDto(
    val id_usuario: Int,
    val correo: String,
    val contrasena: String,
    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val alias: String,
    val telefono: String?,
    val direccion: String?,
    val avatar_base64: String
)

// PUBLICACIONES
data class CrearPublicacionDto( // CREAR PUBLICACION
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val fecha_creacion: String
)

data class CrearImagenDto( // CREAR SIS IMAGENES
    val id_publicacion: Int,
    val imagen_base64: String,
    val descripcion: String?,
    val estado: Int,
    val fecha_creacion: String
)

data class RespuestaSP( // RESPUESTA PARA LOS SP DE IMG Y PUB
    val exito: Boolean,
    val mensaje: String,
    val id_publicacion: Int? = null,
    val id_imagen: Int? = null
)

data class ImagenRemotaDto( // PARA EL FEED
    val descripcion: String?,
    val imagen_base64: String
)

data class PublicacionRemotaDto( // PARA EL FEED
    val id_publicacion: Int,
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String?,
    val fecha: String,
    val alias: String,
    val avatar_usuario: String?,
    val likes: Int,
    val dislikes: Int,
    val user_vote: String?,
    val imagenes: List<ImagenRemotaDto>
)

data class RespuestaFeed( // RESPUESTA PARA EL FEED
    val exito: Boolean,
    val mensaje: String,
    val datos: List<PublicacionRemotaDto>
)

// BOTO Y ACTUALIZAR
data class RespuestaGenerica(
    val exito: Boolean,
    val mensaje: String
)

// VOTOS
data class VotoDto(
    val id_usuario: Int,
    val id_publicacion: Int?,
    val id_comentario: Int?,
    val target: String, // PUBLICACION COMENTARIO
    val tipo: String,   // LIKE DISLIKE
    val estado: String
)

data class VotoUsuarioRemoto( // PARA EL FEED
    val id_publicacion: Int?,
    val id_comentario: Int?,
    val tipo: String,
    val estado: String,
    val target: String
)

data class RespuestaVotosUsuario( // RESPUESTA PARA EL FEED
    val exito: Boolean,
    val mensaje: String,
    val votos: List<VotoUsuarioRemoto>
)

data class FavoritoDto( // FAVORITOS
    val id_usuario: Int,
    val id_publicacion: Int,
    val estado: String
)

data class RespuestaSyncFav( // RESPUESTA PARA EL FEED
    val exito: Boolean,
    val mensaje: String?
)

interface ConnectraApi {
    // ruta para la api
    @POST("Connectra/registrar_usuario.php")
    suspend fun registrarUsuario(
        @Body usuario: UsuarioDto
    ): Response<RespuestaRegistro>

    @POST("Connectra/login.php")
    suspend fun loginUsuario(
        @Body auth: authDto
    ): Response<RespuestaAuth>

    @POST("Connectra/crear_publicacion.php")
    suspend fun crearPublicacion(
        @Body dto: CrearPublicacionDto
    ): Response<RespuestaSP>

    @POST("Connectra/crear_imagen.php")
    suspend fun crearImagen(
        @Body dto: CrearImagenDto
    ): Response<RespuestaSP>

    @POST("Connectra/actualizar_usuario.php")
    suspend fun actualizarUsuario(@Body dto: ActualizarUsuarioDto): Response<RespuestaGenerica>

    @GET("Connectra/obtener_feed.php")
    suspend fun obtenerFeed(
        @Query("loggedId") loggedId: Int
    ): Response<RespuestaFeed>

    @POST("Connectra/voto.php")
    suspend fun enviarVoto(@Body dto: VotoDto): Response<RespuestaGenerica>

    @GET("Connectra/voto_user.php")
    suspend fun obtenerVotosUsuario(
        @Query("id_usuario") userId: Int
    ): Response<RespuestaVotosUsuario>
  
    @POST("Connectra/sincronizar_favoritos.php")
    suspend fun sincronizarFavoritos(@Body favoritos: List<FavoritoDto>): Response<RespuestaSyncFav>

}