package com.cuevas.favoritemoviesapp.presentation.screens.formulario

data class FormularioUiState(
    val peliculaId: Int? = null,
    val nombre: String = "",
    val descripcion: String = "",
    val imagenUrl: String = "",
    val esEdicion: Boolean = false
)
