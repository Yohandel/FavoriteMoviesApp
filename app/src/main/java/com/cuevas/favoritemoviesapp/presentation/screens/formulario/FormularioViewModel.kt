package com.cuevas.favoritemoviesapp.presentation.screens.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuevas.favoritemoviesapp.data.repository.PeliculaRepositoryImpl
import com.cuevas.favoritemoviesapp.domain.usecase.ActualizarPeliculaUseCase
import com.cuevas.favoritemoviesapp.domain.usecase.AgregarPeliculaUseCase
import com.cuevas.favoritemoviesapp.domain.usecase.ObtenerPeliculaPorIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormularioViewModel(
    private val obtenerPeliculaPorIdUseCase: ObtenerPeliculaPorIdUseCase = ObtenerPeliculaPorIdUseCase(PeliculaRepositoryImpl),
    private val agregarPeliculaUseCase: AgregarPeliculaUseCase = AgregarPeliculaUseCase(PeliculaRepositoryImpl),
    private val actualizarPeliculaUseCase: ActualizarPeliculaUseCase = ActualizarPeliculaUseCase(PeliculaRepositoryImpl)
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormularioUiState())
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    fun cargarPelicula(id: Int?) {
        if ((id != null) && (id != -1)) {
            viewModelScope.launch {
                val pelicula = obtenerPeliculaPorIdUseCase(id)
                if (pelicula != null) {
                    _uiState.update {
                        it.copy(
                            peliculaId = id,
                            nombre = pelicula.nombre,
                            descripcion = pelicula.descripcion,
                            imagenUrl = pelicula.imagenUrl,
                            esEdicion = true
                        )
                    }
                }
            }
        }
    }

    fun onNombreChanged(nuevoNombre: String) {
        _uiState.update { it.copy(nombre = nuevoNombre) }
    }

    fun onDescripcionChanged(nuevaDescripcion: String) {
        _uiState.update { it.copy(descripcion = nuevaDescripcion) }
    }

    fun onImagenUrlChanged(nuevaImagenUrl: String) {
        _uiState.update { it.copy(imagenUrl = nuevaImagenUrl) }
    }

    fun guardarPelicula(onGuardado: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.nombre.isNotBlank() && currentState.descripcion.isNotBlank()) {
            viewModelScope.launch {
                if (currentState.esEdicion && (currentState.peliculaId != null)) {
                    actualizarPeliculaUseCase(
                        id = currentState.peliculaId,
                        nombre = currentState.nombre,
                        descripcion = currentState.descripcion,
                        imagenUrl = currentState.imagenUrl
                    )
                } else {
                    agregarPeliculaUseCase(
                        nombre = currentState.nombre,
                        descripcion = currentState.descripcion,
                        imagenUrl = currentState.imagenUrl
                    )
                }
                onGuardado()
            }
        }
    }
}
