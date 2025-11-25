package com.example.connectra.data.remoto

import com.example.connectra.data.model.Comentario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query


// definir los datos que vamos a mandar
data class PublicacionDto(
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String,
    val estado: Int
)

data class UsuarioDto(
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

data class authDto(
    val correo: String,
    val contrasena: String
)
data class UsuarioAuthDto(
    val id_usuario: Int,
    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val alias: String,
    val telefono: String?,
    val direccion: String?,
    val avatar_base64: String
)

data class RespuestaAuth(
    val exito: Boolean,
    val mensaje: String,
    val usuario: UsuarioAuthDto?
)


data class RespuestaPublicacionCreada(
    val exito: Boolean,
    val mensaje: String,
    val id_publicacion: Int? = null
)

data class RespuestaRegistro(
    val exito: Boolean,
    val mensaje: String,
    val id_usuario: Int? = null
)

data class CrearPublicacionDto(
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val fecha_creacion: String
)

data class CrearImagenDto(
    val id_publicacion: Int,
    val imagen_base64: String,
    val descripcion: String?,
    val estado: Int,
    val fecha_creacion: String
)

data class RespuestaSP(
    val exito: Boolean,
    val mensaje: String,
    val id_publicacion: Int? = null,
    val id_imagen: Int? = null
)


data class ImagenRemotaDto(
    val descripcion: String?,
    val imagen_base64: String
)

data class PublicacionRemotaDto(
    val id_publicacion: Int,
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String?,
    val fecha: String,
    val alias: String,
    val avatar_usuario: String?,
    val likes: Int,
    val dislikes: Int,
    val comentarios: Int,
    val user_vote: String?,
    val imagenes: List<ImagenRemotaDto>
)

data class RespuestaFeed(
    val exito: Boolean,
    val mensaje: String,
    val datos: List<PublicacionRemotaDto>
)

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

data class RespuestaGenerica(
    val exito: Boolean,
    val mensaje: String
)

data class VotoDto(
    val id_usuario: Int,
    val id_publicacion: Int?,
    val id_comentario: Int?,
    val target: String, // "PUBLICACION" o "COMENTARIO"
    val tipo: String,   // "LIKE" o "DISLIKE"
    val estado: String
)

data class VotoUsuarioRemoto(
    val id_publicacion: Int?,
    val id_usuario: Int,
    val id_comentario: Int?,
    val tipo: String,
    val estado: String,
    val target: String
)

data class RespuestaVotosUsuario(
    val exito: Boolean,
    val mensaje: String,
    val votos: List<VotoUsuarioRemoto>
)

data class FavoritoDto(
    val id_usuario: Int,
    val id_publicacion: Int,
    val estado: String
)

data class RespuestaSyncFav(
    val exito: Boolean,
    val mensaje: String?
)

data class RespuestaObtenerComentarios(
    val exito: Boolean,
    val mensaje: String?,
    val datos: List<ComentarioRemotoDto>
)

data class RespuestaObtenerFavoritos(
    val exito: Boolean,
    val mensaje: String?,
    val datos: List<IdPublicacionDto>
)

data class IdPublicacionDto(
    val id_publicacion: Int
)

data class ComentarioRemotoDto(
    val id_publicacion: Int,
    val id_usuario: Int,
    val id_comentario: Int,
    val id_padre: Int?,
    val comentario: String,
    val fecha_creacion: String,
    val alias: String,
    val avatar_usuario: String?,
    val likes: Int,
    val dislikes: Int
)

data class ComentarioRemotoDtoCrear(
    val id_publicacion: Int,
    val id_usuario: Int,
    val id_padre: Int?,
    val comentario: String,
    val fecha_creacion: String
)

data class RespuestaGenericaComentario(
    val exito: Boolean,
    val mensaje: String,
    val id_comentario: Int? = null,
)

data class ActualizarPublicacionDto(
    val id_publicacion: Int,
    val id_usuario: Int,
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val fecha_modificacion: String
)

interface ConnectraApi {
    // ruta para la api
    /*@POST("Connectra/crear_publicacion.php")
    suspend fun crearPublicacion(@Body publicacion: PublicacionDto): Response<RespuestaPublicacionCreada>
*/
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

    @POST("Connectra/voto.php")
    suspend fun guardarVoto(
        @Body dto: VotoDto
    ): Response<RespuestaGenerica>

    @POST("Connectra/voto.php")
    suspend fun enviarVoto(@Body dto: VotoDto): Response<RespuestaGenerica>

    @GET("Connectra/obtener_feed.php")
    suspend fun obtenerFeed(
        @Query("loggedId") loggedId: Int
    ): Response<RespuestaFeed>

    @GET("Connectra/voto_user.php")
    suspend fun obtenerVotosUsuario(
        @Query("id_usuario") userId: Int
    ): Response<RespuestaVotosUsuario>
  
    @POST("Connectra/sincronizar_favoritos.php")
    suspend fun sincronizarFavoritos(@Body favoritos: List<FavoritoDto>): Response<RespuestaSyncFav>

    // TRAER COMENTARIOS Y CREARLOS
    @POST("Connectra/crear_comentario.php")
    suspend fun crearComentarioServer(
        @Body comentario: ComentarioRemotoDtoCrear
    ): Response<RespuestaGenericaComentario>

    @GET("Connectra/obtener_comentarios.php")
    suspend fun obtenerComentariosServer(
        @Query("publicacion_id") publicacionId: Int
    ): Response<RespuestaObtenerComentarios>


    @GET("Connectra/obtener_favoritos_usuario.php")
    suspend fun obtenerFavoritosUsuario(
        @Query("id_usuario") idUsuario: Int
    ): Response<RespuestaObtenerFavoritos>

    @POST("Connectra/actualizar_publicacion.php")
    suspend fun actualizarPublicacion(@Body dto: ActualizarPublicacionDto): Response<RespuestaGenerica>

    @POST("Connectra/eliminar_imagenes.php")
    suspend fun eliminarImagenesPublicacion(@Body dto: IdPublicacionDto): Response<RespuestaGenerica>

    @POST("Connectra/baja_publicacion.php")
    suspend fun darBajaPublicacion(@Body dto: IdPublicacionDto): Response<RespuestaGenerica>
}