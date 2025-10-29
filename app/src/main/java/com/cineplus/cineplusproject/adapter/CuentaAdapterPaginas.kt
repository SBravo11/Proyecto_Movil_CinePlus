package com.cineplus.cineplusproject.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.cineplus.cineplusproject.ui.cuenta.CuentaMisDatosFragment
import com.cineplus.cineplusproject.ui.cuenta.CuentaMisComprasFragment

class CuentaAdapterPaginas(fragment: Fragment): FragmentStateAdapter(fragment){

    //Estas son la cantidad de las pestañas
    override fun getItemCount(): Int = 2

    //Devuelve Fragment(el correcto) para cada posición de la pestaña
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> CuentaMisDatosFragment()
            1 -> CuentaMisComprasFragment()
            else -> throw IllegalStateException("Posición de pestaña no válida: $position")
        }
    }

}
