package com.example.connectra.ui.post_detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.connectra.R
import com.example.connectra.data.model.ComentarioConUsuario
import android.content.Context
import android.view.inputmethod.InputMethodManager

class ComentarioAdapter(
    private val comentarios: MutableList<ComentarioConUsuario>,
    private val onResponderClick: (comentario: ComentarioConUsuario, textoRespuesta: String) -> Unit,
    private val onVerRespuestasClick: (comentarioPadre: ComentarioConUsuario) -> Unit,
    private val onOcultarRespuestasClick: (comentarioPadre: ComentarioConUsuario) -> Unit,
    private val onLikeClick: (comentarioId: Int) -> Unit,
    private val onDislikeClick: (comentarioId: Int) -> Unit,
    private val nivel: Int = 0
) : RecyclerView.Adapter<ComentarioAdapter.ComentarioViewHolder>() {

    // Maximo de niveles de comentarios respuestas
    private val MAX_REPLY_DEPTH = 3

    inner class ComentarioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val usuario: TextView = itemView.findViewById(R.id.UsuarioComentario)
        val fecha: TextView = itemView.findViewById(R.id.FechaComentario)
        val hora: TextView = itemView.findViewById(R.id.HoraComentario)
        val texto: TextView = itemView.findViewById(R.id.textoComentario)
        val fotoPerfil: ImageView = itemView.findViewById(R.id.fotoPerfilComentario)
        val btnResponder: TextView = itemView.findViewById(R.id.BtnResponder)
        val layoutVerRespuestas: LinearLayout = itemView.findViewById(R.id.layoutVerRespuestas)
        val btnVerRespuestas: TextView = itemView.findViewById(R.id.btnVerRespuestas)
        val iconoVerRespuestas: ImageView = itemView.findViewById(R.id.iconoVerRespuestas)
        val contenedorRespuestas: LinearLayout = itemView.findViewById(R.id.contenedorRespuestas)
        val layoutResponder: LinearLayout = itemView.findViewById(R.id.layoutResponder)
        val inputRespuesta: EditText = itemView.findViewById(R.id.inputRespuesta)
        val btnCancelarRespuesta: TextView = itemView.findViewById(R.id.btnCancelarRespuesta)
        val btnEnviarRespuesta: TextView = itemView.findViewById(R.id.btnEnviarRespuesta)
        val likeContainer: LinearLayout = itemView.findViewById(R.id.likeContainerComentario)
        val dislikeContainer: LinearLayout = itemView.findViewById(R.id.dislikeContainerComentario)
        val iconoLike: ImageView = itemView.findViewById(R.id.iconoLike)
        val numeroLike: TextView = itemView.findViewById(R.id.numeroLike)
        val iconoDislike: ImageView = itemView.findViewById(R.id.iconoDislike)
        val numeroDislike: TextView = itemView.findViewById(R.id.numeroDislike)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComentarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comentario, parent, false)
        val params = view.layoutParams as ViewGroup.MarginLayoutParams
        params.marginStart = nivel * 40
        view.layoutParams = params
        return ComentarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComentarioViewHolder, position: Int) {
        val comentarioConUsuario = comentarios[position]
        val comentario = comentarioConUsuario.comentario
        val usuario = comentarioConUsuario.usuario

        holder.usuario.text = usuario.alias
        holder.texto.text = comentario.comentario

        try {
            val partes = comentario.fecha_hora_creacion.split(" ")
            holder.fecha.text = partes[0]
            holder.hora.text = partes[1].split(":").take(2).joinToString(":")
        } catch (e: Exception) {
            holder.fecha.text = "Fecha"
            holder.hora.text = "Hora"
        }

        Glide.with(holder.fotoPerfil.context).load(usuario.avatar).circleCrop().into(holder.fotoPerfil)

        holder.layoutVerRespuestas.visibility = if (comentarioConUsuario.hasChildren) View.VISIBLE else View.GONE

        if (comentarioConUsuario.areRepliesVisible) {
            holder.contenedorRespuestas.visibility = View.VISIBLE
            holder.iconoVerRespuestas.rotation = 90f
            holder.btnVerRespuestas.text = "Ocultar respuestas"
            mostrarRespuestas(holder.contenedorRespuestas, comentarioConUsuario.respuestas)
        } else {
            holder.contenedorRespuestas.visibility = View.GONE
            holder.iconoVerRespuestas.rotation = 0f
            holder.btnVerRespuestas.text = "Ver respuestas"
        }

        holder.layoutVerRespuestas.setOnClickListener {
            if (comentarioConUsuario.areRepliesVisible) {
                // Ocultar
                onOcultarRespuestasClick(comentarioConUsuario)
            } else {
                // Mostrar
                onVerRespuestasClick(comentarioConUsuario)
            }
        }

        if (nivel < MAX_REPLY_DEPTH) {
            holder.btnResponder.visibility = View.VISIBLE
            holder.btnResponder.setOnClickListener {
                holder.layoutResponder.visibility = View.VISIBLE

                holder.inputRespuesta.requestFocus()
                val imm = holder.itemView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(holder.inputRespuesta, InputMethodManager.SHOW_IMPLICIT)
            }
        } else {
            holder.btnResponder.visibility = View.GONE
        }

        holder.btnCancelarRespuesta.setOnClickListener {
            holder.layoutResponder.visibility = View.GONE
            holder.inputRespuesta.text.clear()
        }

        holder.btnEnviarRespuesta.setOnClickListener {
            val textoRespuesta = holder.inputRespuesta.text.toString().trim()
            if (textoRespuesta.isNotEmpty()) {
                onResponderClick(comentarioConUsuario, textoRespuesta)
                holder.inputRespuesta.text.clear()
                holder.layoutResponder.visibility = View.GONE
            }
        }

        holder.numeroLike.text = comentarioConUsuario.likeCount.toString()
        holder.numeroDislike.text = comentarioConUsuario.dislikeCount.toString()

        holder.likeContainer.setOnClickListener {
            onLikeClick(comentario.id_comentario)
        }
        holder.dislikeContainer.setOnClickListener {
            onDislikeClick(comentario.id_comentario)
        }

        val colorAzul = ContextCompat.getColor(holder.itemView.context, R.color.primary)
        val colorGris = ContextCompat.getColor(holder.itemView.context, R.color.gray)
        val voto = comentarioConUsuario.userVote

        when {
            voto?.tipo == "LIKE" && voto.estado == "ACTIVO" -> {
                holder.iconoLike.setColorFilter(colorAzul)
                holder.numeroLike.setTextColor(colorAzul)
                holder.likeContainer.isActivated = true

                holder.iconoDislike.setColorFilter(colorGris)
                holder.numeroDislike.setTextColor(colorGris)
                holder.dislikeContainer.isActivated = false
            }
            voto?.tipo == "DISLIKE" && voto.estado == "ACTIVO" -> {
                holder.iconoLike.setColorFilter(colorGris)
                holder.numeroLike.setTextColor(colorGris)
                holder.likeContainer.isActivated = false

                holder.iconoDislike.setColorFilter(colorAzul)
                holder.numeroDislike.setTextColor(colorAzul)
                holder.dislikeContainer.isActivated = true
            }
            else -> { // Voto nulo o inactivo
                holder.iconoLike.setColorFilter(colorGris)
                holder.numeroLike.setTextColor(colorGris)
                holder.likeContainer.isActivated = false

                holder.iconoDislike.setColorFilter(colorGris)
                holder.numeroDislike.setTextColor(colorGris)
                holder.dislikeContainer.isActivated = false
            }
        }
    }

    override fun getItemCount(): Int = comentarios.size

    private fun mostrarRespuestas(container: LinearLayout, respuestas: MutableList<ComentarioConUsuario>) {
        container.removeAllViews()
        val contexto = container.context
        val recycler = RecyclerView(contexto)
        recycler.layoutManager = LinearLayoutManager(contexto)
        recycler.adapter = ComentarioAdapter(
            respuestas,
            onResponderClick,
            onVerRespuestasClick,
            onOcultarRespuestasClick,
            onLikeClick,
            onDislikeClick,
            nivel + 1 // Pasa el nuevo nivel
        )
        container.addView(recycler)
    }

    fun submitList(nuevosComentarios: List<ComentarioConUsuario>) {
        comentarios.clear()
        comentarios.addAll(nuevosComentarios)
        notifyDataSetChanged()
    }
}