package com.example.connectra.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.ui.adapter.FotoCreatePostAdapter
import androidx.appcompat.app.AlertDialog
import android.widget.Button
import androidx.core.os.bundleOf
import androidx.navigation.NavOptions


class CreatePostFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_create_post, container, false)

        // RecyclerView
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerFotos)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        val fotosConDescripcion = listOf(
            Pair(R.mipmap.image_post_2_foreground, null),
            Pair(R.mipmap.image_post_2_foreground, null),
            Pair(R.mipmap.image_post_2_foreground, null)
        )

        recycler.adapter = FotoCreatePostAdapter(fotosConDescripcion)

        // Botón regresar
        val btnRegresar = view.findViewById<ImageView>(R.id.btnRegresar)
        btnRegresar.setOnClickListener {
            mostrarDialogSalir()
        }

        // Botón publicar
        val btnPublicar = view.findViewById<Button>(R.id.btnPublicar)
        btnPublicar.setOnClickListener {
            mostrarDialogPublicar()
        }


        return view
    }

    private fun mostrarDialogSalir() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_salir_create_post, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.setCanceledOnTouchOutside(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Botones del diálogo
        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        val btnDescartar = dialogView.findViewById<View>(R.id.btnDescartar)
        val btnContinuar = dialogView.findViewById<View>(R.id.btnContinuarEditando)


        btnGuardar.setOnClickListener {
            dialog.dismiss()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_main, false) // Limpiar la pila hasta nav_main, pero no eliminarlo
                .build()

            findNavController().navigate(
                R.id.accountFragment,
                bundleOf("startTab" to "myPost"),
                navOptions
            )
        }

        btnDescartar.setOnClickListener {
            dialog.dismiss()
            findNavController().navigate(R.id.action_createPostFragment_to_feedFragment)
        }

        btnContinuar.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun mostrarDialogPublicar() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_publicar_create_post, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.setCanceledOnTouchOutside(true)

        // Fondo transparente para que las esquinas redondeadas se vean
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Botones dentro del diálogo
        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        val btnEditar = dialogView.findViewById<View>(R.id.btnEditar)
        val btnPublicar = dialogView.findViewById<View>(R.id.btnPublicar)

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_main, false) // Limpiar la pila hasta nav_main, pero no eliminarlo
                .build()

            findNavController().navigate(
                R.id.accountFragment,
                bundleOf("startTab" to "myPost"),
                navOptions
            )
        }

        btnEditar.setOnClickListener {
            dialog.dismiss()
        }

        btnPublicar.setOnClickListener {
            dialog.dismiss()

            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_main, false) // Limpiar la pila hasta nav_main, pero no eliminarlo
                .build()

            findNavController().navigate(
                R.id.accountFragment,
                bundleOf("startTab" to "myPost"),
                navOptions
            )
        }


        dialog.show()
    }

}
