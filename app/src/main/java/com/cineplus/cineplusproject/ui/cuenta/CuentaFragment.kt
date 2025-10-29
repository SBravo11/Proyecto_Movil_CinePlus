package com.cineplus.cineplusproject.ui.cuenta

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.adapter.CuentaAdapterPaginas
import com.cineplus.cineplusproject.databinding.FragmentCuentaBinding
import com.google.android.material.tabs.TabLayoutMediator

class CuentaFragment : Fragment() {

    private lateinit var binding: FragmentCuentaBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        //returna inflater.inflate(R.layout.fragment_cuenta, container, false)
        binding = FragmentCuentaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        /*Acceder a TabLayout y ViewPager2*/
        val viewPager = binding.vpCuenta
        val tabLayout = binding.tabLayoutCuenta

        // Configurar ViewPager con el adaptador
        val adapter = CuentaAdapterPaginas(this)
        viewPager.adapter = adapter

        val tabTitles = listOf("Mis Datos", "Mis Compras")

        // Vincular el TabLayout con el ViewPager2
        TabLayoutMediator(tabLayout, viewPager){
        tab, position ->
            tab.text = tabTitles[position]
        }.attach()

    }

}

