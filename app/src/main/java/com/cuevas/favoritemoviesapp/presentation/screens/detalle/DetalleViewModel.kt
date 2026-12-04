package com.cuevas.favoritemoviesapp.presentation.screens.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuevas.favoritemoviesapp.data.repository.PeliculaRepositoryImpl
import com.cuevas.favoritemoviesapp.domain.usecase.EliminarPeliculaUseCase
import com.cuevas.favoritemoviesapp.domain.usecase.ObtenerPeliculaPorIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val obtenerPeliculaPorIdUseCase: ObtenerPeliculaPorIdUseCase = ObtenerPeliculaPorIdUseCase(PeliculaRepositoryImpl),
    private val eliminarPeliculaUseCase: EliminarPeliculaUseCase = EliminarPeliculaUseCase(PeliculaRepositoryImpl)
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalleUiState())
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    fun cargarPelicula(id: Int) {
        viewModelScope.launch {
            val pelicula = obtenerPeliculaPorIdUseCase(id)
            _uiState.update { it.copy(pelicula = pelicula) }
        }
    }

    fun eliminarPelicula(id: Int, onEliminado: () -> Unit) {
        viewModelScope.launch {
            eliminarPeliculaUseCase(id)
            onEliminado()
        }
    }
}
