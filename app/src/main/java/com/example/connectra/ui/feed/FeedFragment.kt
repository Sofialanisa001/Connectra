package com.example.connectra.ui.feed

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFeedBinding
import com.example.connectra.ui.auth.AuthActivity
import com.example.connectra.ui.common.PostAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FeedFragment : Fragment(R.layout.fragment_feed) {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private var user: Int = 0

    private lateinit var postAdapter: PostAdapter

    private val feedViewModel: FeedViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)
        user = loggedInUserId
        FeedViewModelFactory(
            application.publicacionRepository,
            application.votoRepository,
            application.favoritoRepository,
            application.comentarioRepository,
            loggedInUserId
        )

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFeedBinding.bind(view)

        setupRecyclerView()
        setupSearchNavigation()
        observeViewModel()

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {

            val prefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
            val userId = prefs.getInt("LOGGED_IN_USER_ID", -1)

            if (userId == -1) {
                val intent = Intent(requireContext(), AuthActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
                return@launchWhenStarted
            }

            delay(150)

            /*feedViewModel.syncPendientes()

            feedViewModel.refrescarDatosSilenciosamente()*/
            feedViewModel.syncFull()

            val nuevoPost = arguments?.getBoolean("nuevoPost") == true

            if (nuevoPost) {
                binding.postsRecyclerView.scrollToPosition(0)
            }


        }

        // SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener {
            lifecycleScope.launch {
                /*feedViewModel.syncVotosPendientes()
                feedViewModel.syncPendientes()
                feedViewModel.syncVotosUsuarioa(user)

                feedViewModel.refrescarDatosSilenciosamente()*/
                feedViewModel.syncFull()

                binding.swipeRefresh.isRefreshing = false
            }
        }


    }

    override fun onResume() {
        super.onResume()

        // refrescar feed del servidor cuando regrese al fragment
        /*lifecycleScope.launch(Dispatchers.IO) {
            try {
                feedViewModel.cargarPublicaciones(showLoading = false)
            } catch (_: Exception) {}
        }*/

        val prefs = requireActivity()
            .getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)

        val userId = prefs.getInt("LOGGED_IN_USER_ID", -1)

        if (userId == -1) {
            val intent = Intent(requireContext(), AuthActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
            return
        }


    }



    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val action = FeedFragmentDirections.actionFeedFragmentToDetallePostFragment(
                    pubConDetalles.publicacion.id_publicacion
                )
                findNavController().navigate(action)
            },
            onLikeClick = { publicacionId ->
                feedViewModel.togglePostVoto(publicacionId, "LIKE")
            },
            onDislikeClick = { publicacionId ->
                feedViewModel.togglePostVoto(publicacionId, "DISLIKE")
            },
            onFavoriteClick = { publicacionId ->
                feedViewModel.togglePostFavorito(publicacionId)
            },
            onCommentClick = { publicacionId ->
            },

            showMenu = false,
            showFavorite = false,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = postAdapter
    }

    // Conecta los LiveData del ViewModel a la UI
    private fun observeViewModel() {
        feedViewModel.publicaciones.observe(viewLifecycleOwner) { listaDePublicaciones ->
            postAdapter.submitList(listaDePublicaciones)
        }

        feedViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.noResultsText.visibility = View.GONE
                binding.postsRecyclerView.visibility = View.GONE
            } else {
                val publicaciones = feedViewModel.publicaciones.value
                if (publicaciones.isNullOrEmpty()) {
                    // No hay publicaciones
                    binding.postsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    // Hay publicaciones
                    binding.noResultsText.visibility = View.GONE
                    binding.postsRecyclerView.visibility = View.VISIBLE

                }
            }
        }

        feedViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Barra de busqueda
    private fun setupSearchNavigation() {
        fun performSearch(query: String) {
            val trimmedQuery = query.trim()
            if (trimmedQuery.isNotEmpty()) {
                val action = FeedFragmentDirections.actionFeedFragmentToBusquedaFragment(trimmedQuery)
                findNavController().navigate(action)
                binding.searchInput.text.clear()
            }
        }

        // Escucha el botón de búsqueda del teclado
        binding.searchInput.setOnEditorActionListener { v: TextView, actionId: Int, event: KeyEvent? ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(v.text.toString())
                true
            } else {
                false
            }
        }

        // Escucha click en el icono de búsqueda
        binding.searchIcon.setOnClickListener {
            performSearch(binding.searchInput.text.toString())
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}