package com.example.connectra.ui.feed

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFeedBinding
import com.example.connectra.ui.common.PostAdapter

class FeedFragment : Fragment(R.layout.fragment_feed) {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    private lateinit var postAdapter: PostAdapter

    private val feedViewModel: FeedViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication
        val repository = application.publicacionRepository
        FeedViewModelFactory(repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFeedBinding.bind(view)

        setupRecyclerView()
        setupSearchNavigation()

        observeViewModel()
    }

    private fun setupRecyclerView() {
        // Inicializa el adaptador con una lista vacía
        postAdapter = PostAdapter(
            emptyList(),
            onPostClick = { pubConDetalles ->
                // Pasa el ID de la publicación a la siguiente pantalla
                val action = FeedFragmentDirections.actionFeedFragmentToDetallePostFragment(
                    pubConDetalles.publicacion.id_publicacion
                )
                findNavController().navigate(action)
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
            // Cuando el ViewModel obtenga los datos, los envía al adaptador
            postAdapter.submitList(listaDePublicaciones)
        }

        feedViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Mostrar/ocultar un spinner de carga
            // loadingSpinner en fragment_feed.xml

            //binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        feedViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                // Muestra un Toast o un Snackbar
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