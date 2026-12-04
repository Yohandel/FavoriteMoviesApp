package com.cuevas.favoritemoviesapp.presentation.screens.detalle

import com.cuevas.favoritemoviesapp.domain.model.Pelicula

data class DetalleUiState(
    val pelicula: Pelicula? = null,
    val isLoading: Boolean = false
)
