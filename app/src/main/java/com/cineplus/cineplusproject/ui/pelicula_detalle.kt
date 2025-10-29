package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.databinding.FragmentPeliculaDetalleBinding
import com.cineplus.cineplusproject.db.LocalMoviesData

class PeliculaDetalle : Fragment() {

    private var _binding: FragmentPeliculaDetalleBinding? = null
    private val binding get() = _binding!!
    private var peliculaId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPeliculaDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        peliculaId = arguments?.getInt("pelicula_id", -1) ?: -1

        if (peliculaId != -1) {
            val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }

            if (pelicula != null) {
                binding.txtTituloPelicula.text = pelicula.titulo
                binding.txtSinopsisPelicula.text = pelicula.sinopsis
                binding.txtIdiomaDisponiblePelicula.text = pelicula.idioma
                binding.txtTiposPelicula1.text = pelicula.formato

                Glide.with(this)
                    .load(pelicula.portada)
                    .into(binding.imgPelicula)
            }
        }

        binding.btnVolver.setOnClickListener { findNavController().popBackStack() }

        binding.btnDetalleComprarPelicula.setOnClickListener {
            if (peliculaId != -1) {
                val bundle = bundleOf("pelicula_id" to peliculaId)
                findNavController().navigate(R.id.action_detalle_to_comprar, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}