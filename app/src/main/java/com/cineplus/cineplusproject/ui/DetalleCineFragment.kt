package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.cineplus.cineplusproject.R
import com.cineplus.cineplusproject.databinding.FragmentDetalleCineBinding
import com.cineplus.cineplusproject.adapter.CineViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class DetalleCineFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentDetalleCineBinding? = null
    private val binding get() = _binding!!

    private val cineViewModel: CineViewModel by activityViewModels()

    private var googleMap: GoogleMap? = null
    private var ubicacionCine: LatLng? = null
    private var nombreCine: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleCineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configToolbar()
        configMap()
        observarCineSeleccionado()
    }

    private fun configToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun configMap() {
        //Obtener el SupportMapFragment
        val mapaFragment = childFragmentManager.findFragmentById(R.id.mapView) as? SupportMapFragment

        if (mapaFragment != null) {
            binding.progressBar.visibility = View.VISIBLE
            mapaFragment.getMapAsync(this)
        } else {
            binding.tvError.visibility = View.VISIBLE
            binding.tvError.text = "Error al cargar el mapa"
        }
    }

    private fun observarCineSeleccionado() {
        cineViewModel.cineSeleccionado.observe(viewLifecycleOwner) { cine ->
            if (cine != null) {

                // Mostrar información del cine
                binding.tvNombreCine.text = cine.nombre
                binding.tvDireccionCine.text = cine.direccion
                nombreCine = cine.nombre

                // Verificar coordenadas
                if (cine.latitud != null && cine.longitud != null) {
                    ubicacionCine = LatLng(cine.latitud, cine.longitud)

                    // Si el mapa ya está listo, agregar marcador
                    googleMap?.let { map ->
                        agregarMarcador(map, ubicacionCine!!, nombreCine)
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Este cine no tiene ubicación registrada",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.tvError.visibility = View.VISIBLE
                    binding.tvError.text = "Ubicación no disponible"
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Error: No se pudo cargar el cine",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        binding.progressBar.visibility = View.GONE

        //Configurar mapa
        configurarMapa(map)

        //Si ya tenemos la ubicación, agregar marcador con la laitud y longitud del cine
        ubicacionCine?.let { ubicacion ->
            agregarMarcador(map, ubicacion, nombreCine)
        }
    }

    private fun configurarMapa(map: GoogleMap) {
        //Controles de zoom
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isZoomGesturesEnabled = true
        map.uiSettings.isScrollGesturesEnabled = true
        map.uiSettings.isRotateGesturesEnabled = true
        map.uiSettings.isTiltGesturesEnabled = true

        //Deshabilitar toolbar del mapa (para que no interfiera con el nuestro)
        map.uiSettings.isMapToolbarEnabled = false

        map.uiSettings.isMyLocationButtonEnabled = false
    }

    private fun agregarMarcador(map: GoogleMap, ubicacion: LatLng, titulo: String) {
        map.clear()

        //Agregar marcador
        map.addMarker(
            MarkerOptions()
                .position(ubicacion)
                .title(titulo)
        )

        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(ubicacion, 16f),
            1000,
            null
        )

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}