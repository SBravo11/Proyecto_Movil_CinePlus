package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable
import java.sql.Time
import java.util.Date

@Serializable
data class Funcion(
    val id:Int,
    val idPelicula:Int, //FK
    val idCine:Int, // FK
    val fecha:String,
    val hora:String,
    val sala:String?, // string para evitar operaciones externas con el valor
    val formatoFuncion:String?, // ej: 2d o Regular
    val idiomaFuncion:String

)
