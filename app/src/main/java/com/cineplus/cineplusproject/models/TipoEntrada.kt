package com.cineplus.cineplusproject.models

data class TipoEntrada(
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    var cantidad: Int = 0
)