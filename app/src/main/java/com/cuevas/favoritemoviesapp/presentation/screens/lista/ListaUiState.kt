package com.cuevas.favoritemoviesapp.presentation.screens.lista

import com.cuevas.favoritemoviesapp.domain.model.PeliculaConEstado

data class ListaUiState(
    val busqueda: String = "",
    val peliculasConEstado: List<PeliculaConEstado> = emptyList(),
    val isLoading: Boolean = false
)
