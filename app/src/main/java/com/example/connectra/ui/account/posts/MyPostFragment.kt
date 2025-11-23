package com.example.connectra.ui.account.posts

import android.content.Context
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
import androidx.fragment.app.viewModels
import com.example.connectra.ConnectraApplication
import android.content.Intent
import com.example.connectra.ui.account.edit_posts.edit_my_post.EditPostActivity

class MyPostFragment : Fragment(R.layout.fragment_my_posts) {

    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!

    private lateinit var postAdapter: PostAdapter

    private val myPostViewModel: MyPostViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        MyPostViewModelFactory(
            application.publicacionRepository,
            application.votoRepository,
            application.favoritoRepository,
            application.comentarioRepository,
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
        android.util.Log.d("DEBUG_FRAGMENT", "MyPostFragment onResume - Refrescando datos...")
        myPostViewModel.refrescarPublicaciones()
    }

    override fun setMenuVisibility(menuVisible: Boolean) {
        super.setMenuVisibility(menuVisible)
        if (menuVisible && _binding != null) {
            myPostViewModel.refrescarPublicaciones()
        }
    }

    private fun observeViewModel() {
        myPostViewModel.publicaciones.observe(viewLifecycleOwner) { misPublicaciones ->
            postAdapter.submitList(misPublicaciones)
        }

        myPostViewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }

        myPostViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.myPostsRecyclerView.visibility = View.GONE
                binding.noResultsText.visibility = View.GONE
            } else {
                val publicaciones = myPostViewModel.publicaciones.value
                if (publicaciones.isNullOrEmpty()) {
                    binding.myPostsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    binding.myPostsRecyclerView.visibility = View.VISIBLE
                    binding.noResultsText.visibility = View.GONE
                }
            }
        }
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

            onLikeClick = { publicacionId ->
                myPostViewModel.togglePostVoto(publicacionId, "LIKE")
            },
            onDislikeClick = { publicacionId ->
                myPostViewModel.togglePostVoto(publicacionId, "DISLIKE")
            },
            onFavoriteClick = { publicacionId ->
                myPostViewModel.togglePostFavorito(publicacionId)
            },
            onCommentClick = { publicacionId ->
            },

            onMenuOptionClick = { pubConDetalles, itemId ->
                when(itemId) {
                    R.id.btnEditar -> {
                        val intent = Intent(requireContext(), EditPostActivity::class.java)
                        intent.putExtra("publicacionId", pubConDetalles.publicacion.id_publicacion)
                        (activity as? MainActivity)?.openEditPostActivity(intent)
                    }
                    R.id.btnEliminar -> {
                        myPostViewModel.eliminarPublicacion(pubConDetalles.publicacion.id_publicacion)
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