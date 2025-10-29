package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable

@Serializable
data class DetalleEntrada(
    val id:Int,
    val idCompra:Int,
    val idTipoEntrada:Int?, // NULL: Si se elimina la referencia se setea a NULL en auto.
    val cantidad:Int,
    val subtotal:Double
)
