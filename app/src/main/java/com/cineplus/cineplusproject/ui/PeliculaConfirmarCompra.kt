package com.cineplus.cineplusproject.ui

import android.content.ContentValues
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.db.LocalMoviesData
import com.cineplus.cineplusproject.databinding.FragmentPeliculaConfirmarCompraBinding
import com.cineplus.cineplusproject.db.VentaDbHelper
import com.cineplus.cineplusproject.db.Venta_boleto

class PeliculaConfirmarCompra : Fragment() {

    private var _binding: FragmentPeliculaConfirmarCompraBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: VentaDbHelper

    private val compraBundle = Bundle()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPeliculaConfirmarCompraBinding.inflate(inflater, container, false)

        dbHelper = VentaDbHelper(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            compraBundle.putAll(it)
        }

        cargarResumenDesdeArgumentos()

        binding.btnVolver.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnConfirmar.setOnClickListener {
            guardarCompraEnBaseDeatos()
            findNavController().navigate(R.id.action_confirmar_to_compra_realizada)
        }

        binding.btnCancelar.setOnClickListener {
            findNavController().popBackStack(R.id.inicioFragment, false)
        }
    }

    private fun cargarResumenDesdeArgumentos() {
        val peliculaId = compraBundle.getInt("pelicula_id")
        val cineNombre = compraBundle.getString("cine_nombre", "")
        val entradas = compraBundle.getString("entradas_seleccionadas", "")
        val montoTotal = compraBundle.getFloat("monto_total", 0f)

        val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }
        binding.txtTituloPeliculaButacas.text = pelicula?.titulo ?: "Película no encontrada"

        binding.txtSubtituloPeliculaConfirmar.text = getString(R.string.txt_subtitulo_pelicula_confirmar, cineNombre)
        binding.txtPeliculaResumenTipoEntrada.text = entradas.replace(", ", "\n")
        binding.txtPeliculaResumenSubtotal.text = "" // Oculto o con otro valor
        binding.txtPeliculaResumenTotal.text = "Total: S/ %.2f".format(montoTotal)
    }

    private fun guardarCompraEnBaseDeatos() {
        val db = dbHelper.writableDatabase
        db.delete(Venta_boleto.tbVenta.TABLE_NAME, null, null)

        val entradasStr = compraBundle.getString("entradas_seleccionadas", "")
        var cantGeneral = 0
        var cantConadis = 0

        val regexGeneral = "(\\d+)\\s*x\\s*Entrada General".toRegex()
        val regexConadis = "(\\d+)\\s*x\\s*Entrada CONADIS".toRegex()

        regexGeneral.find(entradasStr)?.let { matchResult ->
            cantGeneral = matchResult.groupValues[1].toIntOrNull() ?: 0
        }

        regexConadis.find(entradasStr)?.let { matchResult ->
            cantConadis = matchResult.groupValues[1].toIntOrNull() ?: 0
        }

        val values = ContentValues().apply {
            put(Venta_boleto.tbVenta.COLUMN_PELICULA_ID, compraBundle.getInt("pelicula_id"))
            put(Venta_boleto.tbVenta.COLUMN_CINE_NOMBRE, compraBundle.getString("cine_nombre"))
            put(Venta_boleto.tbVenta.COLUMN_HORA_SELECCIONADA, compraBundle.getString("hora_seleccionada"))
            put(Venta_boleto.tbVenta.COLUMN_ASIENTOS_SELECCIONADOS, compraBundle.getString("butacas_seleccionadas"))

            put(Venta_boleto.tbVenta.COLUMN_ENTRADA_GENERAL, cantGeneral)
            put(Venta_boleto.tbVenta.COLUMN_ENTRADA_CONADIS, cantConadis)
        }

        val newRowId = db.insert(Venta_boleto.tbVenta.TABLE_NAME, null, values)

        if (newRowId == -1L) {
            Toast.makeText(context, "Error al guardar la compra", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        dbHelper.close() // Cerramos la conexión a la base de datos
    }
}