package com.example.connectra.ui.account.drafts

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentMyPostsBinding
import com.example.connectra.ui.common.PostAdapter
import android.widget.Toast
import com.example.connectra.ui.main.MainActivity
import androidx.fragment.app.viewModels
import com.example.connectra.ConnectraApplication
import android.content.Context
import android.content.Intent
import com.example.connectra.ui.account.edit_posts.edit_draft.EditDraftActivity

class DraftsFragment : Fragment(R.layout.fragment_drafts) {

    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!

    private lateinit var postAdapter: PostAdapter

    private val draftsViewModel: DraftsViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication
        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        DraftsViewModelFactory(
            application.publicacionRepository,
            loggedInUserId
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMyPostsBinding.bind(view)

        setupRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        draftsViewModel.cargarBorradores()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val intent = Intent(requireContext(), EditDraftActivity::class.java)
                intent.putExtra("publicacionId", pubConDetalles.publicacion.id_publicacion)
                (activity as? MainActivity)?.openEditDraftActivity(intent)
            },
            onLikeClick = {  },
            onDislikeClick = { },
            onFavoriteClick = {  },
            onCommentClick = { },
            onMenuOptionClick = { pubConDetalles, itemId ->
                when(itemId) {
                    R.id.btnEliminar -> {
                        draftsViewModel.eliminarBorrador(pubConDetalles)
                        Toast.makeText(requireContext(), "Borrador eliminado", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            showMenu = true,
            showFavorite = false,
            showInteractions = false,
            showPublishOption = true,
            onPublish = { pubConDetalles ->
                draftsViewModel.publicarBorrador(pubConDetalles)
            },
            onEditDraft = { pubConDetalles ->
                val intent = Intent(requireContext(), EditDraftActivity::class.java)
                intent.putExtra("publicacionId", pubConDetalles.publicacion.id_publicacion)
                (activity as? MainActivity)?.openEditDraftActivity(intent)
            }
        )

        binding.myPostsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.myPostsRecyclerView.adapter = postAdapter
    }

    private fun observeViewModel() {
        draftsViewModel.borradores.observe(viewLifecycleOwner) { borradores ->
            postAdapter.submitList(borradores)
        }

        draftsViewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        }

        draftsViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.myPostsRecyclerView.visibility = View.GONE
                binding.noResultsText.visibility = View.GONE
            } else {
                val borradores = draftsViewModel.borradores.value
                if (borradores.isNullOrEmpty()) {
                    binding.myPostsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    binding.myPostsRecyclerView.visibility = View.VISIBLE
                    binding.noResultsText.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}