package com.example.connectra.ui.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentMyPostsBinding
import com.example.connectra.ui.adapter.PostAdapter
import com.example.connectra.ui.model.Post
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.connectra.ui.view.MyPostFragmentDirections
import androidx.core.os.bundleOf
import android.content.Intent


class DraftsFragment : Fragment(R.layout.fragment_drafts) {

    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMyPostsBinding.bind(view)

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        // Ejemplo de posts del usuario
        val myPosts = listOf(
            Post(
                imagenPerfil = R.mipmap.image_avatar_1_round,
                usuario = "Light05",
                fecha = "10/16/25",
                titulo = "Mi primer post",
                imagenPost = R.mipmap.image_post_1_foreground,
                likes = "5",
                dislikes = "0",
                comentarios = "2"
            ),
            Post(
                imagenPerfil = R.mipmap.image_avatar_1_round,
                usuario = "Light05",
                fecha = "10/15/25",
                titulo = "Otro post",
                imagenPost = 0,
                likes = "10",
                dislikes = "1",
                comentarios = "5"
            )
        )

        val adapter = PostAdapter(
            posts = myPosts,
            onPostClick = { post ->
                // No hace nada, lo de abajo es lo que habia antes

                // val mainNavController = requireActivity()
                // .supportFragmentManager
                // .findFragmentById(R.id.nav_host_fragment)
                // ?.findNavController()

                // mainNavController?.navigate(R.id.detallePostFragment)
            },
            onMenuOptionClick = { post, itemId ->
                when(itemId) {
                    R.id.btnPublicar -> {
                        (requireActivity() as MainActivity).openEditPostActivity()
                    }
                    R.id.btnEditar -> {
                        (requireActivity() as MainActivity).openEditPostActivity()
                    }
                    R.id.btnEliminar -> {
                        Toast.makeText(requireContext(), "Eliminar: ${post.titulo}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            showMenu = true,
            showFavorite = false,
            showInteractions = false,
            showPublishOption = true,
            onPublish = { post ->
                // Redirigir a MyPostFragment
                findNavController().navigate(R.id.myPostFragment)
            }
        )


        binding.myPostsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.myPostsRecyclerView.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
