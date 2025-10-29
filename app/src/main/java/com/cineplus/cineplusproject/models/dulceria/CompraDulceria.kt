package com.cineplus.cineplusproject.models.dulceria

import java.sql.Timestamp

data class CompraDulceria(
    val id:Int,
    val idCliente:Int,
    val idCine:Int?, // NULL: Si se elimina la referencia se setea a NULL en auto.
    val dni:String,
    val nombreTitular:String,
    val fechaCompra:Timestamp,
    val total:Double?

)
