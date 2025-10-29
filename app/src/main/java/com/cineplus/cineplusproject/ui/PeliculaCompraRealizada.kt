package com.cineplus.cineplusproject.ui

import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.databinding.FragmentPeliculaCompraRealizadaBinding
import com.cineplus.cineplusproject.db.LocalMoviesData
import com.cineplus.cineplusproject.db.VentaDbHelper
import com.cineplus.cineplusproject.db.Venta_boleto
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException

class PeliculaCompraRealizada : Fragment() {

    private var _binding: FragmentPeliculaCompraRealizadaBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: VentaDbHelper

    private val PRECIO_ENTRADA_GENERAL = 15.00
    private val PRECIO_ENTRADA_CONADIS = 12.00

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPeliculaCompraRealizadaBinding.inflate(inflater, container, false)
        dbHelper = VentaDbHelper(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cargarDatosBoleta()

        binding.btnRetornarMenu.setOnClickListener {
            findNavController().navigate(R.id.inicioFragment)
        }
    }

    private fun cargarDatosBoleta() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(Venta_boleto.tbVenta.TABLE_NAME, null, null, null, null, null, null)

        if (cursor.moveToFirst()) {
            val peliculaId = cursor.getInt(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_PELICULA_ID))
            val cine = cursor.getString(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_CINE_NOMBRE))
            val hora = cursor.getString(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_HORA_SELECCIONADA))
            val asientos = cursor.getString(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_ASIENTOS_SELECCIONADOS))
            val cantGeneral = cursor.getInt(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_ENTRADA_GENERAL))
            val cantConadis = cursor.getInt(cursor.getColumnIndexOrThrow(Venta_boleto.tbVenta.COLUMN_ENTRADA_CONADIS))

            Toast.makeText(context, "Cant. General leída: $cantGeneral", Toast.LENGTH_SHORT).show()
            Toast.makeText(context, "Cant. CONADIS leída: $cantConadis", Toast.LENGTH_SHORT).show()

            val pelicula = LocalMoviesData.getPeliculasDestacadas().find { it.id == peliculaId }
            binding.txtBoletaPeliculaTitulo.text = pelicula?.titulo ?: getString(R.string.pelicula_no_encontrada)

            binding.txtBoletaCine.text = getString(R.string.boleta_cine_format, cine)
            binding.txtBoletaHora.text = getString(R.string.boleta_hora_format, hora)
            binding.txtBoletaAsientos.text = getString(R.string.boleta_asientos_format, asientos)

            val resumenEntradas = StringBuilder()
            if (cantGeneral > 0) resumenEntradas.append("$cantGeneral x Entrada General\n")
            if (cantConadis > 0) resumenEntradas.append("$cantConadis x Entrada CONADIS")
            binding.txtBoletaEntradas.text = resumenEntradas.toString().trim()

            val total = (cantGeneral * PRECIO_ENTRADA_GENERAL) + (cantConadis * PRECIO_ENTRADA_CONADIS)
            binding.txtBoletaTotal.text = getString(R.string.boleta_total_format, total)

            val qrContent = "Película: ${pelicula?.titulo}, Asientos: $asientos, Total: S/ %.2f".format(total)
            generarQR(qrContent)

            db.delete(Venta_boleto.tbVenta.TABLE_NAME, null, null)
        } else {
            Toast.makeText(context, getString(R.string.compra_no_encontrada), Toast.LENGTH_SHORT).show()
        }
        cursor.close()
    }

    private fun generarQR(contenido: String) {
        val writer = MultiFormatWriter()
        try {
            val bitMatrix = writer.encode(contenido, BarcodeFormat.QR_CODE, 400, 400)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            binding.imgQrCode.setImageBitmap(bmp)
        } catch (e: WriterException) {
            e.printStackTrace()
            Toast.makeText(context, getString(R.string.error_generar_qr), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        dbHelper.close()
    }
}