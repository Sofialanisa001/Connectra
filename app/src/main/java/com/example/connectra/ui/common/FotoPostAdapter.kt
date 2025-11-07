package com.example.connectra.ui.common

import android.graphics.Bitmap
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R

data class FotoItem(
    val id_imagen: Int = 0,
    val bitmap: Bitmap,
    var descripcion: String? = null,
    val fecha_creacion: String = ""
)

class FotoPostAdapter(
    private val fotos: MutableList<FotoItem>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<FotoPostAdapter.FotoViewHolder>() {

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
        val fotoItem = fotos[position]

        // Muestra el Bitmap
        holder.imageFoto.setImageBitmap(fotoItem.bitmap)
        // Muestra la descripcion
        holder.inputDescripcionFoto.setText(fotoItem.descripcion)

        // Limpia listeners antiguos para evitar bugs
        holder.inputDescripcionFoto.removeTextChangedListener(holder.itemView.tag as? TextWatcher)

        // Listener para guardar la descripcion
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                fotos[holder.adapterPosition].descripcion = s.toString().ifEmpty { null }
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        holder.inputDescripcionFoto.addTextChangedListener(textWatcher)
        holder.itemView.tag = textWatcher

        // Btn Eliminar
        holder.btnEliminar.setOnClickListener {
            onDeleteClick(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = fotos.size
}