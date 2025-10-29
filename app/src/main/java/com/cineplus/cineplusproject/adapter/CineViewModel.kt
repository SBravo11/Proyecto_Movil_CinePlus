package com.cineplus.cineplusproject.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineplus.cineplusproject.models.Cine
import com.cineplus.cineplusproject.repository.CineRepository
import kotlinx.coroutines.launch

class CineViewModel : ViewModel() {

    //Estado de carga
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    //Estado de error
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    //Lista de cines
    private val _cines = MutableLiveData<List<Cine>>()
    val cines: LiveData<List<Cine>> = _cines

    //Cine seleccionasdo (para DetalleCine)
    private val _cineSeleccionado = MutableLiveData<Cine?>()
    val cineSeleccionado: LiveData<Cine?> = _cineSeleccionado


    fun cargarCines() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = CineRepository.obtenerTodosLosCines()

                result.onSuccess { cinesData ->
                    _cines.value = cinesData
                }.onFailure { exception ->
                    _error.value = "Error al cargar cines: ${exception.message}"
                    _cines.value = emptyList()
                }
            } catch (e: Exception) {
                _error.value = "Error inesperado: ${e.message}"
                _cines.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarCinePorId(idCine: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = CineRepository.obtenerCinePorId(idCine)

                result.onSuccess { cine ->
                    if (cine != null) {
                        _cineSeleccionado.value = cine
                    } else {
                        _error.value = "Cine no encontrado"
                    }
                }.onFailure { exception ->
                    _error.value = "Error al cargar cine: ${exception.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun seleccionarCine(cine: Cine) {
        _cineSeleccionado.value = cine
    }

    fun clearError() {
        _error.value = null
    }
}