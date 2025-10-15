package com.example.connectra.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connectra.R
import com.example.connectra.ui.adapter.FotoCreatePostAdapter
import androidx.navigation.fragment.findNavController
import android.widget.ImageView

class CreatePostFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_create_post, container, false)

        // RecyclerView
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerFotos)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = FotoCreatePostAdapter(
            listOf(
                R.mipmap.image_post_2_foreground,
                R.mipmap.image_post_2_foreground,
                R.mipmap.image_post_2_foreground,
                R.mipmap.image_post_2_foreground,
                R.mipmap.image_post_2_foreground
            )
        )

        // Botón regresar
        val btnRegresar = view.findViewById<ImageView>(R.id.btnRegresar)
        btnRegresar.setOnClickListener {
            findNavController().navigate(R.id.action_createPostFragment_to_feedFragment)
        }

        return view
    }
}
