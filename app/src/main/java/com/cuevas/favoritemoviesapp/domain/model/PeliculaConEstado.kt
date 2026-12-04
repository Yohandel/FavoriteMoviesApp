package com.cuevas.favoritemoviesapp.domain.model

data class PeliculaConEstado(
    val pelicula: Pelicula,
    val precioAlquiler: Double,
    val disponible: Boolean,
    val estadoTexto: String
)
