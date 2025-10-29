package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.adapter.TiposEntradaAdapter
import com.cineplus.cineplusproject.databinding.FragmentPeliculaButacaEntradaBinding
import com.cineplus.cineplusproject.db.LocalMoviesData
import com.cineplus.cineplusproject.models.TipoEntrada

class PeliculaButacaEntrada : Fragment() {

    private var _binding: FragmentPeliculaButacaEntradaBinding? = null
    private val binding get() = _binding!!

    private lateinit var tiposEntradaAdapter: TiposEntradaAdapter

    private var peliculaId: Int = -1
    private var cineNombre: String = ""
    private var horaSeleccionada: String = ""
    private var butacasSeleccionadas: String = ""

    private val listaTiposEntrada = listOf(
        TipoEntrada("Entrada General 2D OL", "Entrada para función 2D", 15.00),
        TipoEntrada("Entrada CONADIS", "Presentar carnet CONADIS", 12.00)
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPeliculaButacaEntradaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            peliculaId = it.getInt("pelicula_id")
            cineNombre = it.getString("cine_nombre", "")
            horaSeleccionada = it.getString("hora_seleccionada", "")
            butacasSeleccionadas = it.getString("butacas_seleccionadas", "")
        }

        val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }
        pelicula?.let {
            binding.txtTituloPeliculaButacas.text = it.titulo
        }

        setupRecyclerView()
        actualizarTotal()

        binding.btnVolver.setOnClickListener { findNavController().popBackStack() }

        binding.btnContinuar.setOnClickListener {
            val totalEntradas = listaTiposEntrada.sumOf { it.cantidad }
            if (totalEntradas == 0) {
                Toast.makeText(context, "Debe seleccionar al menos una entrada", Toast.LENGTH_SHORT).show()
            } else {
                navegarAConfirmacion()
            }
        }
    }

    private fun navegarAConfirmacion() {
        val entradasSeleccionadasStr = listaTiposEntrada
            .filter { it.cantidad > 0 }
            .joinToString(separator = ", ") { "${it.cantidad} x ${it.nombre}" }

        val montoTotal = listaTiposEntrada.sumOf { it.cantidad * it.precio }.toFloat()

        val bundle = bundleOf(
            "pelicula_id" to peliculaId,
            "cine_nombre" to cineNombre,
            "hora_seleccionada" to horaSeleccionada,
            "butacas_seleccionadas" to butacasSeleccionadas,
            "entradas_seleccionadas" to entradasSeleccionadasStr,
            "monto_total" to montoTotal
        )

        findNavController().navigate(R.id.action_entrada_to_confirmar, bundle)
    }

    private fun setupRecyclerView() {
        tiposEntradaAdapter = TiposEntradaAdapter(listaTiposEntrada) {
            actualizarTotal()
        }
        binding.listaEntradas.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = tiposEntradaAdapter
        }
    }

    private fun actualizarTotal() {
        val total = listaTiposEntrada.sumOf { it.precio * it.cantidad }
        binding.btnContinuar.text = "Continuar (S/ %.2f)".format(total)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}