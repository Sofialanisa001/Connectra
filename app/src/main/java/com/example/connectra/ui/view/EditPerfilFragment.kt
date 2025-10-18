package com.example.connectra.ui.view

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.connectra.R
import android.content.Intent
import android.app.Activity

class EditPerfilFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnRegresar = view.findViewById<View>(R.id.btnRegresar)
        val btnGuardarDatos = view.findViewById<View>(R.id.btnGuardarDatos)

        // Botón regresar → dialog salir
        btnRegresar.setOnClickListener {
            showSalirDialog()
        }

        // Botón guardar → dialog guardar
        btnGuardarDatos.setOnClickListener {
            showGuardarDialog()
        }
    }

    private fun showSalirDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_salir_editar_perfil, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnCancelar = dialogView.findViewById<LinearLayout>(R.id.btnCancelar)
        val btnSalir = dialogView.findViewById<LinearLayout>(R.id.btnSalir)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnSalir.setOnClickListener {
            dialog.dismiss()
            (requireActivity() as EditPerfilActivity).apply {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "myPost")
                setResult(Activity.RESULT_OK, resultIntent)
                finish() // cierra EditPerfilActivity y regresa al Activity que lo abrió
            }
        }

        dialog.show()
    }

    private fun showGuardarDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_guardar_editar_perfil, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnCancelar = dialogView.findViewById<LinearLayout>(R.id.btnCancelar)
        val btnGuardar = dialogView.findViewById<LinearLayout>(R.id.btnGuardar)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            // Aquí podrías guardar los datos antes de cerrar
            (requireActivity() as EditPerfilActivity).apply {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "myPost")
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }

        dialog.show()

    }
}
