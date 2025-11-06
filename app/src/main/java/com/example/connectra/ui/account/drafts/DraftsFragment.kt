package com.example.connectra.ui.account.drafts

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


class DraftsFragment : Fragment(R.layout.fragment_drafts) {

    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMyPostsBinding.bind(view)

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val adapter = PostAdapter(
            onPostClick = { pubConDetalles ->
            },
            onLikeClick = {  },
            onDislikeClick = { },
            onFavoriteClick = {  },
            onCommentClick = { },
            onMenuOptionClick = { pubConDetalles, itemId ->
                when(itemId) {
                    R.id.btnEliminar -> {
                        Toast.makeText(requireContext(), "Eliminar: ${pubConDetalles.publicacion.titulo}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            showMenu = true,
            showFavorite = false,
            showInteractions = false,
            showPublishOption = true,
            onPublish = { pubConDetalles ->
                // draftsViewModel.publicarBorrador(pubConDetalles)
                findNavController().navigate(R.id.myPostFragment)
            },
            onEditDraft = { pubConDetalles ->
                // (requireActivity() as MainActivity).openEditDraftActivity(pubConDetalles.publicacion.id_publicacion)
                (requireActivity() as MainActivity).openEditDraftActivity()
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