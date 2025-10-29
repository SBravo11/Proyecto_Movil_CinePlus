package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable

@Serializable
data class Pelicula(
    val id:Int,
    val titulo:String,
    val sinopsis:String?,
    val idioma:String,
    val formato:String?,
    val portada:String?, //Url
    val estadoCartelera:String = "En Cartelera"
)
