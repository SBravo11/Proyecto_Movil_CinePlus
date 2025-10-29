package com.cineplus.cineplusproject.models

data class Asiento(
    val id: String,
    var estado: EstadoAsiento = EstadoAsiento.DISPONIBLE
)

enum class EstadoAsiento {
    DISPONIBLE, SELECCIONADO, OCUPADO
}