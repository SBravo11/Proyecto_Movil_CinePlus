package com.cineplus.cineplusproject.ui.cuenta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.cineplus.cineplusproject.databinding.FragmentResumenCompraBinding
import com.cineplus.cineplusproject.repository.CompraConDetalles
import com.cineplus.cineplusproject.adapter.CuentaViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class ResumenCompraFragment : Fragment() {

    private var _binding: FragmentResumenCompraBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CuentaViewModel by activityViewModels()
    private val dateFormatDisplay = SimpleDateFormat("EEE, dd MMM", Locale("es", "ES"))
    private val dateFormatParse = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormatDisplay = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val timeFormatParse = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val timestampFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val timestampParse = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResumenCompraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar el botón de retroceso del toolbar
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Obtener los datos de la compra seleccionada desde el ViewModel
        val compraSeleccionada = viewModel.compraSeleccionada.value

        if (compraSeleccionada != null) {
            mostrarDatosCompra(compraSeleccionada)
        } else {
            // Si no hay compra seleccionada, volver atrás
            findNavController().navigateUp()
        }
    }

    private fun mostrarDatosCompra(compra: CompraConDetalles) {
        binding.apply {
            // Título de la película
            tvTituloPelicula.text = compra.pelicula.titulo

            // Nombre del cine
            tvNombreCine.text = compra.cine.nombre

            // Fecha de la función (formato: Dom, 01 Ene)
            try {
                val fecha = dateFormatParse.parse(compra.funcion.fecha)
                tvFechaFuncion.text = fecha?.let { dateFormatDisplay.format(it) } ?: compra.funcion.fecha
            } catch (e: Exception) {
                tvFechaFuncion.text = compra.funcion.fecha
            }

            // Hora de la función (formato: 20:00)
            try {
                val hora = timeFormatParse.parse(compra.funcion.hora)
                tvHoraFuncion.text = hora?.let { timeFormatDisplay.format(it) } ?: compra.funcion.hora
            } catch (e: Exception) {
                tvHoraFuncion.text = compra.funcion.hora
            }

            // Sala
            tvSala.text = compra.funcion.sala ?: "Sin sala"

            // Formato (2D SUB, 3D DOB, etc.)
            val formato = compra.funcion.formatoFuncion ?: "2D"
            val idioma = when(compra.funcion.idiomaFuncion.lowercase()) {
                "subtitulado", "sub" -> "SUB"
                "doblado", "dob" -> "DOB"
                else -> compra.funcion.idiomaFuncion.uppercase()
            }
            tvFormato.text = "$formato $idioma"

            // Asientos
            tvAsientos.text = if (compra.asientos.isEmpty()) {
                "Sin asientos asignados"
            } else {
                compra.asientos.joinToString(", ")
            }

            // Número de compra
            tvNumeroCompra.text = "#${String.format("%06d", compra.compra.id)}"

            // Fecha de compra
            try {
                val fechaCompra = timestampParse.parse(compra.compra.fechaCompra)
                tvFechaCompra.text = fechaCompra?.let { timestampFormat.format(it) } ?: compra.compra.fechaCompra
            } catch (e: Exception) {
                tvFechaCompra.text = compra.compra.fechaCompra
            }

            // Titular
            tvTitular.text = compra.compra.nombreTitular

            // Total
            tvTotal.text = "S/ ${String.format("%.2f", compra.compra.total ?: 0.0)}"

            // Limpiar y llenar detalles de entrada
            llDetallesEntrada.removeAllViews()

            compra.detallesEntrada.forEach { detalle ->
                val detalleView = crearVistaDetalle(
                    tipo = detalle.tipoEntrada,
                    cantidad = detalle.cantidad,
                    subtotal = detalle.subtotal
                )
                llDetallesEntrada.addView(detalleView)
            }
        }
    }

    private fun crearVistaDetalle(tipo: String, cantidad: Int, subtotal: Double): View {
        // Crear un LinearLayout horizontal
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 8, 0, 8)
        }

        // TextView para tipo y cantidad
        val tvTipoCantidad = TextView(requireContext()).apply {
            text = "$tipo x$cantidad"
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.darker_gray, null))
            layoutParams = android.widget.LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        // TextView para subtotal
        val tvSubtotal = TextView(requireContext()).apply {
            text = "S/ ${String.format("%.2f", subtotal)}"
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.black, null))
        }

        layout.addView(tvTipoCantidad)
        layout.addView(tvSubtotal)

        return layout
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}