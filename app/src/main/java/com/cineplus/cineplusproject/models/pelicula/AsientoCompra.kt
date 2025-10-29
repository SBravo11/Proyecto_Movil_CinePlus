package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable

@Serializable
data class AsientoCompra(
    val id:Int,
    val idCompra:Int, // FK
    val idAsientoFuncion:Int? // FK | NULL: Si se elimina la referencia se setea a NULL en auto.
)
