package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable

@Serializable
data class AsientoFuncion(
    val id:Int,
    val idFuncion:Int, // UNIQUE, FK
    val idAsiento:Int?, // UNIQUE, FK | NULL: Si se elimina la referencia se setea a NULL en auto.
    val asiento:String,
    val estado:String
)
