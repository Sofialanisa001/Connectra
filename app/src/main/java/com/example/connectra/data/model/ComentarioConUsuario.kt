package com.example.connectra.data.model

import androidx.room.Embedded
import androidx.room.Ignore
import androidx.room.Relation

data class ComentarioConUsuario(

    @Embedded
    val comentario: Comentario,

    @Relation(
        parentColumn = "id_usuario",
        entityColumn = "id_usuario"
    )
    val usuario: Usuario
) {
    @Ignore
    var respuestas: MutableList<ComentarioConUsuario> = mutableListOf()

    @Ignore
    var likeCount: Int = 0
    @Ignore
    var dislikeCount: Int = 0
    @Ignore
    var userVote: Voto? = null

    @Ignore
    var hasChildren: Boolean = false
    @Ignore
    var areRepliesVisible: Boolean = false
}