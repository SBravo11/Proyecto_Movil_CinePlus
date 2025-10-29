package com.cineplus.cineplusproject.models.pelicula

import kotlinx.serialization.Serializable
import java.sql.Timestamp

@Serializable
data class CompraEntrada(
    val id:Int,
    val idCliente:Int,
    val idFuncion:Int?, // NULL: Si se elimina la referencia se setea a NULL en auto.
    val dni:String,
    val nombreTitular:String,
    val fechaCompra:String,
    val total:Double?
)
