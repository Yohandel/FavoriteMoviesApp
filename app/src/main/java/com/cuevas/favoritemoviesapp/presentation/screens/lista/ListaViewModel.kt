package com.cuevas.favoritemoviesapp.presentation.screens.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuevas.favoritemoviesapp.data.repository.PeliculaRepositoryImpl
import com.cuevas.favoritemoviesapp.domain.usecase.ObtenerPeliculasReactivaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ListaViewModel(
    obtenerPeliculasReactivaUseCase: ObtenerPeliculasReactivaUseCase = ObtenerPeliculasReactivaUseCase(PeliculaRepositoryImpl),
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")

    val uiState: StateFlow<ListaUiState> = combine(
        _busqueda,
        obtenerPeliculasReactivaUseCase()
    ) { busquedaText, listaConEstado ->
        val filtradas = if (busquedaText.isBlank()) {
            listaConEstado
        } else {
            listaConEstado.filter {
                it.pelicula.nombre.contains(busquedaText, ignoreCase = true)
            }
        }
        ListaUiState(
            busqueda = busquedaText,
            peliculasConEstado = filtradas,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListaUiState(isLoading = true)
    )

    fun onBusquedaChanged(nuevaBusqueda: String) {
        _busqueda.value = nuevaBusqueda
    }
}
