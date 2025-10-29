package com.cineplus.cineplusproject.ui.cuenta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.cineplus.cineplusproject.databinding.FragmentCuentaMisDatosBinding
import com.cineplus.cineplusproject.models.Cliente
import com.cineplus.cineplusproject.repository.AutenticacionRepository
import com.cineplus.cineplusproject.adapter.CuentaViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class CuentaMisDatosFragment : Fragment() {

    private var _binding: FragmentCuentaMisDatosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CuentaViewModel by activityViewModels()
    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCuentaMisDatosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        // Cargar datos si no están cargados
        if (viewModel.cliente.value == null) {
            viewModel.cargarDatosCliente()
        }
    }

    private fun setupObservers() {
        // Observar estado de carga
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE

            // Ocultar/mostrar solo los datos del usuario
            val visibilityDatos = if (isLoading) View.GONE else View.VISIBLE
            binding.apply {
                tvNombreUsuario.visibility = visibilityDatos
                tvApellidoUsuario.visibility = visibilityDatos
                tvGeneroUsuario.visibility = visibilityDatos
                tvDniUsuario.visibility = visibilityDatos
                tvFechaNacimientoUsuario.visibility = visibilityDatos
                tvCelularUsuario.visibility = visibilityDatos
                tvDepartamentoUsuario.visibility = visibilityDatos
                tvProvinciaUsuario.visibility = visibilityDatos
                tvDistritoUsuario.visibility = visibilityDatos
                tvDireccionUsuario.visibility = visibilityDatos
                tvEstadoCivilUsuario.visibility = visibilityDatos
                tvCineFavoritoUsuario.visibility = visibilityDatos
                tvEmailUsuario.visibility = visibilityDatos

            }
        }

        // Observar errores
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.limpiarError()
            }
        }

        // Observar datos del cliente
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            cliente?.let { setDatosCliente(it) }
        }

        // Observar nombre del cine favorito
        viewModel.nombreCineFavorito.observe(viewLifecycleOwner) { nombre ->
            binding.tvCineFavoritoUsuario.text = nombre
        }
    }

    private fun setDatosCliente(cliente: Cliente) {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        binding.apply {
            // ✅ SOLO MODIFICAR LOS TextView QUE TERMINAN EN "Usuario"

            // Datos Cineplus
            tvNombreUsuario.text = cliente.nombre
            tvApellidoUsuario.text = cliente.apellido
            tvGeneroUsuario.text = cliente.genero ?: "No especificado"
            tvDniUsuario.text = cliente.dni
            tvFechaNacimientoUsuario.text = formatearFecha(cliente.fechaNacimiento)

            // Datos de Contacto
            tvCelularUsuario.text = cliente.celular ?: "No especificado"
            tvDepartamentoUsuario.text = cliente.departamento ?: "No especificado"
            tvProvinciaUsuario.text = cliente.provincia ?: "No especificado"
            tvDistritoUsuario.text = cliente.distrito ?: "No especificado"
            tvDireccionUsuario.text = cliente.direccion ?: "No especificada"
            tvEstadoCivilUsuario.text = cliente.estadoCivil ?: "No especificado"

            // Email del usuario autenticado
            tvEmailUsuario.text = obtenerEmailUsuario()
        }
    }

    private fun formatearFecha(fechaString: String): String {
        return try {
            // Si la fecha viene en formato "yyyy-MM-dd", convertirla a "dd/MM/yyyy"
            val formatoEntrada = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val fecha = formatoEntrada.parse(fechaString)
            fecha?.let { it -> formatoFecha.format(it) } ?: fechaString
        } catch (e: Exception) {
            fechaString
        }
    }

    private fun obtenerEmailUsuario(): String {
        val usuario = AutenticacionRepository.obtenerUsuarioActual()
        return usuario?.email ?: "No disponible"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}