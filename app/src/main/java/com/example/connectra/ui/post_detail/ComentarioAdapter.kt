package com.example.connectra.ui.post_detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.data.model.Comentario

class ComentarioAdapter(
    private val comentarios: MutableList<Comentario>,
    private val onResponderClick: (Comentario) -> Unit,
    private val nivel: Int = 0 // nivel de profundidad (0 = raíz)
) : RecyclerView.Adapter<ComentarioAdapter.ComentarioViewHolder>() {

    // Contiene las referencias a los elementos visuales de un comentario
    inner class ComentarioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val usuario: TextView = itemView.findViewById(R.id.UsuarioComentario)
        val fecha: TextView = itemView.findViewById(R.id.FechaComentario)
        val hora: TextView = itemView.findViewById(R.id.HoraComentario)
        val texto: TextView = itemView.findViewById(R.id.textoComentario)
        val btnResponder: TextView = itemView.findViewById(R.id.BtnResponder)
        val layoutVerRespuestas: LinearLayout = itemView.findViewById(R.id.layoutVerRespuestas)
        val btnVerRespuestas: TextView = itemView.findViewById(R.id.btnVerRespuestas)
        val iconoVerRespuestas: ImageView = itemView.findViewById(R.id.iconoVerRespuestas)
        val contenedorRespuestas: LinearLayout = itemView.findViewById(R.id.contenedorRespuestas)
        val layoutResponder: LinearLayout = itemView.findViewById(R.id.layoutResponder)
        val inputRespuesta: EditText = itemView.findViewById(R.id.inputRespuesta)
        val btnCancelarRespuesta: TextView = itemView.findViewById(R.id.btnCancelarRespuesta)
        val btnEnviarRespuesta: TextView = itemView.findViewById(R.id.btnEnviarRespuesta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComentarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comentario, parent, false)

        // Se aplica sangría visual según el nivel del comentario
        val params = view.layoutParams as ViewGroup.MarginLayoutParams
        params.marginStart = nivel * 40
        view.layoutParams = params

        return ComentarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComentarioViewHolder, position: Int) {
        val comentario = comentarios[position]

        holder.usuario.text = comentario.usuario
        holder.fecha.text = comentario.fecha
        holder.hora.text = comentario.hora
        holder.texto.text = comentario.texto

        if (comentario.respuestas.isNotEmpty()) {
            holder.layoutVerRespuestas.visibility = View.VISIBLE
        } else {
            holder.layoutVerRespuestas.visibility = View.GONE
        }

        // Expanden / colapsan respuestas
        holder.layoutVerRespuestas.setOnClickListener {
            val visible = holder.contenedorRespuestas.visibility == View.VISIBLE
            if (visible) {
                holder.contenedorRespuestas.visibility = View.GONE
                holder.iconoVerRespuestas.rotation = 0f
                holder.btnVerRespuestas.text = "Ver respuestas"
            } else {
                holder.contenedorRespuestas.visibility = View.VISIBLE
                holder.iconoVerRespuestas.rotation = 90f
                holder.btnVerRespuestas.text = "Ocultar respuestas"
                mostrarRespuestas(holder.contenedorRespuestas, comentario.respuestas)
            }
        }

        // Muestra input al presionar "Responder"
        holder.btnResponder.setOnClickListener {
            holder.layoutResponder.visibility = View.VISIBLE
            onResponderClick(comentario)
        }

        // Cancelar respuesta
        holder.btnCancelarRespuesta.setOnClickListener {
            holder.layoutResponder.visibility = View.GONE
            holder.inputRespuesta.text.clear()
        }

        // Enviar respuesta
        holder.btnEnviarRespuesta.setOnClickListener {
            val textoRespuesta = holder.inputRespuesta.text.toString().trim()
            if (textoRespuesta.isNotEmpty()) {
                val nuevaRespuesta = Comentario(
                    id = System.currentTimeMillis().toString(),
                    usuario = "Tú",
                    fecha = "Hoy",
                    hora = "Ahora",
                    texto = textoRespuesta
                )
                comentario.respuestas.add(nuevaRespuesta)
                holder.inputRespuesta.text.clear()
                holder.layoutResponder.visibility = View.GONE

                // Mostrar respuestas actualizadas
                holder.layoutVerRespuestas.visibility = View.VISIBLE
                holder.contenedorRespuestas.visibility = View.VISIBLE
                holder.btnVerRespuestas.text = "Ocultar respuestas"
                holder.iconoVerRespuestas.rotation = 90f

                mostrarRespuestas(holder.contenedorRespuestas, comentario.respuestas)
            }
        }
    }

    override fun getItemCount(): Int = comentarios.size

    private fun mostrarRespuestas(container: LinearLayout, respuestas: MutableList<Comentario>) {
        container.removeAllViews()

        val contexto = container.context
        val recycler = RecyclerView(contexto)
        recycler.layoutManager = LinearLayoutManager(contexto)
        recycler.adapter = ComentarioAdapter(respuestas, onResponderClick, nivel + 1)

        container.addView(recycler)
    }
}