package com.cineplus.cineplusproject.models

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.adapter.MovieCardType
import com.cineplus.cineplusproject.adapter.OnMovieClickListener
import com.cineplus.cineplusproject.adapter.PeliculasAdapter
import com.cineplus.cineplusproject.databinding.FragmentInicioBinding
import com.cineplus.cineplusproject.db.LocalMoviesData

class Inicio : Fragment(), OnMovieClickListener {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private lateinit var destacadasAdapter: PeliculasAdapter
    private lateinit var proximamenteAdapter: PeliculasAdapter
    private lateinit var vistosAdapter: PeliculasAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        fetchAndDistributePeliculas() // Esta función ahora usará datos locales
    }

    private fun setupRecyclerViews() {
        destacadasAdapter = PeliculasAdapter(emptyList(), MovieCardType.FULL, this)
        proximamenteAdapter = PeliculasAdapter(emptyList(), MovieCardType.COMPACT, this)
        vistosAdapter = PeliculasAdapter(emptyList(), MovieCardType.COMPACT, this)

        binding.rvDestacadas.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = destacadasAdapter
        }

        binding.rvProximamente.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = proximamenteAdapter
        }

        binding.rvVistos.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = vistosAdapter
        }
    }

    private fun fetchAndDistributePeliculas() {

        val allMovies = LocalMoviesData.getPeliculasDestacadas()

        val destacadasList = allMovies.filter { it.estado == "En Cartelera" }
        val proximamenteList = allMovies.filter { it.estado == "Próximo Estreno" }
        val vistosList = allMovies.filter { it.estado == "Fuera de Cartelera" }

        destacadasAdapter.updateData(destacadasList)
        proximamenteAdapter.updateData(proximamenteList)
        vistosAdapter.updateData(vistosList)
    }

    override fun onMovieClick(movieId: Int) {
        val bundle = bundleOf("pelicula_id" to movieId)
        findNavController().navigate(R.id.action_inicio_to_peliculaDetalle, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}