package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.adapter.CinesAdapter
import com.cineplus.cineplusproject.databinding.FragmentCineBinding
import com.cineplus.cineplusproject.adapter.CineViewModel

class CineFragment : Fragment() {

    private var _binding: FragmentCineBinding? = null
    private val binding get() = _binding!!

    private val cineViewModel: CineViewModel by activityViewModels()
    private lateinit var cinesAdapter: CinesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()

        //Cargar cines en caso no esten cargados
        if (cineViewModel.cines.value == null || cineViewModel.cines.value!!.isEmpty()) {
            cineViewModel.cargarCines()
        }
    }

    private fun setupRecyclerView() {
        cinesAdapter = CinesAdapter(emptyList()) { cine ->

            //Guardar el cine que seleeciono el usuario, en el CineviewModel
            cineViewModel.seleccionarCine(cine)

            //Ir a DetalleCineFragment
            findNavController().navigate(
                R.id.action_cineFragment_to_detalleCineFragment,
                bundleOf("idCine" to cine.id)
            )
        }

        binding.rvCines.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cinesAdapter
        }
    }

    private fun setupObservers() {
        cineViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rvCines.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        cineViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                cineViewModel.clearError()
            }
        }

        cineViewModel.cines.observe(viewLifecycleOwner) { cines ->

            if (cines.isEmpty()) {
                binding.tvMensajeVacio.visibility = View.VISIBLE
                binding.rvCines.visibility = View.GONE
            } else {
                binding.tvMensajeVacio.visibility = View.GONE
                binding.rvCines.visibility = View.VISIBLE
                cinesAdapter.actualizarCines(cines)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}