package com.example.connectra.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.data.model.Imagen
import com.bumptech.glide.Glide

class ImagenAdapter(private val imagenes: List<Imagen>) :
    RecyclerView.Adapter<ImagenAdapter.ImagenViewHolder>() {

    inner class ImagenViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.item_image_view)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagenViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_imagen_carrusel, parent, false)
        return ImagenViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImagenViewHolder, position: Int) {
        val imagen = imagenes[position]

        Glide.with(holder.imageView.context)
            .load(imagen.imagen) // Carga el ByteArray
            .into(holder.imageView)
    }

    override fun getItemCount() = imagenes.size
}