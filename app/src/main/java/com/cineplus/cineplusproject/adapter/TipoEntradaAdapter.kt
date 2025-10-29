package com.cineplus.cineplusproject.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cineplus.cineplusproject.databinding.TiposEntradasBinding
import com.cineplus.cineplusproject.models.TipoEntrada

class TiposEntradaAdapter(
    private val tiposDeEntrada: List<TipoEntrada>,
    private val onCantidadCambiada: () -> Unit
) : RecyclerView.Adapter<TiposEntradaAdapter.TipoEntradaViewHolder>() {

    inner class TipoEntradaViewHolder(private val binding: TiposEntradasBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tipoEntrada: TipoEntrada) {
            // Vincula los datos de la 'data class' con las vistas de tu XML
            binding.ticketTitle.text = tipoEntrada.nombre
            binding.ticketDescription.text = tipoEntrada.descripcion
            binding.ticketPrice.text = "S/ %.2f".format(tipoEntrada.precio)
            binding.ticketQuantity.text = tipoEntrada.cantidad.toString()

            binding.increaseButton.setOnClickListener {
                tipoEntrada.cantidad++
                binding.ticketQuantity.text = tipoEntrada.cantidad.toString()
                onCantidadCambiada() // Llama a la función para actualizar el total
            }

            binding.decreaseButton.setOnClickListener {
                if (tipoEntrada.cantidad > 0) {
                    tipoEntrada.cantidad--
                    binding.ticketQuantity.text = tipoEntrada.cantidad.toString()
                    onCantidadCambiada() // Llama a la función para actualizar el total
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipoEntradaViewHolder {
        val binding = TiposEntradasBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TipoEntradaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TipoEntradaViewHolder, position: Int) {
        holder.bind(tiposDeEntrada[position])
    }

    override fun getItemCount(): Int = tiposDeEntrada.size
}