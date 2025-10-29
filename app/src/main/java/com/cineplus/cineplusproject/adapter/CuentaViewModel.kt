package com.cineplus.cineplusproject.adapter

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cineplus.cineplusproject.models.Cliente
import com.cineplus.cineplusproject.repository.AutenticacionRepository
import com.cineplus.cineplusproject.repository.ClienteRepository
import com.cineplus.cineplusproject.repository.CompraConDetalles
import com.cineplus.cineplusproject.repository.CompraRepository
import kotlinx.coroutines.launch

class CuentaViewModel : ViewModel() {

    //Estado de carga
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    //Estado de error
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    //Datos del cliente
    private val _cliente = MutableLiveData<Cliente?>()
    val cliente: LiveData<Cliente?> = _cliente

    //Nombre del cine favorito
    private val _nombreCineFavorito = MutableLiveData<String>()
    val nombreCineFavorito: LiveData<String> = _nombreCineFavorito

    //Historial de compras
    private val _compras = MutableLiveData<List<CompraConDetalles>>()
    val compras: LiveData<List<CompraConDetalles>> = _compras

    //Compra seleccionadsa para ver detalle
    private val _compraSeleccionada = MutableLiveData<CompraConDetalles?>()
    val compraSeleccionada: LiveData<CompraConDetalles?> = _compraSeleccionada

    fun cargarDatosCliente() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                //Obtener Id de usuario autenticado :v
                val usuarioID = AutenticacionRepository.obtenerIdUsuarioActual()

                if (usuarioID == null) {
                    _error.value = "No hay usuario autenticado"
                    _isLoading.value = false
                    return@launch
                }

                //Obtener datos del cliente
                val resultado = ClienteRepository.obtenerClienteXid(usuarioID)

                resultado.onSuccess { datosCliente ->
                    _cliente.value = datosCliente

                    //Cargar nombre del cine favorito(segun el id) :v
                    cargarNombreCineFavorito(datosCliente.cineFavorito)
                }.onFailure { exception ->
                    _error.value = "Error al cargar datos: ${exception.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


    private fun cargarNombreCineFavorito(idCine: Int?) {
        viewModelScope.launch {
            val resultado = ClienteRepository.obtenerNombreCineFavorito(idCine)
            resultado.onSuccess { nombre ->
                _nombreCineFavorito.value = nombre
            }.onFailure {
                _nombreCineFavorito.value = "No especificado"
            }
        }
    }


    fun cargarHistorialComprasCliente() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                //Verificar que se teine el cliente cargado
                val clienteActual = _cliente.value

                if (clienteActual == null) {
                    _error.value = "Primero debe cargar los datos del cliente"
                    _isLoading.value = false
                    return@launch
                }

                //Obtener historial de compras
                val result = CompraRepository.obtenerComprasXCliente(clienteActual.id)

                result.onSuccess { comprasData ->
                    comprasData.forEachIndexed { index, compra ->
                    }
                    _compras.value = comprasData
                }.onFailure { exception ->
                    _error.value = "Error al cargar compras: ${exception.message}"
                    _compras.value = emptyList()
                }
            } catch (e: Exception) {
                _error.value = "Error inesperado: ${e.message}"
                _compras.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun limpiarError() {
        _error.value = null
    }


    fun seleccionarCompra(compra: CompraConDetalles) {
        _compraSeleccionada.value = compra
    }

    fun limpiarCompraSeleccionada() {
        _compraSeleccionada.value = null
    }
}