package com.cineplus.cineplusproject.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cineplus.cineplusproject.databinding.ItemCineBinding
import com.cineplus.cineplusproject.models.Cine

class CinesAdapter(
    private var cines: List<Cine>,
    private val onCineClick: (Cine) -> Unit
) : RecyclerView.Adapter<CinesAdapter.CineViewHolder>() {

    fun actualizarCines(nuevosCines: List<Cine>) {
        cines = nuevosCines
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CineViewHolder {
        val binding = ItemCineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CineViewHolder, position: Int) {
        holder.bind(cines[position])
    }

    override fun getItemCount() = cines.size

    inner class CineViewHolder(
        private val binding: ItemCineBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cine: Cine) {
            binding.tvNombreCine.text = cine.nombre
            binding.tvDireccionCine.text = cine.direccion

            binding.root.setOnClickListener {
                onCineClick(cine)
            }
        }
    }
}