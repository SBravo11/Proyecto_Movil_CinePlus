package com.cineplus.cineplusproject.models

import kotlinx.serialization.Serializable
import java.util.Date
import java.util.UUID

@Serializable
data class Cliente(
    val id:Int,
    val nombre:String,
    val apellido:String,
    val genero: String?,
    val dni:String,
    val fechaNacimiento: String,
    val celular:String?,
    val departamento:String?,
    val provincia:String?,
    val distrito:String?,
    val direccion:String?,
    val estadoCivil:String?,
    val cineFavorito:Int?, // FK Cine(id)
    val auth_id:String
)
