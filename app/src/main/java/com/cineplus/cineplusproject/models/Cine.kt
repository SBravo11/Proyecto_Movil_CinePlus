package com.cineplus.cineplusproject.models

import kotlinx.serialization.Serializable

@Serializable
data class Cine(
    val id:Int,
    val nombre:String,
    val direccion:String,
    val latitud:Double?,
    val longitud:Double?
)