package com.example.connectra.ui.account.posts

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentMyPostsBinding
import com.example.connectra.ui.common.PostAdapter
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.connectra.ui.main.MainActivity

class MyPostFragment : Fragment(R.layout.fragment_my_posts) {

    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!

    private lateinit var postAdapter: PostAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMyPostsBinding.bind(view)

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(

            onPostClick = { pubConDetalles ->
                val mainNavController = requireActivity()
                    .supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment)
                    ?.findNavController()

                val bundle = Bundle().apply {
                    putInt("publicacionId", pubConDetalles.publicacion.id_publicacion)
                }
                mainNavController?.navigate(R.id.detallePostFragment, bundle)
            },
            onLikeClick = {  },
            onDislikeClick = { },
            onFavoriteClick = {  },
            onCommentClick = { },
            onMenuOptionClick = { pubConDetalles, itemId ->
                when(itemId) {
                    R.id.btnEditar -> {
                        (requireActivity() as MainActivity).openEditPostActivity()
                    }
                    R.id.btnEliminar -> {
                        Toast.makeText(requireContext(), "Eliminar: ${pubConDetalles.publicacion.titulo}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            showMenu = true,
            showFavorite = false,
            showInteractions = true,
            showPublishOption = false
        )

        binding.myPostsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.myPostsRecyclerView.adapter = postAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}