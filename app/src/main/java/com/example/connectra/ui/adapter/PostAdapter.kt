package com.example.connectra.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.databinding.ItemPostBinding
import com.example.connectra.ui.model.Post
import android.view.View
import android.widget.PopupWindow
import android.view.View.MeasureSpec
import android.view.ViewGroup.LayoutParams
import androidx.core.content.ContextCompat
import android.util.TypedValue
import android.content.Context
import android.app.Dialog
import android.widget.LinearLayout


class PostAdapter(
    private val posts: List<Post>,
    private val onPostClick: (Post) -> Unit,
    private val onMenuOptionClick: ((Post, Int) -> Unit)? = null,
    private val showMenu: Boolean = true,
    private val showFavorite: Boolean = true,
    private val showInteractions: Boolean = true,
    private val showPublishOption: Boolean = false,
    private val onPublish: ((Post) -> Unit)? = null,
    private val onEditDraft: ((Post) -> Unit)? = null
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        val binding = holder.binding

        // Datos del post
        binding.FotoUsuario.setImageResource(post.imagenPerfil)
        binding.Usuario.text = post.usuario
        binding.Fecha.text = post.fecha
        binding.Titulo.text = post.titulo

        if (post.imagenPost != 0) {
            binding.PostImagen.visibility = View.VISIBLE
            binding.PostImagen.setImageResource(post.imagenPost)
        } else {
            binding.PostImagen.visibility = View.GONE
        }

        binding.numeroLike.text = post.likes
        binding.numeroDislike.text = post.dislikes
        binding.numeroComentarios.text = post.comentarios

        // Click en todo el post
        binding.root.setOnClickListener { onPostClick(post) }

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

                // Crear PopupWindow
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
                popupWindow.elevation = 8f // sombra sutil

                // Medir y alinear con el botón de los 3 puntos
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
                    showPublicarDialogPublicar(context = view.context, post = post)
                }

                btnEditar.setOnClickListener {
                    popupWindow.dismiss()
                    if (showPublishOption) {
                        onEditDraft?.invoke(post)
                    } else {
                        onMenuOptionClick?.invoke(post, R.id.btnEditar)
                    }
                }

                btnEliminar.setOnClickListener {
                    popupWindow.dismiss()
                    if (showPublishOption) {
                        showEliminarDialogPublicar(context = view.context, post = post)
                    } else {
                        showEliminarDialog(view.context)
                    }
                }

            }

        } else {
            binding.btnOpciones.visibility = View.GONE
        }

        // Mostrar u ocultar el icono de favorito
        binding.iconoFavorito.visibility = if (showFavorite) View.VISIBLE else View.GONE

        // Contenedor de interacciones (likes, dislikes, comentarios)
        binding.root.findViewById<View>(R.id.interactionsContainer)?.visibility =
            if (showInteractions) View.VISIBLE else View.GONE


    }

    private fun showEliminarDialog(context: Context) {
        // Inflar layout personalizado
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_eliminar_my_post, null)

        // Crear AlertDialog con layout personalizado
        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permitir cerrar tocando fuera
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

    private fun showEliminarDialogPublicar(context: Context, post: Post) {
        // Inflar layout personalizado
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_eliminar_drafts, null)

        // Crear AlertDialog con layout personalizado
        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permitir cerrar tocando fuera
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

    private fun showPublicarDialogPublicar(context: Context, post: Post) {
        // Inflar layout personalizado
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_publicar_drafts, null)

        // Crear AlertDialog con layout personalizado
        val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Permitir cerrar tocando fuera
        dialog.setCanceledOnTouchOutside(true)

        // Fondo transparente
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Referencias a botones
        val btnCancelar = dialogView.findViewById<View>(R.id.btnCancelar)
        val btnPublicar = dialogView.findViewById<View>(R.id.btnPublicar)

        btnCancelar.setOnClickListener {
            dialog.dismiss() // cerrar al cancelar
        }

        btnPublicar.setOnClickListener {
            dialog.dismiss() // cerrar al publicar
            onPublish?.invoke(post)
        }

        dialog.show()
    }



    override fun getItemCount() = posts.size
}
