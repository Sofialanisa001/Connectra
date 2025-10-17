package com.example.connectra.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R

class FotoCreatePostAdapter(
    private val fotos: List<Pair<Int, String?>> // ahora acepta String? (nullable)
) : RecyclerView.Adapter<FotoCreatePostAdapter.FotoViewHolder>() {

    class FotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageFoto: ImageView = itemView.findViewById(R.id.image_foto)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
        val inputDescripcionFoto: EditText = itemView.findViewById(R.id.inputDescripcionFoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_foto_create_post, parent, false)
        return FotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: FotoViewHolder, position: Int) {
        val (fotoRes, descripcion) = fotos[position]
        holder.imageFoto.setImageResource(fotoRes)

        // Asignar la descripción si no es null
        holder.inputDescripcionFoto.setText(descripcion ?: "")

        // Acción al eliminar (puedes implementar lógica aquí)
        holder.btnEliminar.setOnClickListener {
            // Por ahora no hace nada
        }
    }

    override fun getItemCount(): Int = fotos.size
}
