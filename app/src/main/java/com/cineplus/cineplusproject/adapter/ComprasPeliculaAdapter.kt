package com.cineplus.cineplusproject.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cineplus.cineplusproject.databinding.ItemCompraPeliculaBinding
import com.cineplus.cineplusproject.repository.CompraConDetalles
import java.text.SimpleDateFormat
import java.util.Locale

class ComprasPeliculaAdapter(
    private var compras: List<CompraConDetalles>,
    private val onCompraClick: (CompraConDetalles) -> Unit
) : RecyclerView.Adapter<ComprasPeliculaAdapter.CompraViewHolder>() {

    fun actualizarCompras(nuevasCompras: List<CompraConDetalles>) {
        compras = nuevasCompras
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompraViewHolder {
        val binding = ItemCompraPeliculaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CompraViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompraViewHolder, position: Int) {
        holder.bind(compras[position])
    }

    override fun getItemCount() = compras.size

    inner class CompraViewHolder(
        private val binding: ItemCompraPeliculaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(compraDetalle: CompraConDetalles) {

            binding.tvTituloPelicula.text = compraDetalle.pelicula.titulo

            val (fechaCompra, horaCompra) = separarFechaHora(compraDetalle.compra.fechaCompra)
            binding.tvFechaCompra.text = "Compra: $fechaCompra - $horaCompra"

            val fechaFuncionFormateada = formatearFecha(compraDetalle.funcion.fecha)
            val horaFuncion = compraDetalle.funcion.hora
            binding.tvHoraFuncion.text = "Función: $fechaFuncionFormateada - $horaFuncion"

            binding.tvNombreCine.text = compraDetalle.cine.nombre

            binding.root.setOnClickListener {
                onCompraClick(compraDetalle)
            }
        }


        private fun separarFechaHora(fechaCompra: String): Pair<String, String> {
            return try {

                val formato = when {
                    fechaCompra.contains("T") -> "yyyy-MM-dd'T'HH:mm:ss"
                    fechaCompra.contains(" ") && fechaCompra.length > 10 -> "yyyy-MM-dd HH:mm:ss"
                    else -> "yyyy-MM-dd" // Solo fecha
                }

                val inputFormat = SimpleDateFormat(formato, Locale.getDefault())
                val date = inputFormat.parse(fechaCompra)

                if (date != null) {
                    val fechaFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val horaFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                    Pair(fechaFormat.format(date), horaFormat.format(date))
                } else {
                    Pair(fechaCompra, "")
                }
            } catch (e: Exception) {
                when {
                    fechaCompra.contains("T") -> {
                        val partes = fechaCompra.split("T")
                        val fecha = formatearFecha(partes[0])
                        val hora = partes.getOrNull(1)?.substring(0, 5) ?: "00:00"
                        Pair(fecha, hora)
                    }
                    fechaCompra.contains(" ") -> {
                        val partes = fechaCompra.split(" ")
                        val fecha = formatearFecha(partes[0])
                        val hora = partes.getOrNull(1)?.substring(0, 5) ?: "00:00"
                        Pair(fecha, hora)
                    }
                    else -> {
                        Pair(formatearFecha(fechaCompra), "00:00")
                    }
                }
            }
        }

        private fun formatearFecha(fecha: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = inputFormat.parse(fecha)
                date?.let { outputFormat.format(it) } ?: fecha
            } catch (e: Exception) {
                fecha
            }
        }
    }
}