package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable

@Serializable
data class TipoEntrada(
    val id:Int,
    val nombre:String, // ej: General, Niño, Mayor de 60, Conadis
    val descripcion:String?,
    val precio:Double
)
