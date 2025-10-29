package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.databinding.FragmentPeliculaDetalleComprarBinding
import com.cineplus.cineplusproject.db.CinesData
import com.cineplus.cineplusproject.db.LocalMoviesData

class PeliculaDetalleComprar : Fragment() {

    private var _binding: FragmentPeliculaDetalleComprarBinding? = null
    private val binding get() = _binding!!

    private var peliculaId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPeliculaDetalleComprarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        peliculaId = arguments?.getInt("pelicula_id", -1) ?: -1

        val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }
        if (pelicula != null) {
            binding.txtTituloPelicula.text = pelicula.titulo
            Glide.with(this).load(pelicula.portada).into(binding.imgPelicula)
        }

        setupCinesSpinner()

        val horaClickListener = View.OnClickListener { v ->
            val horaSeleccionada = (v as Button).text.toString()
            val cineSeleccionado = binding.listaCinesPelicula.selectedItem.toString()
            navegarAButacas(cineSeleccionado, horaSeleccionada)
        }

        binding.btnHorario1PeliculaComprar.setOnClickListener(horaClickListener)
        binding.btnHorario2PeliculaComprar.setOnClickListener(horaClickListener)

        binding.btnVolver.setOnClickListener { findNavController().popBackStack() }
        binding.btnDetallePelicula.setOnClickListener { findNavController().popBackStack() }
    }

    private fun setupCinesSpinner() {
        val listaDeCines = CinesData.obtenerCines()

        val nombresDeCines = listaDeCines.map { it.nombre }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombresDeCines)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.listaCinesPelicula.adapter = adapter
    }

    private fun navegarAButacas(cine: String, hora: String) {

        val bundle = bundleOf(
            "pelicula_id" to peliculaId,
            "cine_nombre" to cine,
            "hora_seleccionada" to hora
        )

        findNavController().navigate(R.id.action_comprar_to_butaca, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}