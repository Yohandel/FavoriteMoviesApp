package com.cuevas.favoritemoviesapp.domain.usecase

import com.cuevas.favoritemoviesapp.domain.model.Pelicula
import com.cuevas.favoritemoviesapp.domain.repository.PeliculaRepository

class ObtenerPeliculasUseCase(
    private val repository: PeliculaRepository
) {
    operator fun invoke(): List<Pelicula> {
        return repository.listaPeliculas
    }
}
