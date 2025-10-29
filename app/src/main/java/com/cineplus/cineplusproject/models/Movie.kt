package com.cineplus.cineplusproject.models

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val id: Int,
    val titulo: String,
    val idioma: String,
    val estado: String,
    val sinopsis: String,
    val formato: String,
    val portada: String
)