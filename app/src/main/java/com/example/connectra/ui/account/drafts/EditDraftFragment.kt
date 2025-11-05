package com.example.connectra.ui.account.drafts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import com.example.connectra.R
import com.example.connectra.ui.common.FotoPostAdapter
import androidx.navigation.NavController
import android.content.Intent
import android.app.Activity
import com.example.connectra.ui.account.AccountFragment
import com.example.connectra.ui.main.MainActivity
import android.graphics.BitmapFactory
import com.example.connectra.ui.common.FotoItem


class EditDraftFragment : Fragment() {


    private lateinit var inputTitulo: EditText
    private lateinit var inputDescripcion: EditText
    private lateinit var recyclerFotos: RecyclerView

    private var titulo: String? = null
    private var descripcion: String? = null
    private var fotos: List<Int> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { bundle ->
            titulo = bundle.getString("titulo")
            descripcion = bundle.getString("descripcion")
            fotos = bundle.getIntegerArrayList("fotos") ?: emptyList()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_edit_draft, container, false)

        inputTitulo = view.findViewById(R.id.inputTitulo)
        inputDescripcion = view.findViewById(R.id.inputDescripcion)
        recyclerFotos = view.findViewById(R.id.recyclerFotos)

        if (titulo.isNullOrEmpty()) titulo = "Título de prueba"
        if (descripcion.isNullOrEmpty()) descripcion = "Descripción de prueba"

        val fotosConDescripcion = mutableListOf(
            FotoItem(
                bitmap = BitmapFactory.decodeResource(resources, R.mipmap.image_post_1_foreground),
                descripcion = "Descripción de la foto 1"
            ),
            FotoItem(
                bitmap = BitmapFactory.decodeResource(resources, R.mipmap.image_post_2_foreground),
                descripcion = "Descripción de la foto 2"
            ),
            FotoItem(
                bitmap = BitmapFactory.decodeResource(resources, R.mipmap.image_post_1_foreground),
                descripcion = "Descripción de la foto 3"
            )
        )

        inputTitulo.setText(titulo)
        inputDescripcion.setText(descripcion)

        recyclerFotos.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recyclerFotos.adapter = FotoPostAdapter(fotosConDescripcion) { position ->
            fotosConDescripcion.removeAt(position)
            recyclerFotos.adapter?.notifyItemRemoved(position)
        }

        view.findViewById<ImageView>(R.id.btnRegresar).setOnClickListener {
            mostrarDialogSalir()
        }

        view.findViewById<Button>(R.id.btnPublicar).setOnClickListener {
            mostrarDialogPublicar()
        }

        return view
    }

    /** Obtiene el NavController del NavHost hijo de AccountFragment */
    private fun getAccountNavController(): NavController? {
        val mainNavHost = requireActivity()
            .supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) ?: return null

        val accountFragment = mainNavHost.childFragmentManager.fragments
            .firstOrNull { it is AccountFragment } ?: return null

        return accountFragment.childFragmentManager
            .findFragmentById(R.id.nav_perfil_host_fragment)
            ?.findNavController()
    }

    private fun mostrarDialogSalir() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_salir_create_post, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        val btnDescartar = dialogView.findViewById<View>(R.id.btnDescartar)
        val btnContinuar = dialogView.findViewById<View>(R.id.btnContinuarEditando)

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            (requireActivity() as EditDraftActivity).apply {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "drafts")
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }

        }



        btnDescartar.setOnClickListener {
            dialog.dismiss()
            (requireActivity() as EditDraftActivity).apply {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "drafts")
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }

        }


        btnContinuar.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun mostrarDialogPublicar() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_publicar_create_post, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        val btnEditar = dialogView.findViewById<View>(R.id.btnEditar)
        val btnPublicar = dialogView.findViewById<View>(R.id.btnPublicar)

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            (requireActivity() as EditDraftActivity).apply {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "drafts")
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }


        btnEditar.setOnClickListener { dialog.dismiss() }

        btnPublicar.setOnClickListener {
            dialog.dismiss()
            requireActivity().apply {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("startTab", "feed")
                startActivity(intent)
                finish()
            }
        }


        dialog.show()
    }



}