package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.adapter.AsientosAdapter
import com.cineplus.cineplusproject.databinding.FragmentPeliculaButacaBinding
import com.cineplus.cineplusproject.db.LocalMoviesData
import com.cineplus.cineplusproject.models.Asiento
import com.cineplus.cineplusproject.models.EstadoAsiento

class PeliculaButaca : Fragment() {

    private var _binding: FragmentPeliculaButacaBinding? = null
    private val binding get() = _binding!!

    private lateinit var asientosAdapter: AsientosAdapter

    private var peliculaId: Int = -1
    private var cineNombre: String = ""
    private var horaSeleccionada: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPeliculaButacaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            peliculaId = it.getInt("pelicula_id")
            cineNombre = it.getString("cine_nombre", "")
            horaSeleccionada = it.getString("hora_seleccionada", "")
        }

        val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }
        binding.txtTituloPeliculaButacas.text = pelicula?.titulo ?: "Seleccionar Butacas"

        setupRecyclerView()

        binding.btnVolver.setOnClickListener { findNavController().popBackStack() }

        binding.btnContinuar.setOnClickListener {
            val seleccionados = asientosAdapter.obtenerAsientosSeleccionados()
            if (seleccionados.isEmpty()) {
                Toast.makeText(context, "Por favor, seleccione al menos un asiento", Toast.LENGTH_SHORT).show()
            } else {
                val nombresAsientos = seleccionados.joinToString(", ") { it.id }
                navegarAEntradas(nombresAsientos)
            }
        }
    }

    private fun navegarAEntradas(asientos: String) {
        val bundle = bundleOf(
            "pelicula_id" to peliculaId,
            "cine_nombre" to cineNombre,
            "hora_seleccionada" to horaSeleccionada,
            "butacas_seleccionadas" to asientos
        )

        findNavController().navigate(R.id.action_butaca_to_entrada, bundle)
    }

    private fun setupRecyclerView() {
        val listaDeAsientos = generarAsientos()
        asientosAdapter = AsientosAdapter(listaDeAsientos)
        binding.listaAsientosPeliculaButacas.apply {
            layoutManager = GridLayoutManager(context, 8)
            adapter = asientosAdapter
        }
    }

    private fun generarAsientos(): List<Asiento> {
        val asientos = mutableListOf<Asiento>()
        val filas = 'A'..'D'
        val columnas = 1..8

        for (fila in filas) {
            for (columna in columnas) {
                asientos.add(Asiento(id = "$fila$columna"))
            }
        }
        asientos.shuffled().take(5).forEach { it.estado = EstadoAsiento.OCUPADO }
        return asientos
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}