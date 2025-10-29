package com.cineplus.cineplusproject.models.dulceria

data class DetalleDulceria(
    val id:Int,
    val idCompra:Int,
    val idConsumible:Int?, // NULL: Si se elimina la referencia se setea a NULL en auto.
    val cantidad:Int,
    val subtotal:Double
)
