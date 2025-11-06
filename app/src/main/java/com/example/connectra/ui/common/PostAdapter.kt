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
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    // Vincula los datos de un Post a la vista
    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val pubConDetalles = getItem(position)
        val publicacion = pubConDetalles.publicacion
        val usuario = pubConDetalles.usuario
        val imagenes = pubConDetalles.imagenes

        val binding = holder.binding

        Glide.with(binding.FotoUsuario.context)
            .load(usuario.avatar) // Carga el ByteArray
            .circleCrop() // Para hacerlo redondo
            .placeholder(R.mipmap.img_account_placeholder_round) // Imagen mientras carga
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
        if (imagenes.isNotEmpty()) {
            // Si hay imágenes, muestra el ViewPager
            binding.viewPagerImagenes.visibility = View.VISIBLE

            // Configurar el adaptador interno
            val imagenAdapter = ImagenAdapter(imagenes)
            binding.viewPagerImagenes.adapter = imagenAdapter

            // Configura el contador
            if (imagenes.size > 1) {
                // Si hay más de 1 imagen, muestra el contador
                binding.tvImageCounter.visibility = View.VISIBLE
                binding.tvImageCounter.text = "1 / ${imagenes.size}"

                // Listener para actualizar el contador al hacer scroll
                binding.viewPagerImagenes.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        super.onPageSelected(position)
                        binding.tvImageCounter.text = "${position + 1} / ${imagenes.size}"
                    }
                })
            } else {
                binding.tvImageCounter.visibility = View.GONE
            }

        } else {
            // Si no hay imágenes, oculta ambos componentes
            binding.viewPagerImagenes.visibility = View.GONE
            binding.tvImageCounter.visibility = View.GONE
        }

        binding.numeroLike.text = pubConDetalles.likeCount.toString()
        binding.numeroDislike.text = pubConDetalles.dislikeCount.toString()
        binding.numeroComentarios.text = pubConDetalles.comentarioCount.toString()

        binding.likeContainer.setOnClickListener { onLikeClick(publicacion.id_publicacion) }
        binding.dislikeContainer.setOnClickListener { onDislikeClick(publicacion.id_publicacion) }
        binding.iconoFavorito.setOnClickListener { onFavoriteClick(publicacion.id_publicacion) }

        // Click general sobre toda la publicacion
        binding.root.setOnClickListener { onPostClick(pubConDetalles) }

        binding.commentButtonContainer.setOnClickListener { onPostClick(pubConDetalles) }

        val colorAzul = ContextCompat.getColor(holder.itemView.context, R.color.primary)
        val colorGris = ContextCompat.getColor(holder.itemView.context, R.color.gray)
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

        // Color de Favorito
        if (pubConDetalles.isFavorito) {
            binding.iconoFavorito.setColorFilter(colorAzul)
        } else {
            binding.iconoFavorito.setColorFilter(colorGris)
        }

        // Menú personalizado de 3 puntos
        if (showMenu && onMenuOptionClick != null) {
            binding.btnOpciones.visibility = View.VISIBLE
            binding.btnOpciones.setOnClickListener { view ->

                // Inflar layout personalizado del menú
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
                val offsetX = -popupView.measuredWidth + view.width - 0 // ajusta si lo quieres más adentro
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
                    // Llama a la función de dialog (que también debes actualizar)
                    showEliminarDialogPublicar(context = view.context, post = pubConDetalles)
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
                        // Llama a la función de dialog (que también debes actualizar)
                        showPublicarDialogPublicar(context = view.context, post = pubConDetalles)
                    } else {
                        showEliminarDialog(view.context, pubConDetalles)
                    }
                }

            }

        } else {
            binding.btnOpciones.visibility = View.GONE
        }

        // Visibilidad del icono de favorito
        binding.iconoFavorito.visibility = if (showFavorite) View.VISIBLE else View.GONE

        // Visibilidad del contenedor de interacciones
        binding.root.findViewById<View>(R.id.interactionsContainer)?.visibility =
            if (showInteractions) View.VISIBLE else View.GONE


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
            dialog.dismiss() // cerrar al eliminar
        }

        dialog.show()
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
        private val PostDiffCallback = object : DiffUtil.ItemCallback<PublicacionConDetalles>() {
            override fun areItemsTheSame(oldItem: PublicacionConDetalles, newItem: PublicacionConDetalles): Boolean {
                return oldItem.publicacion.id_publicacion == newItem.publicacion.id_publicacion
            }

            override fun areContentsTheSame(oldItem: PublicacionConDetalles, newItem: PublicacionConDetalles): Boolean {
                return oldItem.publicacion == newItem.publicacion &&
                        oldItem.usuario == newItem.usuario &&
                        oldItem.likeCount == newItem.likeCount &&
                        oldItem.dislikeCount == newItem.dislikeCount &&
                        oldItem.comentarioCount == newItem.comentarioCount &&
                        oldItem.userVote == newItem.userVote &&
                        oldItem.isFavorito == newItem.isFavorito &&
                        oldItem.imagenes.size == newItem.imagenes.size
            }
        }
    }
}
