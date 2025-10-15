package com.example.connectra.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.example.connectra.databinding.FragmentDetallePostBinding
import com.example.connectra.R
import com.example.connectra.ui.model.Comentario
import com.example.connectra.ui.adapter.ComentarioAdapter

class DetallePostFragment : Fragment() {

    private var _binding: FragmentDetallePostBinding? = null
    private val binding get() = _binding!!

    private lateinit var comentarios: MutableList<Comentario>
    private lateinit var adapter: ComentarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetallePostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        comentarios = mutableListOf(
            Comentario("1", "Sofía", "09/19/25", "14:01", "Este es un comentario"),
            Comentario("2", "Juan", "09/20/25", "09:22", "¡Muy buen post!"),
            Comentario("3", "María", "09/21/25", "11:15", "Gracias por compartir")
        )

        adapter = ComentarioAdapter(comentarios, onResponderClick = { comentario ->
            Toast.makeText(requireContext(), "Responder a ${comentario.usuario}", Toast.LENGTH_SHORT).show()
        })

        binding.recyclerComentarios.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerComentarios.adapter = adapter

        binding.btnRegresar.setOnClickListener {
            findNavController().navigate(R.id.action_detallePostFragment_to_feedFragment)
        }

        binding.ComentarioPost.setOnEditorActionListener { v, actionId, event ->
            val texto = binding.ComentarioPost.text.toString().trim()
            if (texto.isNotEmpty()) {
                agregarComentario(texto)
                true
            } else {
                false
            }
        }
    }

    private fun agregarComentario(texto: String) {
        val nuevoComentario = Comentario(
            id = System.currentTimeMillis().toString(),
            usuario = "Tú",
            fecha = "Hoy",
            hora = "Ahora",
            texto = texto
        )
        comentarios.add(0, nuevoComentario) // insertamos al inicio
        adapter.notifyItemInserted(0)
        binding.recyclerComentarios.scrollToPosition(0)
        binding.ComentarioPost.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
