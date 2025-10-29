package com.cineplus.cineplusproject.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cineplus.cineplusproject.databinding.ItemAsientoBinding
import com.cineplus.cineplusproject.models.Asiento
import com.cineplus.cineplusproject.models.EstadoAsiento

class AsientosAdapter(
    private val asientos: List<Asiento>
) : RecyclerView.Adapter<AsientosAdapter.AsientoViewHolder>() {

    inner class AsientoViewHolder(private val binding: ItemAsientoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(asiento: Asiento) {

            binding.cbAsiento.text = asiento.id

            when (asiento.estado) {
                EstadoAsiento.DISPONIBLE -> {
                    binding.cbAsiento.isChecked = false
                    binding.cbAsiento.isEnabled = true
                }
                EstadoAsiento.SELECCIONADO -> {
                    binding.cbAsiento.isChecked = true
                    binding.cbAsiento.isEnabled = true
                }
                EstadoAsiento.OCUPADO -> {
                    binding.cbAsiento.isChecked = false
                    binding.cbAsiento.isEnabled = false
                }
            }

            binding.cbAsiento.setOnClickListener {

                if (asiento.estado == EstadoAsiento.DISPONIBLE) {
                    asiento.estado = EstadoAsiento.SELECCIONADO
                    binding.cbAsiento.isChecked = true
                } else if (asiento.estado == EstadoAsiento.SELECCIONADO) {
                    asiento.estado = EstadoAsiento.DISPONIBLE
                    binding.cbAsiento.isChecked = false
                }

            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AsientoViewHolder {
        val binding = ItemAsientoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AsientoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AsientoViewHolder, position: Int) {
        holder.bind(asientos[position])
    }

    override fun getItemCount(): Int = asientos.size

    fun obtenerAsientosSeleccionados(): List<Asiento> {
        return asientos.filter { it.estado == EstadoAsiento.SELECCIONADO }
    }
}