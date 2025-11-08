package com.example.connectra.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.databinding.ItemPostBinding
import android.view.View
import android.widget.PopupWindow
import android.view.View.MeasureSpec
import android.view.ViewGroup.LayoutParams
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import android.util.TypedValue
import android.content.Context
import androidx.viewpager2.widget.ViewPager2
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.ui.common.ImagenAdapter
import com.bumptech.glide.Glide
import android.os.Bundle

class PostAdapter(
    private val onPostClick: (PublicacionConDetalles) -> Unit,  // Callback al hacer click en una publicación
    private val onLikeClick: (publicacionId: Int) -> Unit,
    private val onDislikeClick: (publicacionId: Int) -> Unit,
    private val onFavoriteClick: (publicacionId: Int) -> Unit,
    private val onCommentClick: (publicacionId: Int) -> Unit,
    private val onMenuOptionClick: ((PublicacionConDetalles, Int) -> Unit)? = null, // Callback para opciones del menú (3 puntos)
    private val showMenu: Boolean = true, // Menú de opciones
    private val showFavorite: Boolean = true, // Icono de favorito
    private val showInteractions: Boolean = true, // Contenedor interacciones
    private val showPublishOption: Boolean = false, // Opcion Publicar en 3 puntitos
    private val onPublish: ((PublicacionConDetalles) -> Unit)? = null, // Callback para acción de publicar
    private val onEditDraft: ((PublicacionConDetalles) -> Unit)? = null // Callback para editar borradores
) : ListAdapter<PublicacionConDetalles, PostAdapter.PostViewHolder>(PostDiffCallback) {

    inner class PostViewHolder(val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pageChangeCallback: ViewPager2.OnPageChangeCallback? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        onBindViewHolder(holder, position, mutableListOf())
    }

    // Pasa los datos de un Post a la vista
    override fun onBindViewHolder(holder: PostViewHolder, position: Int, payloads: MutableList<Any>) {
        val pubConDetalles = getItem(position)
        val binding = holder.binding

        if (payloads.isEmpty()) {
            val publicacion = pubConDetalles.publicacion
            val usuario = pubConDetalles.usuario
            Glide.with(binding.FotoUsuario.context)
                .load(usuario.avatar)
                .circleCrop()
                .placeholder(R.mipmap.img_account_placeholder_round)
                .into(binding.FotoUsuario)

            binding.Usuario.text = usuario.alias
            try {
                val fechaSolo = publicacion.fecha_creacion.split(" ")[0]
                binding.Fecha.text = fechaSolo
            } catch (e: Exception) {
                binding.Fecha.text = publicacion.fecha_creacion
            }
            binding.Titulo.text = publicacion.titulo

            // Lógica del Carrusel
            val imagenes = pubConDetalles.imagenes
            if (imagenes.isNotEmpty()) {
                binding.viewPagerImagenes.visibility = View.VISIBLE
                val imagenAdapter = ImagenAdapter(imagenes)
                binding.viewPagerImagenes.adapter = imagenAdapter

                if (imagenes.size > 1) {
                    binding.tvImageCounter.visibility = View.VISIBLE
                    binding.tvImageCounter.text = "1 / ${imagenes.size}"

                    holder.pageChangeCallback?.let { binding.viewPagerImagenes.unregisterOnPageChangeCallback(it) }

                    val newCallback = object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            super.onPageSelected(position)
                            binding.tvImageCounter.text = "${position + 1} / ${imagenes.size}"
                        }
                    }
                    binding.viewPagerImagenes.registerOnPageChangeCallback(newCallback)
                    holder.pageChangeCallback = newCallback
                } else {
                    binding.tvImageCounter.visibility = View.GONE
                }
            } else {
                binding.viewPagerImagenes.visibility = View.GONE
                binding.tvImageCounter.visibility = View.GONE
            }

            // Click Listeners
            binding.likeContainer.setOnClickListener { onLikeClick(pubConDetalles.publicacion.id_publicacion) }
            binding.dislikeContainer.setOnClickListener { onDislikeClick(pubConDetalles.publicacion.id_publicacion) }
            binding.iconoFavorito.setOnClickListener { onFavoriteClick(pubConDetalles.publicacion.id_publicacion) }
            binding.root.setOnClickListener { onPostClick(pubConDetalles) }
            binding.commentButtonContainer.setOnClickListener { onPostClick(pubConDetalles) }

            // Menú
            bindMenu(holder, pubConDetalles)

            updateVoteViews(binding, pubConDetalles)
            updateFavoriteView(binding, pubConDetalles)
            binding.numeroComentarios.text = pubConDetalles.comentarioCount.toString()

        } else {
            val bundle = payloads[0] as? Bundle ?: return

            if (bundle.containsKey(KEY_VOTE)) {
                updateVoteViews(binding, pubConDetalles)
            }
            if (bundle.containsKey(KEY_FAVORITE)) {
                updateFavoriteView(binding, pubConDetalles)
            }
            if (bundle.containsKey(KEY_COMMENT)) {
                binding.numeroComentarios.text = pubConDetalles.comentarioCount.toString()
            }
        }
    }

    private fun showEliminarDialog(context: Context, post: PublicacionConDetalles) {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_eliminar_my_post, null)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permite cerrar tocando fuera
        dialog.setCanceledOnTouchOutside(true)

        // Fondo transparente
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Referencias a botones
        val btnCancelar = dialogView.findViewById<View>(R.id.btnCancelar)
        val btnEliminar = dialogView.findViewById<View>(R.id.btnEliminar)

        btnCancelar.setOnClickListener {
            dialog.dismiss() // cerrar al cancelar
        }

        btnEliminar.setOnClickListener {
            onMenuOptionClick?.invoke(post, R.id.btnEliminar)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEliminarDialogPublicar(context: Context, post: PublicacionConDetalles) {

        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_eliminar_drafts, null)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permite cerrar tocando fuera
        dialog.setCanceledOnTouchOutside(true)

        // Fondo transparente
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Referencias a botones
        val btnCancelar = dialogView.findViewById<View>(R.id.btnCancelar)
        val btnEliminar = dialogView.findViewById<View>(R.id.btnEliminar)

        btnCancelar.setOnClickListener {
            dialog.dismiss() // cerrar al cancelar
        }

        btnEliminar.setOnClickListener {
            onMenuOptionClick?.invoke(post, R.id.btnEliminar)
            dialog.dismiss() // cerrar al eliminar
        }

        dialog.show()
    }

    private fun updateVoteViews(binding: ItemPostBinding, pubConDetalles: PublicacionConDetalles) {
        binding.numeroLike.text = pubConDetalles.likeCount.toString()
        binding.numeroDislike.text = pubConDetalles.dislikeCount.toString()

        val colorAzul = ContextCompat.getColor(binding.root.context, R.color.primary)
        val colorGris = ContextCompat.getColor(binding.root.context, R.color.gray)
        val voto = pubConDetalles.userVote

        // Colores de Votos
        when {
            voto?.tipo == "LIKE" && voto.estado == "ACTIVO" -> {
                binding.iconoLike.setColorFilter(colorAzul)
                binding.numeroLike.setTextColor(colorAzul)
                binding.likeContainer.isActivated = true
                binding.iconoDislike.setColorFilter(colorGris)
                binding.numeroDislike.setTextColor(colorGris)
                binding.dislikeContainer.isActivated = false
            }
            voto?.tipo == "DISLIKE" && voto.estado == "ACTIVO" -> {
                binding.iconoLike.setColorFilter(colorGris)
                binding.numeroLike.setTextColor(colorGris)
                binding.likeContainer.isActivated = false
                binding.iconoDislike.setColorFilter(colorAzul)
                binding.numeroDislike.setTextColor(colorAzul)
                binding.dislikeContainer.isActivated = true
            }
            else -> { // Voto nulo o INACTIVO
                binding.iconoLike.setColorFilter(colorGris)
                binding.numeroLike.setTextColor(colorGris)
                binding.likeContainer.isActivated = false
                binding.iconoDislike.setColorFilter(colorGris)
                binding.numeroDislike.setTextColor(colorGris)
                binding.dislikeContainer.isActivated = false
            }
        }
    }

    private fun updateFavoriteView(binding: ItemPostBinding, pubConDetalles: PublicacionConDetalles) {
        val colorAzul = ContextCompat.getColor(binding.root.context, R.color.primary)
        val colorGris = ContextCompat.getColor(binding.root.context, R.color.gray)

        // Color de Favorito
        if (pubConDetalles.isFavorito) {
            binding.iconoFavorito.setColorFilter(colorAzul)
        } else {
            binding.iconoFavorito.setColorFilter(colorGris)
        }
    }

    private fun bindMenu(holder: PostViewHolder, pubConDetalles: PublicacionConDetalles) {
        val binding = holder.binding
        // Visibilidad del icono de favorito
        binding.iconoFavorito.visibility = if (showFavorite) View.VISIBLE else View.GONE

        // Visibilidad del contenedor de interacciones
        binding.root.findViewById<View>(R.id.interactionsContainer)?.visibility =
            if (showInteractions) View.VISIBLE else View.GONE

        // Menú personalizado de 3 puntos
        if (showMenu && onMenuOptionClick != null) {
            binding.btnOpciones.visibility = View.VISIBLE
            binding.btnOpciones.setOnClickListener { view ->

                val popupView = LayoutInflater.from(view.context)
                    .inflate(R.layout.layout_post_options, null)

                val widthInDp = 175f // ancho deseado en dp
                val widthInPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    widthInDp,
                    view.context.resources.displayMetrics
                ).toInt()

                // Crear la ventana
                val popupWindow = PopupWindow(
                    popupView,
                    widthInPx,
                    LayoutParams.WRAP_CONTENT,
                    true
                )

                // Fondo y comportamiento
                popupWindow.setBackgroundDrawable(
                    ContextCompat.getDrawable(view.context, R.drawable.background_menu_options)
                )
                popupWindow.isOutsideTouchable = true
                popupWindow.elevation = 8f

                // Posicion de la ventana
                popupView.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
                val offsetX = -popupView.measuredWidth + view.width - 0
                val offsetY = 0
                popupWindow.showAsDropDown(view, offsetX, offsetY)

                // Referencias a botones del menú
                val btnPublicar = popupView.findViewById<View>(R.id.btnPublicar)
                val linePublicar = popupView.findViewById<View>(R.id.linePublicar)

                val visible = if (showPublishOption) View.VISIBLE else View.GONE
                btnPublicar.visibility = visible
                linePublicar.visibility = visible


                val btnEditar = popupView.findViewById<View>(R.id.btnEditar)

                val btnEliminar = popupView.findViewById<View>(R.id.btnEliminar)

                btnPublicar.setOnClickListener {
                    popupWindow.dismiss()
                    showPublicarDialogPublicar(context = view.context, post = pubConDetalles)
                }

                btnEditar.setOnClickListener {
                    popupWindow.dismiss()
                    if (showPublishOption) {
                        onEditDraft?.invoke(pubConDetalles)
                    } else {
                        onMenuOptionClick?.invoke(pubConDetalles, R.id.btnEditar)
                    }
                }

                btnEliminar.setOnClickListener {
                    popupWindow.dismiss()
                    if (showPublishOption) {
                        showEliminarDialogPublicar(context = view.context, post = pubConDetalles)
                    } else {
                        showEliminarDialog(view.context, pubConDetalles)
                    }
                }

            }

        } else {
            binding.btnOpciones.visibility = View.GONE
        }
    }

    private fun showPublicarDialogPublicar(context: Context, post: PublicacionConDetalles) {

        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_publicar_drafts, null)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permite cerrar tocando fuera
        dialog.setCanceledOnTouchOutside(true)

        // Fondo transparente
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Referencias a botones
        val btnCancelar = dialogView.findViewById<View>(R.id.btnCancelar)
        val btnPublicar = dialogView.findViewById<View>(R.id.btnPublicar)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnPublicar.setOnClickListener {
            dialog.dismiss()
            onPublish?.invoke(post)
        }

        dialog.show()
    }

    companion object {
        private const val KEY_VOTE = "VOTE_CHANGED"
        private const val KEY_FAVORITE = "FAVORITE_CHANGED"
        private const val KEY_COMMENT = "COMMENT_COUNT_CHANGED"

        private val PostDiffCallback = object : DiffUtil.ItemCallback<PublicacionConDetalles>() {
            override fun areItemsTheSame(oldItem: PublicacionConDetalles, newItem: PublicacionConDetalles): Boolean {
                // Compara solo el ID
                return oldItem.publicacion.id_publicacion == newItem.publicacion.id_publicacion
            }

            override fun areContentsTheSame(oldItem: PublicacionConDetalles, newItem: PublicacionConDetalles): Boolean {
                // Compara todo el contenido
                return oldItem.publicacion == newItem.publicacion &&
                        oldItem.usuario == newItem.usuario &&
                        oldItem.likeCount == newItem.likeCount &&
                        oldItem.dislikeCount == newItem.dislikeCount &&
                        oldItem.comentarioCount == newItem.comentarioCount &&
                        oldItem.userVote == newItem.userVote &&
                        oldItem.isFavorito == newItem.isFavorito &&
                        (oldItem.imagenes.size == newItem.imagenes.size &&
                                oldItem.imagenes.indices.all { i -> oldItem.imagenes[i] == newItem.imagenes[i] })
            }

            override fun getChangePayload(oldItem: PublicacionConDetalles, newItem: PublicacionConDetalles): Any? {
                val payload = Bundle()

                if (oldItem.userVote != newItem.userVote ||
                    oldItem.likeCount != newItem.likeCount ||
                    oldItem.dislikeCount != newItem.dislikeCount
                ) {
                    payload.putBoolean(KEY_VOTE, true)
                }

                if (oldItem.isFavorito != newItem.isFavorito) {
                    payload.putBoolean(KEY_FAVORITE, true)
                }

                if (oldItem.comentarioCount != newItem.comentarioCount) {
                    payload.putBoolean(KEY_COMMENT, true)
                }

                return if (payload.isEmpty) null else payload
            }
        }
    }
}
