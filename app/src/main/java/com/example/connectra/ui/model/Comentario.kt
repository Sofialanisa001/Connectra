package com.example.connectra.ui.model

data class Comentario(
    val id: String,
    val usuario: String,
    val fecha: String,
    val hora: String,
    val texto: String,
    var likes: Int = 0,
    var dislikes: Int = 0,
    val respuestas: MutableList<Comentario> = mutableListOf()
)
