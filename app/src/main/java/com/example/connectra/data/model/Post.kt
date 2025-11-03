package com.example.connectra.data.model

data class Post(
    val imagenPerfil: Int,
    val usuario: String,
    val fecha: String,
    val titulo: String,
    val imagenPost: Int, // 0 si no hay imagen
    val likes: String,
    val dislikes: String,
    val comentarios: String
)