package com.example.connectra.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.databinding.ItemPostImageBinding
import com.example.connectra.ui.model.Post

class PostAdapter(
    private val posts: List<Post>,
    private val onPostClick: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(val binding: ItemPostImageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.binding.FotoUsuario.setImageResource(post.imagenPerfil)
        holder.binding.Usuario.text = post.usuario
        holder.binding.Fecha.text = post.fecha
        holder.binding.Titulo.text = post.titulo

        if (post.imagenPost != 0) {
            holder.binding.PostImagen.visibility = View.VISIBLE
            holder.binding.PostImagen.setImageResource(post.imagenPost)
        } else {
            holder.binding.PostImagen.visibility = View.GONE
        }

        holder.binding.numeroLike.text = post.likes
        holder.binding.numeroDislike.text = post.dislikes
        holder.binding.numeroComentarios.text = post.comentarios

        // Click listener para abrir DetallePostFragment
        holder.binding.root.setOnClickListener {
            onPostClick(post)
        }
    }



    override fun getItemCount() = posts.size
}
