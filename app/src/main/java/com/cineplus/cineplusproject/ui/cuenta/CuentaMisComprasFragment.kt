package com.cineplus.cineplusproject.ui.cuenta

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.cineplus.cineplusproject.adapter.ComprasPeliculaAdapter
import com.cineplus.cineplusproject.databinding.FragmentCuentaMisComprasBinding
import com.cineplus.cineplusproject.adapter.CuentaViewModel
import androidx.navigation.fragment.findNavController
import com.cineplus.cineplusproject.R

class CuentaMisComprasFragment : Fragment() {

    // Acceder a las vistas
    private var _binding: FragmentCuentaMisComprasBinding? = null
    private val binding get() = _binding!!

    // Acceder al view model y adapter
    private val viewModel: CuentaViewModel by activityViewModels()
    private lateinit var comprasAdapter: ComprasPeliculaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCuentaMisComprasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()

        // Verificar si el cliente está cargado, si no, cargarlo primero
        if (viewModel.cliente.value == null) {
            Log.d("MisCompras", "Cliente no cargado, cargando datos del cliente...")
            viewModel.cargarDatosCliente()
        } else {
            // Si el cliente ya está cargado, cargar compras directamente
            Log.d("MisCompras", "Cliente ya cargado: ${viewModel.cliente.value?.nombre}")
            if (viewModel.compras.value == null) {
                viewModel.cargarHistorialComprasCliente()
            }
        }
    }

    private fun setupRecyclerView() {
        // Inicializar adapter con lista vacía
        comprasAdapter = ComprasPeliculaAdapter(emptyList()) { compraDetalle ->
            // Guardar la compra seleccionada en el ViewModel
            viewModel.seleccionarCompra(compraDetalle)

            // Navegar al ResumenCompra
            findNavController().navigate(
                R.id.action_cuentaFragment_to_resumenCompraFragment
            )
        }

        binding.rvComprasPelicula.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = comprasAdapter
        }
    }

    private fun setupObservers() {
        // Observar estado de carga
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            //Log.d("MisCompras", "isLoading: $isLoading")
            binding.rvComprasPelicula.visibility = if (isLoading) View.GONE else View.VISIBLE
            // Si quieres mostrar un ProgressBar, agrégalo al XML y descoméntalo:
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observar errores
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                //Log.e("MisCompras", "Error: $it")
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.limpiarError()
            }
        }

        // Observar cliente (cuando se cargue, cargar compras)
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            cliente?.let {
                //Log.d("MisCompras", "Cliente cargado: ${it.nombre} (ID: ${it.id})")
                // Solo cargar compras si no están ya cargadas
                if (viewModel.compras.value == null) {
                    //Log.d("MisCompras", "Cargando historial de compras...")
                    viewModel.cargarHistorialComprasCliente()
                }
            }
        }

        // Observar lista de compras
        viewModel.compras.observe(viewLifecycleOwner) { compras ->
            //Log.d("MisCompras", "Observer compras llamado - compras es null: ${compras == null}")

            if (compras == null) {
                //Log.d("MisCompras", "compras es NULL - esperando datos...")
                return@observe
            }

            //Log.d("MisCompras", "Compras recibidas: ${compras.size}")

            if (compras.isEmpty()) {
                //Log.d("MisCompras", "Lista de compras VACÍA")
                Toast.makeText(
                    requireContext(),
                    "No tienes compras registradas",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Log de cada compra para debug
                compras.forEachIndexed { index, compra ->
                    //Log.d("MisCompras", "Compra $index: ${compra.pelicula.titulo} - ${compra.compra.fechaCompra}")
                }
                comprasAdapter.actualizarCompras(compras)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}